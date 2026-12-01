package org.firstinspires.ftc.teamcode.link;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

import java.util.ArrayDeque;

/**
 * Small in-memory event log shared by the OpModes, the remote-control code and the link server.
 * The Windows app polls it (GET /api/log?since=N) and shows it in its log view.
 *
 * <p>Thread-safe: written from the OpMode thread and from network threads. It lives for the
 * whole app process, so history survives OpMode restarts. It is a ring buffer, so it can never
 * grow without bound.
 */
public final class LinkLog {

    public static final String INFO = "INFO";
    public static final String WARN = "WARN";
    public static final String ERROR = "ERROR";

    private static final int MAX_MESSAGE_CHARS = 300;
    private static final int MAX_RESPONSE_ENTRIES = 300;

    private static final class Entry {
        final long id;
        final long timeMs;
        final String level;
        final String message;

        Entry(long id, long timeMs, String level, String message) {
            this.id = id;
            this.timeMs = timeMs;
            this.level = level;
            this.message = message;
        }
    }

    private static final Object LOCK = new Object();
    private static final ArrayDeque<Entry> ENTRIES = new ArrayDeque<>();
    private static long nextId = 1;

    private LinkLog() {
    }

    public static void info(String message) {
        add(INFO, message);
    }

    public static void warn(String message) {
        add(WARN, message);
    }

    public static void error(String message) {
        add(ERROR, message);
    }

    private static void add(String level, String message) {
        String text = message == null ? "" : message.replace('\r', ' ').replace('\n', ' ');
        if (text.length() > MAX_MESSAGE_CHARS) {
            text = text.substring(0, MAX_MESSAGE_CHARS) + "...";
        }
        synchronized (LOCK) {
            ENTRIES.addLast(new Entry(nextId++, System.currentTimeMillis(), level, text));
            while (ENTRIES.size() > RobotConstants.LINK_LOG_CAPACITY) {
                ENTRIES.removeFirst();
            }
        }
    }

    /**
     * JSON for GET /api/log. Returns entries with id &gt; {@code sinceId} (at most the newest
     * {@value #MAX_RESPONSE_ENTRIES}). {@code next} is the id to pass as {@code since} next time.
     * If the robot app restarted, {@code next} will be lower than the caller's cursor, which tells
     * the caller to start over.
     */
    public static String toJson(long sinceId) {
        JsonWriter w = new JsonWriter();
        synchronized (LOCK) {
            long next = nextId - 1;
            java.util.ArrayList<Entry> selected = new java.util.ArrayList<>();
            for (Entry e : ENTRIES) {
                if (e.id > sinceId) {
                    selected.add(e);
                }
            }
            int from = Math.max(0, selected.size() - MAX_RESPONSE_ENTRIES);
            w.beginObject();
            w.field("next", next);
            w.field("now", System.currentTimeMillis());
            w.name("entries").beginArray();
            for (int i = from; i < selected.size(); i++) {
                Entry e = selected.get(i);
                w.beginObject()
                        .field("id", e.id)
                        .field("t", e.timeMs)
                        .field("level", e.level)
                        .field("msg", e.message)
                        .endObject();
            }
            w.endArray();
            w.endObject();
        }
        return w.toString();
    }
}
