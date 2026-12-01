package org.firstinspires.ftc.teamcode.link;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Minimal HTTP/1.1 server (plain {@code java.net}, no libraries) that lets the Windows app read
 * robot state and send commands.
 *
 * <pre>
 *   GET  /api/ping      liveness check
 *   GET  /api/state     latest snapshot (no token needed - read only)
 *   GET  /api/log       event log; ?since=N returns only newer entries (no token - read only)
 *   POST /api/command   form-encoded body, e.g. "arm=1" or "m.&lt;motor&gt;=0.2&amp;s.&lt;servo&gt;=0.55"
 *                       needs the token in header X-Token (or ?token=)
 * </pre>
 *
 * <p>Design rules: network threads never call hardware. They only serve the most recent snapshot
 * string (published by the OpMode thread) and write into {@link RemoteCommands}. One instance
 * lives for the whole app process and is shared by all OpModes, so there is no re-binding when
 * OpModes start and stop.
 */
public final class LinkServer {

    public static final int PROTOCOL_VERSION = 3;

    private static final int MAX_REQUEST_LINE_BYTES = 2048;
    private static final int MAX_HEADER_COUNT = 40;
    private static final int MAX_BODY_BYTES = 8192;
    private static final int SOCKET_TIMEOUT_MS = 2000;

    private static LinkServer instance;

    private final ServerSocket serverSocket;
    private final ThreadPoolExecutor workers;
    private final int port;

    private volatile String latestRobotJson = null;
    private volatile long latestPublishMillis = 0L;
    private volatile boolean closed = false;
    private volatile long lastBadTokenLogMs = 0L;

    /** Starts the server on first use; later calls return the running instance. */
    public static synchronized LinkServer ensureStarted() throws IOException {
        if (instance == null || instance.closed) {
            instance = new LinkServer(RobotConstants.LINK_PORT);
        }
        return instance;
    }

    /** @return the running server, or null if it was never started. */
    public static synchronized LinkServer getInstanceOrNull() {
        return (instance != null && !instance.closed) ? instance : null;
    }

    private LinkServer(int port) throws IOException {
        this.port = port;
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(port));

