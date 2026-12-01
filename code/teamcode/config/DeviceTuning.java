package org.firstinspires.ftc.teamcode.config;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

/**
 * Direction and trim for each device - the two things that differ on every robot. Think of this
 * as the robot's settings: set them once on the Driver Station, they are remembered on the hub,
 * and no code change or redeploy is needed.
 *
 * <p>Resolution order, highest first:
 * <ol>
 *   <li>the value saved on the hub (BB 1: <b>X</b> inverts the selected device, <b>D-pad left/right</b>
 *       trims a servo, <b>BACK</b> forgets the saved values for the selected device);</li>
 *   <li>the per-name lists in {@link RobotConstants} ({@code MOTOR_INVERTED}, {@code SERVO_INVERTED},
 *       {@code CR_SERVO_INVERTED}, {@code SERVO_TRIM});</li>
 *   <li>the matching {@code *_DEFAULT} value in {@link RobotConstants}.</li>
 * </ol>
 *
 * <p>Everything above {@code DetectedDevices} - the OpModes, verification, telemetry, the PC app -
 * always works in <b>logical</b> values: forward is positive, 0.0-1.0 is the mechanical travel of a
 * servo. This class only decides how a logical value becomes a hardware command: an inverted motor
 * gets the negated power, an inverted servo the mirrored position (1 - position), and a servo trim
 * is an offset added to its logical position before it is sent.
 *
 * <p>If the hub cannot give us storage (it should not happen), the values still work for the
 * current OpMode run, they are simply not remembered.
 */
public final class DeviceTuning {

    public static final String KIND_MOTOR = "motor";
    public static final String KIND_SERVO = "servo";
    public static final String KIND_CR_SERVO = "crservo";

    private static final String PREFS_NAME = "biobuzz_device_tuning";
    private static final String KEY_INVERTED = "inverted:";
    private static final String KEY_TRIM = "trim:";

    private final SharedPreferences prefs;

    public DeviceTuning(Context context) {
        SharedPreferences opened = null;
        try {
            if (context != null) {
                opened = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        } catch (RuntimeException ignored) {
            // No storage (or a context that does not support it): stay memory-only.
        }
        prefs = opened;
    }

    /** false when changes are only remembered until the OpMode stops. */
    public boolean isPersistent() {
        return prefs != null;
    }

    /** True when this device turns the other way. */
    public boolean isInverted(String kind, String name) {
        Boolean saved = readBoolean(KEY_INVERTED + kind + ":" + name);
        if (saved != null) {
            return saved;
        }
        Boolean listed = invertedNames(kind).get(name);
        if (listed != null) {
            return listed;
        }
        return invertedDefault(kind);
    }

    /** Servo trim in DEGREES (13.5 degrees = 5 % of a 270 degree servo), clamped to the allowed range. */
    public double trimDegrees(String name) {
        if (prefs != null && prefs.contains(KEY_TRIM + name)) {
            try {
                return clampTrimDegrees(prefs.getFloat(KEY_TRIM + name, 0.0f));
            } catch (ClassCastException ignored) {
                // Wrong type in storage: fall through to the constants.
            }
        }
        Double listed = RobotConstants.SERVO_TRIM.get(name);
        if (listed != null) {
            return clampTrimDegrees(listed);
        }
        return clampTrimDegrees(RobotConstants.SERVO_TRIM_DEFAULT);
    }

    /** Saves the direction for this device on the hub (best effort). */
    public void setInverted(String kind, String name, boolean inverted) {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().putBoolean(KEY_INVERTED + kind + ":" + name, inverted).apply();
        } catch (RuntimeException ignored) {
            // Not fatal: the value is already applied in memory by the caller.
        }
    }

    /** Saves the trim for this servo, in degrees, on the hub (best effort). */
    public void setTrimDegrees(String name, double degrees) {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().putFloat(KEY_TRIM + name, (float) clampTrimDegrees(degrees)).apply();
        } catch (RuntimeException ignored) {
            // Not fatal: the value is already applied in memory by the caller.
        }
    }

    /** Forgets everything saved for this device, so the values from RobotConstants apply again. */
    public void reset(String kind, String name) {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().remove(KEY_INVERTED + kind + ":" + name).remove(KEY_TRIM + name).apply();
        } catch (RuntimeException ignored) {
            // Nothing to do.
        }
    }

    /** True when the hub holds a saved value for this device. */
    public boolean hasSavedValues(String kind, String name) {
        if (prefs == null) {
            return false;
        }
        try {
            return prefs.contains(KEY_INVERTED + kind + ":" + name) || prefs.contains(KEY_TRIM + name);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    // ------------------------------------------------------------------ internals

    private Boolean readBoolean(String key) {
        if (prefs == null || !prefs.contains(key)) {
            return null;
        }
        try {
            return prefs.getBoolean(key, false);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static Map<String, Boolean> invertedNames(String kind) {
        if (KIND_MOTOR.equals(kind)) {
            return RobotConstants.MOTOR_INVERTED;
        }
        if (KIND_CR_SERVO.equals(kind)) {
            return RobotConstants.CR_SERVO_INVERTED;
        }
        return RobotConstants.SERVO_INVERTED;
    }

    private static boolean invertedDefault(String kind) {
        if (KIND_MOTOR.equals(kind)) {
            return RobotConstants.MOTOR_INVERTED_DEFAULT;
        }
        if (KIND_CR_SERVO.equals(kind)) {
            return RobotConstants.CR_SERVO_INVERTED_DEFAULT;
        }
        return RobotConstants.SERVO_INVERTED_DEFAULT;
    }

    private static double clampTrimDegrees(double degrees) {
        if (Double.isNaN(degrees) || Double.isInfinite(degrees)) {
            return 0.0;
        }
        double limit = Math.abs(RobotConstants.SERVO_TRIM_LIMIT);
        return Math.max(-limit, Math.min(limit, degrees));
    }
}