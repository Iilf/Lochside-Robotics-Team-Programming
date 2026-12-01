package org.firstinspires.ftc.teamcode.link;

import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thread-safe mailbox between the network threads (writers) and the OpMode thread (reader).
 * Network threads NEVER touch hardware; they only put values in here.
 *
 * <p>Commands are addressed to devices BY NAME, whatever names the robot configuration has, so
 * nothing in here is hard-coded to particular motors or servos:
 * <pre>
 *   m.&lt;name&gt;=-1..1   motor power (fraction of the motor power limit)
 *   s.&lt;name&gt;=0..1    servo position
 *   c.&lt;name&gt;=-1..1   continuous-rotation servo power (fraction of its limit)
 *   verify=all|&lt;name&gt;[,&lt;name&gt;...]   run the automatic low-power verification (armed only, consumed once)
 * </pre>
 *
 * <p>Safety rules enforced here:
 * <ul>
 *   <li>Commands are only accepted while a remote-capable OpMode is running ("accepting").</li>
 *   <li>The PC must explicitly ARM first. Arming clears every command, so arming never moves anything.</li>
 *   <li>Device values are ignored unless armed.</li>
 *   <li>If no message arrives within the timeout the session DISARMS and stays disarmed until re-armed.</li>
 *   <li>An e-stop, START on the gamepad, or the OpMode stopping all disarm immediately.</li>
 * </ul>
 */
public final class RemoteCommands {

    private static final int MAX_NAME_CHARS = 80;
    private static final int MAX_DEVICES_PER_KIND = 64;

    /** Immutable view for the OpMode thread. Maps contain only devices the PC has touched. */
    public static final class Command {
        public final boolean active;              // armed and fresh: the values below may be applied
        public final Map<String, Double> motors;  // -1..1 (before the power limit)
        public final Map<String, Double> servos;  // 0..1 absolute positions
        public final Map<String, Double> crServos; // -1..1 (before the power limit)
        public final long ageMs;                  // time since the last message; -1 if none yet
        /** Verification requested by the PC since the last read: null = none, contains "*" = all devices. */
        public final List<String> verify;

        Command(boolean active, Map<String, Double> motors, Map<String, Double> servos,
                Map<String, Double> crServos, long ageMs, List<String> verify) {
            this.active = active;
            this.motors = motors;
            this.servos = servos;
            this.crServos = crServos;
            this.ageMs = ageMs;
            this.verify = verify;
        }
    }

    private static final Object LOCK = new Object();
    private static final Map<String, Double> EMPTY = Collections.emptyMap();

    private static boolean accepting = false;
    private static boolean armed = false;
    private static final Map<String, Double> motors = new LinkedHashMap<>();
    private static final Map<String, Double> servos = new LinkedHashMap<>();
    private static final Map<String, Double> crServos = new LinkedHashMap<>();
    private static List<String> pendingVerify = null;
    private static long lastCommandNanos = 0L;
    private static boolean everCommanded = false;
    private static String lastDisarmReason = "";

    private RemoteCommands() {
    }

    // ------------------------------------------------------------------ OpMode side

    /** Called by the OpMode: true while commands may be accepted. Always resets the session. */
    public static void setAccepting(boolean value) {
        synchronized (LOCK) {
            accepting = value;
            resetLocked(value ? "" : "OpMode not accepting remote control");
        }
    }

    /** Forgets every device value but stays armed (used when an automatic verification takes over the devices). */
    public static void clearValues() {
        synchronized (LOCK) {
            motors.clear();
            servos.clear();
            crServos.clear();
        }
    }

    /** Immediately drops the session (e.g. START pressed on the gamepad). */
    public static void disarm(String reason) {
        synchronized (LOCK) {
            resetLocked(reason);
        }
    }

    /** Reads the current command, applying the staleness timeout (which disarms). */
    public static Command read(int timeoutMs) {
        synchronized (LOCK) {
            if (!accepting || !armed) {
                return new Command(false, EMPTY, EMPTY, EMPTY, ageLocked(), null);
            }
            long age = ageLocked();
            if (!everCommanded || age > timeoutMs) {
                resetLocked("Link timed out (no message for " + timeoutMs + " ms)");
                return new Command(false, EMPTY, EMPTY, EMPTY, age, null);
            }
            List<String> verify = pendingVerify;
            pendingVerify = null;                       // consumed exactly once
            return new Command(true,
                    new LinkedHashMap<>(motors), new LinkedHashMap<>(servos),
                    new LinkedHashMap<>(crServos), age, verify);
        }
    }

    // ------------------------------------------------------------------ network side

