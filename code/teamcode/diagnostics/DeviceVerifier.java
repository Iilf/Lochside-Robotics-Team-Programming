package org.firstinspires.ftc.teamcode.diagnostics;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.hardware.DetectedDevices;
import org.firstinspires.ftc.teamcode.link.LinkLog;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Verifies every detected device, one at a time, with a short low-power test, and records a
 * result for each: PASS, FAIL or CHECK. Non-blocking: call {@link #update(double)} every loop
 * (iterative OpMode, no sleeps), so STOP and the emergency stop always work.
 *
 * <p>What each result means - read this, it is honest about what the hub can tell us:
 * <ul>
 *   <li><b>Motor</b>: runs at {@code VERIFY_MOTOR_POWER} until the encoder has moved
 *       {@code VERIFY_MOTOR_MOVE_COUNTS}, then runs back to where it started.
 *       PASS = the hub accepted the commands, reported the power back, and the encoder moved.
 *       CHECK = commands accepted but the encoder never moved (no encoder cable, blocked or unpowered).
 *       FAIL = the hub raised an error or reported the wrong power.</li>
 *   <li><b>Servo</b>: nudges {@code VERIFY_SERVO_MOVE_DEGREES} and back. A servo has NO position
 *       feedback, so PASS only proves the hub accepted the command and reports it back; whether it
 *       physically moved must be confirmed by eye. FAIL = the hub raised an error or reported another position.</li>
 *   <li><b>Continuous-rotation servo</b>: spins briefly each way. Same limits as a servo.</li>
 * </ul>
 * A servo whose position is unknown (never commanded since power-up) is moved to center first.
 */
public final class DeviceVerifier {

    public enum Status { PENDING, RUNNING, PASS, FAIL, CHECK, SKIPPED }

    /** Result for one device. */
    public static final class Result {
        public final String kind;
        public final String name;
        private Status status = Status.PENDING;
        private String detail = "";

        Result(String kind, String name) {
            this.kind = kind;
            this.name = name;
        }

        public Status getStatus() {
            return status;
        }

        public String getDetail() {
            return detail;
        }
    }

    private final Map<String, Result> results = new LinkedHashMap<>();
    private final ArrayDeque<Result> queue = new ArrayDeque<>();
    private DetectedDevices devices;
    private Result current = null;
    private boolean running = false;

    // per-device test state
    private double t;
    private int phase;
    private int startCounts;
    private int movedCounts;
    private double baseServo;
    private double nudgeServo;
    private boolean servoWasUnknown;
    private boolean readbackChecked;

    // ------------------------------------------------------------------ control

    /**
     * Starts verification.
     *
     * @param only device names to verify, or null for every detected device
     */
    public void start(DetectedDevices detected, Collection<String> only) {
        if (running) {
            return;
        }
        devices = detected;
        queue.clear();
        current = null;
        for (DetectedDevices.Entry entry : detected.all()) {
            if (only == null || only.contains(entry.getName())) {
                Result r = new Result(entry.getKind(), entry.getName());
                results.put(key(entry.getKind(), entry.getName()), r);
                queue.add(r);
            }
        }
        if (queue.isEmpty()) {
            LinkLog.warn("Verification: nothing to verify (no matching devices detected)");
            return;
        }
        running = true;
        LinkLog.info("Verification started: " + queue.size() + " device(s), low power, one at a time");
    }

    /** Skips the device currently under test (it is stopped first). */
    public void skipCurrent() {
        if (!running || current == null) {
            return;
        }
        devices.stopAll();
        finishCurrent(Status.SKIPPED, "skipped by operator");
    }

    /** Stops everything and marks all unfinished devices SKIPPED. */
    public void abort(String why) {
        if (!running) {
            return;
        }
        devices.stopAll();
        if (current != null) {
            finishCurrent(Status.SKIPPED, why);
        }
        for (Result r : queue) {
            r.status = Status.SKIPPED;
            r.detail = why;
        }
        queue.clear();
        running = false;
        LinkLog.warn("Verification aborted: " + why);
    }

    public boolean isRunning() {
        return running;
    }

    /** Advances the test by one loop. Call every loop while {@link #isRunning()}. */
    public void update(double dtSeconds) {
        if (!running) {
            return;
        }
        if (current == null) {
            current = queue.poll();
            if (current == null) {
                finishAll();
                return;
            }
            begin();
        }
        try {
            step(dtSeconds);
        } catch (RuntimeException e) {
            devices.stopAll();
            finishCurrent(Status.FAIL, "hardware error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ results

    public Result get(String kind, String name) {
        return results.get(key(kind, name));
    }

    public Collection<Result> getResults() {
        return results.values();
    }

    public String getCurrentName() {
        return current == null ? "" : current.name;
    }

    public int count(Status status) {
        int n = 0;
        for (Result r : results.values()) {
            if (r.status == status) {
                n++;
            }
        }
        return n;
    }

    public int total() {
        return results.size();
    }

    /** "3 PASS, 0 FAIL, 1 CHECK, 0 skipped" */
    public String summary() {
        return count(Status.PASS) + " PASS, " + count(Status.FAIL) + " FAIL, " + count(Status.CHECK)
                + " CHECK, " + count(Status.SKIPPED) + " skipped";
    }

    // ------------------------------------------------------------------ test procedures

    private void begin() {
        current.status = Status.RUNNING;
        current.detail = "";
        t = 0.0;
        phase = 0;
        readbackChecked = false;
        DetectedDevices.Entry entry = devices.find(current.name);
        if (entry != null) {
            entry.clearError();
        }
        LinkLog.info("Verifying " + current.kind + " '" + current.name + "'");
    }

    private void step(double dt) {
        if (current.kind.equals(DetectedDevices.KIND_MOTOR)) {
            stepMotor(dt);
        } else if (current.kind.equals(DetectedDevices.KIND_SERVO)) {
            stepServo(dt);
        } else {
            stepCrServo(dt);
        }
    }

    private void stepMotor(double dt) {
        DetectedDevices.MotorEntry m = devices.motor(current.name);
        double power = Math.min(RobotConstants.VERIFY_MOTOR_POWER, MathUtil.effectiveMotorPowerLimit());
        double timeout = RobotConstants.VERIFY_MOTOR_TIMEOUT_SECONDS;
        t += dt;
        if (phase == 0) {
            startCounts = m.readPosition();            // throws -> FAIL
            m.driveAbsolute(power);
            if (m.getError() != null) {
                m.stop();
                finishCurrent(Status.FAIL, m.getError());
                return;
            }
            phase = 1;
            t = 0.0;
            return;
        }
        int position = m.readPosition();
        if (phase == 1) {
            if (!readbackChecked) {                    // first loop after the command: ask the hub what it holds
                readbackChecked = true;
                double reported = m.readPower();
                if (Math.abs(reported - power) > 0.05) {
                    m.stop();
                    finishCurrent(Status.FAIL, String.format(Locale.US,
                            "commanded power %.2f but the hub reports %.2f", power, reported));
                    return;
                }
            }
            int delta = position - startCounts;
            if (Math.abs(delta) >= RobotConstants.VERIFY_MOTOR_MOVE_COUNTS) {
                movedCounts = delta;
                // Run back toward the start. The encoder delta is physical, the command is logical,
                // so an inverted motor has to be commanded the other way round.
                m.driveAbsolute((delta > 0) == m.isInverted() ? power : -power);
                phase = 2;
                t = 0.0;
            } else if (t >= timeout) {
                m.stop();
                finishCurrent(Status.CHECK, String.format(Locale.US,
                        "commands accepted, but the encoder did not move in %.1f s at power %.2f "
                                + "(no encoder cable, blocked, unpowered, or heavily loaded)", timeout, power));
            }
            return;
        }
        // phase 2: return toward the start position
        int residual = position - startCounts;
        int tolerance = RobotConstants.VERIFY_RETURN_TOLERANCE_COUNTS;
        boolean back = movedCounts > 0 ? residual <= tolerance : residual >= -tolerance;
        if (back || t >= timeout) {
            m.stop();
            finishCurrent(Status.PASS, String.format(Locale.US,
                    "encoder moved %+d counts at power %.2f and came back to %+d from the start",
                    movedCounts, power, residual));
        }
    }

    private void stepServo(double dt) {
        DetectedDevices.ServoEntry s = devices.servo(current.name);
        double hold = RobotConstants.VERIFY_SERVO_HOLD_SECONDS;
        double delta = MathUtil.servoDegreesToPositionUnits(RobotConstants.VERIFY_SERVO_MOVE_DEGREES);
        double travelTime = delta / RobotConstants.SERVO_SPEED_PER_SECOND;
        t += dt;
        switch (phase) {
            case 0: {
                double known = s.readPosition();
                servoWasUnknown = Double.isNaN(known) || Double.isInfinite(known);
                baseServo = servoWasUnknown ? 0.5 : MathUtil.clamp(known, 0.0, 1.0);
                nudgeServo = baseServo + delta <= 0.97 ? baseServo + delta : baseServo - delta;
                if (servoWasUnknown) {
                    s.setTarget(baseServo);       // position unknown: first move jumps to center
                    phase = 1;
                } else {
                    s.setTarget(nudgeServo);
                    phase = 2;
                }
                t = 0.0;
                break;
            }
            case 1:  // waiting at center
                s.update(dt);
                if (t >= hold) {
                    s.setTarget(nudgeServo);
                    phase = 2;
                    t = 0.0;
                }
                break;
            case 2:  // moving to the nudge position and holding
                s.update(dt);
                if (t >= travelTime + hold) {
                    double reported = s.readPosition();
                    double expected = s.reachable(nudgeServo);   // a trim can make the last bit unreachable
                    if (s.getError() != null) {
                        s.hold();
                        finishCurrent(Status.FAIL, s.getError());
                    } else if (Double.isNaN(reported) || Math.abs(reported - expected) > RobotConstants.VERIFY_READBACK_TOLERANCE) {
                        s.hold();
                        finishCurrent(Status.FAIL, String.format(Locale.US,
                                "commanded %.3f but the hub reports %s", expected,
                                Double.isNaN(reported) ? "no position" : String.format(Locale.US, "%.3f", reported)));
                    } else {
                        s.setTarget(baseServo);
                        phase = 3;
                        t = 0.0;
                    }
                }
                break;
            default:  // returning to the base position
                s.update(dt);
                if (t >= travelTime + hold * 0.6) {
                    double reported = s.readPosition();
                    double expected = s.reachable(baseServo);
                    s.hold();
                    if (s.getError() != null) {
                        finishCurrent(Status.FAIL, s.getError());
                    } else if (Double.isNaN(reported) || Math.abs(reported - expected) > RobotConstants.VERIFY_READBACK_TOLERANCE) {
                        finishCurrent(Status.FAIL, String.format(Locale.US,
                                "return to %.3f not confirmed by the hub", expected));
                    } else {
                        finishCurrent(Status.PASS, String.format(Locale.US,
                                "command accepted: %s%+.0f deg and back, hub reported the positions "
                                        + "(servos give no feedback - confirm the movement by eye)",
                                servoWasUnknown ? "was at an unknown position, moved to center first, then " : "",
                                (nudgeServo - baseServo) * RobotConstants.SERVO_RANGE_DEGREES));
                    }
                }
                break;
        }
    }

    private void stepCrServo(double dt) {
        DetectedDevices.CrServoEntry c = devices.crServo(current.name);
        double power = Math.min(RobotConstants.VERIFY_CR_POWER, MathUtil.effectiveCrServoPowerLimit());
        double seconds = RobotConstants.VERIFY_CR_SECONDS;
        t += dt;
        if (phase == 0) {
            c.driveAbsolute(power);
            phase = 1;
            t = 0.0;
            readbackChecked = false;
            return;
        }
        if (phase == 1) {
            if (!readbackChecked && t > 0.2) {
                readbackChecked = true;
                double reported = c.readPower();
                if (Math.abs(reported - power) > 0.05) {
                    c.stop();
                    finishCurrent(Status.FAIL, String.format(Locale.US,
                            "commanded power %.2f but the hub reports %.2f", power, reported));
                    return;
                }
            }
            if (t >= seconds) {
                c.driveAbsolute(-power);
                phase = 2;
                t = 0.0;
            }
            return;
        }
        if (t >= seconds) {
            c.stop();
            if (c.getError() != null) {
                finishCurrent(Status.FAIL, c.getError());
            } else {
                finishCurrent(Status.PASS, String.format(Locale.US,
                        "spun +%.2f then -%.2f for %.1f s each, hub reported the power "
                                + "(no feedback - confirm the rotation by eye)", power, power, seconds));
            }
        }
    }

    // ------------------------------------------------------------------ bookkeeping

    private void finishCurrent(Status status, String detail) {
        current.status = status;
        current.detail = detail;
        String line = current.kind + " '" + current.name + "': " + status + " - " + detail;
        if (status == Status.PASS) {
            LinkLog.info("VERIFY " + line);
        } else if (status == Status.FAIL) {
            LinkLog.error("VERIFY " + line);
        } else {
            LinkLog.warn("VERIFY " + line);
        }
        current = null;
    }

    private void finishAll() {
        running = false;
        LinkLog.info("Verification finished: " + summary());
    }

    private static String key(String kind, String name) {
        return kind + ":" + name;
    }

    /** Result lines for telemetry, one per verified device. */
    public List<String> telemetryLines() {
        List<String> lines = new ArrayList<>();
        for (Result r : results.values()) {
            lines.add(r.name + ": " + r.status + (r.detail.isEmpty() ? "" : " - " + r.detail));
        }
        return lines;
    }
}
