package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.config.DeviceTuning;
import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.link.LinkLog;
import org.firstinspires.ftc.teamcode.link.RemoteCommands;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The ONLY place that touches the hardware map. It scans the active robot configuration and
 * wraps EVERY motor, servo and continuous-rotation servo it finds - whatever they are called.
 * There are no device names anywhere in this project.
 *
 * <p>Must only be used from the OpMode thread. Safety:
 * <ul>
 *   <li>Nothing is commanded at scan time. A device is only touched when an OpMode (or the PC) addresses it.</li>
 *   <li>Every device can be inverted, and every servo trimmed, from the Driver Station (BB 1) or from
 *       {@link RobotConstants}; the values are remembered on the hub. Everything above this class uses
 *       logical values - forward is positive, 0.0-1.0 is the travel of a servo.</li>
 *   <li>Motor power is capped at {@code MOTOR_POWER_LIMIT} (and {@code MOTOR_POWER_ABSOLUTE_MAX});
 *       CR servos at {@code CR_SERVO_POWER_LIMIT}.</li>
 *   <li>Servos move toward their target no faster than {@code SERVO_SPEED_PER_SECOND}
 *       (when their current position is known).</li>
 *   <li>Every hardware call is guarded; a failing device records an error and does not crash the OpMode.</li>
 *   <li>{@link #stopAll()} zeroes every motor and CR servo and freezes servos.</li>
 * </ul>
 */
public final class DetectedDevices {

    public static final String KIND_MOTOR = DeviceTuning.KIND_MOTOR;
    public static final String KIND_SERVO = DeviceTuning.KIND_SERVO;
    public static final String KIND_CR_SERVO = DeviceTuning.KIND_CR_SERVO;

    private static final long LOG_MIN_INTERVAL_MS = 400L;
    private static final double LOG_MIN_CHANGE = 0.005;

    // ------------------------------------------------------------------ per-device wrappers

    /** Common bookkeeping: name, direction, trim, last error and throttled logging of value changes. */
    public abstract static class Entry {
        private final String name;
        private final String kind;
        private final DeviceTuning tuning;
        /** Inverted direction, applied by the subclasses when they talk to the hardware. */
        protected boolean inverted;
        /** Servo trim in position units (0 for motors); applied by {@link ServoEntry}. */
        protected double trim;
        String error = null;
        private double lastLogged = Double.NaN;
        private long lastLogMs = 0L;

        Entry(String name, String kind, DeviceTuning tuning) {
            this.name = name;
            this.kind = kind;
            this.tuning = tuning;
            this.inverted = tuning.isInverted(kind, name);
            this.trim = KIND_SERVO.equals(kind) ? degreesToUnits(tuning.trimDegrees(name)) : 0.0;
        }

        public String getName() {
            return name;
        }

        /** One of {@link #KIND_MOTOR}, {@link #KIND_SERVO}, {@link #KIND_CR_SERVO}. */
        public String getKind() {
            return kind;
        }

        /** True when this device turns the other way. */
        public boolean isInverted() {
            return inverted;
        }

        /** Flips the direction and remembers it on the hub. Never throws. */
        public void setInverted(boolean value) {
            inverted = value;
            tuning.setInverted(kind, name, value);
        }

        /** Servo trim in 0..1 travel units, the form the maths uses. Always 0 for motors. */
        public double getTrim() {
            return trim;
        }

        /** Servo trim in degrees - the number people actually think in. */
        public double getTrimDegrees() {
            return unitsToDegrees(trim);
        }

        /** Sets a servo trim, in degrees (clamped to SERVO_TRIM_LIMIT), and remembers it on the hub. */
        public void setTrimDegrees(double degrees) {
            double limit = Math.abs(RobotConstants.SERVO_TRIM_LIMIT);
            trim = degreesToUnits(MathUtil.clamp(degrees, -limit, limit));
            tuning.setTrimDegrees(name, unitsToDegrees(trim));
        }

        /** Forgets the saved direction and trim, so the values in RobotConstants apply again. */
        public void resetTuning() {
            tuning.reset(kind, name);
            inverted = tuning.isInverted(kind, name);
            trim = KIND_SERVO.equals(kind) ? degreesToUnits(tuning.trimDegrees(name)) : 0.0;
        }

        /** True when the hub holds saved direction or trim values for this device. */
        public boolean hasSavedTuning() {
            return tuning.hasSavedValues(kind, name);
        }

        /** "INV", "trim +13.5 deg", "INV, trim +13.5 deg" - or "" when the device is at its defaults. */
        public String describeTuning() {
            StringBuilder text = new StringBuilder();
            if (inverted) {
                text.append("INV");
            }
            double degrees = unitsToDegrees(trim);
            if (Math.abs(degrees) >= 0.5) {
                if (text.length() > 0) {
                    text.append(", ");
                }
                text.append(String.format(Locale.US, "trim %+.1f deg", degrees));
            }
            return text.toString();
        }

        /** Servo trim is configured in degrees; the maths here works in 0..1 travel units. */
        static double degreesToUnits(double degrees) {
            return degrees / RobotConstants.SERVO_RANGE_DEGREES;
        }

        static double unitsToDegrees(double units) {
            return units * RobotConstants.SERVO_RANGE_DEGREES;
        }

        public String getError() {
            return error;
        }

        /** Forgets an earlier error (a new verification starts with a clean slate). */
        public void clearError() {
            error = null;
        }

        void fail(String what, RuntimeException e) {
            String text = what + " failed: " + e.getMessage();
            if (!text.equals(error)) {
                error = text;
                LinkLog.error("'" + name + "': " + text);
            }
        }

        /** Logs "label value" at most every 400 ms and only when the value changed. */
        void logChange(String label, double value) {
            long now = System.currentTimeMillis();
            boolean changed = Double.isNaN(lastLogged) || Math.abs(value - lastLogged) >= LOG_MIN_CHANGE;
            if (changed && now - lastLogMs >= LOG_MIN_INTERVAL_MS) {
                lastLogged = value;
                lastLogMs = now;
                LinkLog.info("'" + name + "' " + label + String.format(Locale.US, "%.3f", value));
            }
        }
    }

    public static final class MotorEntry extends Entry {
        private final DcMotor motor;
        private boolean modeChecked = false;
        private double lastSent = Double.NaN;
        private boolean controlled = false;
        private double commanded = 0.0;

        MotorEntry(String name, DcMotor motor, DeviceTuning tuning) {
            super(name, KIND_MOTOR, tuning);
            this.motor = motor;
        }

        /** Drives at {@code fraction} (-1..1) of the motor power limit; positive is always "forward". */
        public void drive(double fraction) {
            double demanded = MathUtil.clamp(fraction, -1.0, 1.0) * MathUtil.effectiveMotorPowerLimit();
            double power = inverted ? -demanded : demanded;
            try {
                if (!modeChecked) {
                    if (motor.getMode() != DcMotor.RunMode.RUN_WITHOUT_ENCODER) {
                        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                        LinkLog.info("'" + getName() + "': set to RUN_WITHOUT_ENCODER for direct power control");
                    }
                    modeChecked = true;
                }
                if (Double.isNaN(lastSent) || power != lastSent) {
                    motor.setPower(power);
                    lastSent = power;
                }
                commanded = demanded;
                controlled = true;
                logChange("power ", demanded);
            } catch (RuntimeException e) {
                fail("setPower", e);
            }
        }

        /** Drives at an absolute power (still capped by the power limit). */
        public void driveAbsolute(double power) {
            double limit = MathUtil.effectiveMotorPowerLimit();
            drive(limit <= 0.0 ? 0.0 : power / limit);
        }

        public void stop() {
            if (!controlled && (Double.isNaN(lastSent) || lastSent == 0.0)) {
                return;
            }
            try {
                motor.setPower(0.0);
            } catch (RuntimeException e) {
                fail("setPower(0)", e);
            }
            if (controlled || commanded != 0.0) {
                LinkLog.info("'" + getName() + "' stopped (power 0)");
            }
            lastSent = 0.0;
            commanded = 0.0;
            controlled = false;
        }

        /** Encoder counts. Throws RuntimeException if the hub cannot be read. */
        public int readPosition() {
            return motor.getCurrentPosition();
        }

        /** Power the hub reports, in logical units (positive = forward). Throws RuntimeException if unreadable. */
        public double readPower() {
            double reported = motor.getPower();
            return inverted ? -reported : reported;
        }

        public boolean isControlled() {
            return controlled;
        }

        public double getCommandedPower() {
            return commanded;
        }
    }

    public static final class ServoEntry extends Entry {
        private final Servo servo;
        private double target = Double.NaN;
        private double commanded = Double.NaN;   // what we last sent (NaN = nothing sent yet)
        private double lastSent = Double.NaN;
        private boolean controlled = false;

        ServoEntry(String name, Servo servo, DeviceTuning tuning) {
            super(name, KIND_SERVO, tuning);
            this.servo = servo;
        }

        /**
         * Hardware position for a logical one: mirrored when inverted, then shifted by the trim and
         * kept inside the servo's travel.
         */
        private double toHardware(double logical) {
            double mirrored = inverted ? 1.0 - logical : logical;
            return MathUtil.clamp(mirrored + trim, 0.0, 1.0);
        }

        /** Logical position of a hardware position. NaN in, NaN out. */
        private double fromHardware(double hardware) {
            if (Double.isNaN(hardware)) {
                return Double.NaN;
            }
            double logical = inverted ? 1.0 - (hardware - trim) : hardware - trim;
            return MathUtil.clamp(logical, 0.0, 1.0);
        }

        /**
         * The closest position this servo can really reach for {@code logical} - what the hub will
         * report back. Verification compares against this, so a trim near the end of travel is not
         * mistaken for a hardware fault.
         */
        public double reachable(double logical) {
            return fromHardware(toHardware(logical));
        }

        public void setTarget(double position) {
            target = MathUtil.clamp(position, 0.0, 1.0);
            controlled = true;
        }

        /** Moves the target by {@code delta}, starting from the target, last command, known position or center. */
        public void nudge(double delta) {
            double base = target;
            if (Double.isNaN(base)) {
                base = commanded;
            }
            if (Double.isNaN(base)) {
                base = readPosition();
            }
            if (Double.isNaN(base)) {
                base = 0.5;
            }
            setTarget(base + delta);
        }

        /** Moves the commanded position toward the target at a limited speed. */
        public void update(double dtSeconds) {
            if (Double.isNaN(target)) {
                return;
            }
            try {
                if (Double.isNaN(commanded)) {
                    double known = fromHardware(servo.getPosition());
                    if (Double.isNaN(known) || Double.isInfinite(known)) {
                        // Position unknown (never commanded): nothing to slew from, so jump.
                        commanded = target;
                        LinkLog.warn("'" + getName() + "' had no known position; first command jumps to "
                                + String.format(Locale.US, "%.3f", target));
                    } else {
                        commanded = known;
                    }
                }
                commanded = MathUtil.moveToward(commanded, target,
                        RobotConstants.SERVO_SPEED_PER_SECOND * dtSeconds);
                double out = toHardware(commanded);
                if (Double.isNaN(lastSent) || Math.abs(out - lastSent) >= RobotConstants.SERVO_COMMAND_EPSILON
                        || commanded == target && out != lastSent) {
                    servo.setPosition(out);
                    lastSent = out;
                }
                logChange("target ", target);
            } catch (RuntimeException e) {
                fail("setPosition", e);
            }
        }

        /** Servos have no "stop": freezing the target keeps them where they are. */
        public void hold() {
            target = Double.NaN;
            controlled = false;
        }

        /**
         * Last position the hub reports, in logical units (trim and inversion removed); NaN if the
         * servo has never been commanded. Never throws.
         */
        public double readPosition() {
            try {
                return fromHardware(servo.getPosition());
            } catch (RuntimeException e) {
                return Double.NaN;
            }
        }

        public boolean isControlled() {
            return controlled;
        }

        public double getTarget() {
            return target;
        }

        public double getCommanded() {
            return commanded;
        }

        /** True when the servo has reached its target (or has none). */
        public boolean isAtTarget() {
            return Double.isNaN(target) || (!Double.isNaN(commanded) && Math.abs(commanded - target) < 1e-9);
        }
    }

    public static final class CrServoEntry extends Entry {
        private final CRServo servo;
        private double lastSent = Double.NaN;
        private boolean controlled = false;
        private double commanded = 0.0;

        CrServoEntry(String name, CRServo servo, DeviceTuning tuning) {
            super(name, KIND_CR_SERVO, tuning);
            this.servo = servo;
        }

        /** Drives at {@code fraction} (-1..1) of the CR servo power limit; positive is always "forward". */
        public void drive(double fraction) {
            double demanded = MathUtil.clamp(fraction, -1.0, 1.0) * MathUtil.effectiveCrServoPowerLimit();
            double power = inverted ? -demanded : demanded;
            try {
                if (Double.isNaN(lastSent) || power != lastSent) {
                    servo.setPower(power);
                    lastSent = power;
                }
                commanded = demanded;
                controlled = true;
                logChange("power ", demanded);
            } catch (RuntimeException e) {
                fail("setPower", e);
            }
        }

        /** Drives at an absolute power (still capped by the power limit). */
        public void driveAbsolute(double power) {
            double limit = MathUtil.effectiveCrServoPowerLimit();
            drive(limit <= 0.0 ? 0.0 : power / limit);
        }

        public void stop() {
            if (!controlled && (Double.isNaN(lastSent) || lastSent == 0.0)) {
                return;
            }
            try {
                servo.setPower(0.0);
            } catch (RuntimeException e) {
                fail("setPower(0)", e);
            }
            LinkLog.info("'" + getName() + "' stopped (power 0)");
            lastSent = 0.0;
            commanded = 0.0;
            controlled = false;
        }

        /** Power the hub reports, in logical units (positive = forward). Throws RuntimeException if unreadable. */
        public double readPower() {
            double reported = servo.getPower();
            return inverted ? -reported : reported;
        }

        public boolean isControlled() {
            return controlled;
        }

        public double getCommandedPower() {
            return commanded;
        }
    }

    // ------------------------------------------------------------------ the registry

    private final Map<String, MotorEntry> motors = new LinkedHashMap<>();
    private final Map<String, ServoEntry> servos = new LinkedHashMap<>();
    private final Map<String, CrServoEntry> crServos = new LinkedHashMap<>();
    private final Map<String, Boolean> warnedUnknown = new LinkedHashMap<>();
    private boolean sessionActive = false;

    /** Finds every motor, servo and CR servo in the active configuration. Moves nothing. */
    public static DetectedDevices scan(HardwareMap hardwareMap) {
        DetectedDevices devices = new DetectedDevices();
        DeviceTuning tuning = new DeviceTuning(hardwareMap == null ? null : hardwareMap.appContext);
        for (Map.Entry<String, DcMotor> e : hardwareMap.dcMotor.entrySet()) {
            devices.motors.put(e.getKey(), new MotorEntry(e.getKey(), e.getValue(), tuning));
        }
        for (Map.Entry<String, Servo> e : hardwareMap.servo.entrySet()) {
            devices.servos.put(e.getKey(), new ServoEntry(e.getKey(), e.getValue(), tuning));
        }
        for (Map.Entry<String, CRServo> e : hardwareMap.crservo.entrySet()) {
            devices.crServos.put(e.getKey(), new CrServoEntry(e.getKey(), e.getValue(), tuning));
        }
        LinkLog.info("Detected " + devices.describe() + " in the robot configuration");
        String tuningText = devices.describeTuning();
        if (!tuningText.isEmpty()) {
            LinkLog.info("Direction / trim: " + tuningText);
        }
        if (!tuning.isPersistent()) {
            LinkLog.warn("The hub gave no settings storage: direction and trim changes are not remembered");
        }
        if (devices.count() == 0) {
            LinkLog.warn("No motors or servos are configured - add them in the Driver Station configuration");
        }
        return devices;
    }

    public String describe() {
        return motors.size() + " motor(s) " + names(motors.keySet()) + ", "
                + servos.size() + " servo(s) " + names(servos.keySet()) + ", "
                + crServos.size() + " CR servo(s) " + names(crServos.keySet());
    }

    /** "leftDrive INV; claw trim +13.5 deg" for the devices that are not at their defaults, or "". */
    public String describeTuning() {
        StringBuilder text = new StringBuilder();
        for (Entry entry : all()) {
            String tuning = entry.describeTuning();
            if (!tuning.isEmpty()) {
                if (text.length() > 0) {
                    text.append("; ");
                }
                text.append(entry.getName()).append(' ').append(tuning);
            }
        }
        return text.toString();
    }

    private static String names(Iterable<String> names) {
        StringBuilder sb = new StringBuilder("[");
        for (String n : names) {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(n);
        }
        return sb.append(']').toString();
    }

    public int count() {
        return motors.size() + servos.size() + crServos.size();
    }

    public MotorEntry motor(String name) {
        return motors.get(name);
    }

    public ServoEntry servo(String name) {
        return servos.get(name);
    }

    public CrServoEntry crServo(String name) {
        return crServos.get(name);
    }

    /** Any device by name (names are unique in a robot configuration), or null. */
    public Entry find(String name) {
        Entry e = motors.get(name);
        if (e == null) {
            e = servos.get(name);
        }
        if (e == null) {
            e = crServos.get(name);
        }
        return e;
    }

    /** Every device, in a stable order: motors, servos, CR servos. */
    public List<Entry> all() {
        List<Entry> list = new ArrayList<>();
        list.addAll(motors.values());
        list.addAll(servos.values());
        list.addAll(crServos.values());
        return list;
    }

    /** Error text of every device that has one. */
    public List<String> errors() {
        List<String> list = new ArrayList<>();
        for (Entry e : all()) {
            if (e.error != null) {
                list.add("'" + e.getName() + "': " + e.error);
            }
        }
        return list;
    }

    // ------------------------------------------------------------------ applying commands

    /** Applies an active command from the PC. Call every loop while armed. */
    public void apply(RemoteCommands.Command command, double dtSeconds) {
        sessionActive = true;
        for (Map.Entry<String, Double> e : command.motors.entrySet()) {
            MotorEntry entry = motors.get(e.getKey());
            if (entry != null) {
                entry.drive(e.getValue());
            } else {
                warnUnknown("motor", e.getKey());
            }
        }
        for (Map.Entry<String, Double> e : command.crServos.entrySet()) {
            CrServoEntry entry = crServos.get(e.getKey());
            if (entry != null) {
                entry.drive(e.getValue());
            } else {
                warnUnknown("CR servo", e.getKey());
            }
        }
        for (Map.Entry<String, Double> e : command.servos.entrySet()) {
            ServoEntry entry = servos.get(e.getKey());
            if (entry != null) {
                entry.setTarget(e.getValue());
            } else {
                warnUnknown("servo", e.getKey());
            }
        }
        updateServos(dtSeconds);
    }

    /** Advances every servo that has a target. Call every loop. */
    public void updateServos(double dtSeconds) {
        for (ServoEntry entry : servos.values()) {
            entry.update(dtSeconds);
        }
    }

    /**
     * Ends a PC session: every motor and CR servo is zeroed, servos freeze where they are. Cheap to
     * call every loop while disarmed (it only acts once per session).
     */
    public void endSession() {
        if (!sessionActive) {
            return;
        }
        sessionActive = false;
        stopAll();
    }

    /** Zero power on every motor/CR servo that was driven, and freeze servos. Never throws. */
    public void stopAll() {
        for (MotorEntry entry : motors.values()) {
            entry.stop();
        }
        for (CrServoEntry entry : crServos.values()) {
            entry.stop();
        }
        for (ServoEntry entry : servos.values()) {
            entry.hold();
        }
    }

    private void warnUnknown(String kind, String name) {
        if (!warnedUnknown.containsKey(kind + name)) {
            warnedUnknown.put(kind + name, Boolean.TRUE);
            LinkLog.warn("PC addressed a " + kind + " called '" + name + "' that is not in the robot configuration");
        }
    }
}