        workers = new ThreadPoolExecutor(1, 4, 30L, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = new Thread(r, "BB-LinkWorker");
                        t.setDaemon(true);
                        return t;
                    }
                });

        Thread acceptThread = new Thread(new Runnable() {
            @Override
            public void run() {
                acceptLoop();
            }
        }, "BB-LinkServer");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    /** Called by the OpMode thread with the newest robot-state JSON object. */
    public void publish(String robotJson) {
        latestRobotJson = robotJson;
        latestPublishMillis = System.currentTimeMillis();
    }

    public int getPort() {
        return port;
    }

    // ------------------------------------------------------------------ accept / handle

    private void acceptLoop() {
        while (!closed) {
            try {
                final Socket socket = serverSocket.accept();
                try {
                    workers.execute(new Runnable() {
                        @Override
                        public void run() {
                            handle(socket);
                        }
                    });
                } catch (RejectedExecutionException busy) {
                    closeQuietly(socket); // too many simultaneous clients: drop this one
                }
            } catch (IOException e) {
                if (closed) {
                    return;
                }
                // transient accept failure: loop again (bounded by the next accept() blocking)
            }
        }
    }

    private void handle(Socket socket) {
        try {
            socket.setSoTimeout(SOCKET_TIMEOUT_MS);
            socket.setTcpNoDelay(true);
            InputStream in = new BufferedInputStream(socket.getInputStream());
            OutputStream out = socket.getOutputStream();

            String requestLine = readLine(in, MAX_REQUEST_LINE_BYTES);
            if (requestLine == null || requestLine.isEmpty()) {
                return;
            }
            String[] parts = requestLine.split(" ");
            if (parts.length < 2) {
                respond(out, 400, "{\"ok\":false,\"error\":\"bad request\"}");
                return;
            }
            String method = parts[0].toUpperCase(Locale.US);
            String target = parts[1];

            int contentLength = 0;
            String headerToken = null;
            for (int i = 0; i < MAX_HEADER_COUNT; i++) {
                String header = readLine(in, MAX_REQUEST_LINE_BYTES);
                if (header == null) {
                    return;
                }
                if (header.isEmpty()) {
                    break;
                }
                int colon = header.indexOf(':');
                if (colon <= 0) {
                    continue;
                }
                String key = header.substring(0, colon).trim().toLowerCase(Locale.US);
                String value = header.substring(colon + 1).trim();
                if (key.equals("content-length")) {
                    try {
                        contentLength = Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        respond(out, 400, "{\"ok\":false,\"error\":\"bad content-length\"}");
                        return;
                    }
                } else if (key.equals("x-token")) {
                    headerToken = value;
                }
            }
            if (contentLength < 0 || contentLength > MAX_BODY_BYTES) {
                respond(out, 413, "{\"ok\":false,\"error\":\"body too large\"}");
                return;
            }
            String body = contentLength > 0 ? readBody(in, contentLength) : "";

            String path = target;
            String query = "";
            int q = target.indexOf('?');
            if (q >= 0) {
                path = target.substring(0, q);
                query = target.substring(q + 1);
            }

            route(out, method, path, parseForm(query), body, headerToken);
        } catch (IOException | RuntimeException ignored) {
            // A misbehaving client must never affect the robot.
        } finally {
            closeQuietly(socket);
        }
    }

    private void route(OutputStream out, String method, String path, Map<String, String> query,
                       String body, String headerToken) throws IOException {
        if (path.equals("/api/ping") && method.equals("GET")) {
            respond(out, 200, "{\"ok\":true,\"protocol\":" + PROTOCOL_VERSION + "}");
        } else if (path.equals("/api/state") && method.equals("GET")) {
            respond(out, 200, buildStateResponse());
        } else if (path.equals("/api/log") && method.equals("GET")) {
            long since = 0L;
            try {
                since = Long.parseLong(query.get("since"));
            } catch (NumberFormatException ignored) {
                // no/invalid cursor: send everything
            }
            respond(out, 200, LinkLog.toJson(since));
        } else if (path.equals("/api/command") && method.equals("POST")) {
            Map<String, String> params = parseForm(body);
            params.putAll(query);
            String token = headerToken != null ? headerToken : params.get("token");
            if (!tokenMatches(token)) {
                long now = System.currentTimeMillis();
                if (now - lastBadTokenLogMs > 5000L) {
                    lastBadTokenLogMs = now;
                    LinkLog.warn("A client sent a command with the WRONG access token (rejected)");
                }
                respond(out, 403, "{\"ok\":false,\"code\":\"BAD_TOKEN\"}");
                return;
            }
            RemoteCommands.Result result = RemoteCommands.submit(params);
            respond(out, 200, new JsonWriter().beginObject()
                    .field("ok", result.ok)
                    .field("code", result.code)
                    .field("armed", result.armed)
                    .field("accepting", result.accepting)
                    .field("reason", RemoteCommands.getLastDisarmReason())
                    .endObject().toString());
        } else {
            respond(out, 404, "{\"ok\":false,\"error\":\"not found\"}");
        }
    }

    private String buildStateResponse() {
        String robot = latestRobotJson;
        long age = robot == null ? -1L : System.currentTimeMillis() - latestPublishMillis;
        return "{\"link\":{\"protocol\":" + PROTOCOL_VERSION
                + ",\"port\":" + port
                + ",\"snapshotAgeMs\":" + age
                + "},\"robot\":" + (robot == null ? "null" : robot) + "}";
    }

    // ------------------------------------------------------------------ helpers

    private static boolean tokenMatches(String supplied) {
        if (supplied == null) {
            return false;
        }
        return MessageDigest.isEqual(
                supplied.getBytes(StandardCharsets.UTF_8),
                RobotConstants.LINK_ACCESS_TOKEN.getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, String> parseForm(String text) {
        Map<String, String> map = new HashMap<>();
        if (text == null || text.isEmpty()) {
            return map;
        }
        for (String pair : text.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String value = eq < 0 ? "" : pair.substring(eq + 1);
            try {
                map.put(URLDecoder.decode(key, "UTF-8"), URLDecoder.decode(value, "UTF-8"));
            } catch (IOException | IllegalArgumentException ignored) {
                // skip malformed pair
            }
        }
        return map;
    }

    private static String readLine(InputStream in, int maxBytes) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int count = 0;
        while (count < maxBytes) {
            int b = in.read();
            if (b < 0) {
                return line.size() == 0 ? null : line.toString("UTF-8");
            }
            if (b == '\n') {
                String s = line.toString("UTF-8");
                return s.endsWith("\r") ? s.substring(0, s.length() - 1) : s;
            }
            line.write(b);
            count++;
        }
        throw new IOException("line too long");
    }

    private static String readBody(InputStream in, int length) throws IOException {
        byte[] buffer = new byte[length];
        int read = 0;
        while (read < length) {
            int n = in.read(buffer, read, length - read);
            if (n < 0) {
                throw new IOException("unexpected end of body");
            }
            read += n;
        }
        return new String(buffer, StandardCharsets.UTF_8);
    }

    private static void respond(OutputStream out, int status, String json) throws IOException {
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);
        String reason;
        switch (status) {
            case 200:
                reason = "OK";
                break;
            case 400:
                reason = "Bad Request";
                break;
            case 403:
                reason = "Forbidden";
                break;
            case 404:
                reason = "Not Found";
                break;
            case 413:
                reason = "Payload Too Large";
                break;
            default:
                reason = "Error";
        }
        String head = "HTTP/1.1 " + status + " " + reason + "\r\n"
                + "Content-Type: application/json; charset=utf-8\r\n"
                + "Content-Length: " + payload.length + "\r\n"
                + "Cache-Control: no-store\r\n"
                + "Connection: close\r\n\r\n";
        out.write(head.getBytes(StandardCharsets.US_ASCII));
        out.write(payload);
        out.flush();
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // nothing to do
        }
    }
}