    /** Result of {@link #submit}. */
    public static final class Result {
        public final boolean ok;
        public final String code;
        public final boolean armed;
        public final boolean accepting;

        Result(boolean ok, String code, boolean armed, boolean accepting) {
            this.ok = ok;
            this.code = code;
            this.armed = armed;
            this.accepting = accepting;
        }
    }

    /**
     * Applies one message from the PC. Control keys: {@code estop=1}, {@code arm=0|1}; device keys
     * {@code m.<name>}, {@code s.<name>}, {@code c.<name>}, and {@code verify}. Any accepted message while armed counts
     * as a heartbeat.
     */
    public static Result submit(Map<String, String> params) {
        synchronized (LOCK) {
            if ("1".equals(params.get("estop"))) {
                resetLocked("E-STOP from PC");
                return new Result(true, "ESTOP", false, accepting);
            }
            if (!accepting) {
                return new Result(false, "NOT_ACCEPTING", false, false);
            }
            String armParam = params.get("arm");
            if ("0".equals(armParam)) {
                resetLocked("Disarmed from PC");
                return new Result(true, "DISARMED", false, true);
            }
            if ("1".equals(armParam)) {
                resetLocked("");
                armed = true;
                everCommanded = true;           // arming counts as the first heartbeat
                lastCommandNanos = System.nanoTime();
                LinkLog.info("PC ARMED remote control (nothing moves until a control is used)");
                return new Result(true, "ARMED", true, true);
            }
            if (!armed) {
                return new Result(false, "NOT_ARMED", false, true);
            }

            String verifyParam = params.get("verify");
            if (verifyParam != null && !verifyParam.trim().isEmpty()) {
                List<String> names = new ArrayList<>();
                for (String part : verifyParam.split(",")) {
                    String n = part.trim();
                    if (n.equals("all")) {
                        names.add("*");
                    } else if (!n.isEmpty() && n.length() <= MAX_NAME_CHARS && names.size() < MAX_DEVICES_PER_KIND) {
                        names.add(n);
                    }
                }
                if (!names.isEmpty()) {
                    pendingVerify = names;
                }
            }

            for (Map.Entry<String, String> entry : params.entrySet()) {
                String key = entry.getKey();
                if (key.length() < 3 || key.charAt(1) != '.') {
                    continue;
                }
                String name = key.substring(2);
                if (name.length() > MAX_NAME_CHARS) {
                    continue;
                }
                Double value = parse(entry.getValue());
                if (value == null) {
                    continue;
                }
                switch (key.charAt(0)) {
                    case 'm':
                        put(motors, name, MathUtil.clamp(value, -1.0, 1.0));
                        break;
                    case 's':
                        put(servos, name, MathUtil.clamp(value, 0.0, 1.0));
                        break;
                    case 'c':
                        put(crServos, name, MathUtil.clamp(value, -1.0, 1.0));
                        break;
                    default:
                        break;
                }
            }
            everCommanded = true;
            lastCommandNanos = System.nanoTime();
            return new Result(true, "OK", true, true);
        }
    }

    // ------------------------------------------------------------------ status for snapshots

    public static boolean isAccepting() {
        synchronized (LOCK) {
            return accepting;
        }
    }

    public static boolean isArmed() {
        synchronized (LOCK) {
            return accepting && armed;
        }
    }

    public static long getAgeMs() {
        synchronized (LOCK) {
            return ageLocked();
        }
    }

    public static String getLastDisarmReason() {
        synchronized (LOCK) {
            return lastDisarmReason;
        }
    }

    // ------------------------------------------------------------------ internals

    private static void put(Map<String, Double> map, String name, double value) {
        if (map.containsKey(name) || map.size() < MAX_DEVICES_PER_KIND) {
            map.put(name, value);
        }
    }

    private static void resetLocked(String reason) {
        String text = reason == null ? "" : reason;
        if (armed && !text.isEmpty()) {
            if (text.startsWith("Link timed out")) {
                LinkLog.warn("PC DISARMED: " + text);
            } else {
                LinkLog.info("PC DISARMED: " + text);
            }
        }
        armed = false;
        motors.clear();
        servos.clear();
        crServos.clear();
        pendingVerify = null;
        everCommanded = false;
        lastDisarmReason = text;
    }

    private static long ageLocked() {
        return everCommanded ? (System.nanoTime() - lastCommandNanos) / 1_000_000L : -1L;
    }

    private static Double parse(String text) {
        if (text == null) {
            return null;
        }
        try {
            double v = Double.parseDouble(text.trim());
            return (Double.isNaN(v) || Double.isInfinite(v)) ? null : v;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
