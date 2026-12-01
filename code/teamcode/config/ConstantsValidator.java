package org.firstinspires.ftc.teamcode.config;

import java.util.ArrayList;
import java.util.List;

/**
 * Sanity-checks {@link RobotConstants}. A typo such as a power limit of 3.0 is caught here at
 * init, and the OpModes then refuse to move hardware.
 */
public final class ConstantsValidator {

    private ConstantsValidator() {
    }

    /** @return an empty list when everything is valid, otherwise one message per problem. */
    public static List<String> validate() {
        List<String> errors = new ArrayList<>();

        requireTrue(RobotConstants.MOTOR_POWER_ABSOLUTE_MAX > 0.0 && RobotConstants.MOTOR_POWER_ABSOLUTE_MAX <= 1.0,
                "MOTOR_POWER_ABSOLUTE_MAX must be in (0, 1]", errors);
        requireTrue(RobotConstants.MOTOR_POWER_LIMIT > 0.0 && RobotConstants.MOTOR_POWER_LIMIT <= 1.0,
                "MOTOR_POWER_LIMIT must be in (0, 1]", errors);
        requireTrue(RobotConstants.CR_SERVO_POWER_LIMIT > 0.0 && RobotConstants.CR_SERVO_POWER_LIMIT <= 1.0,
                "CR_SERVO_POWER_LIMIT must be in (0, 1]", errors);
        requireTrue(RobotConstants.SERVO_SPEED_PER_SECOND > 0.0, "SERVO_SPEED_PER_SECOND must be > 0", errors);
        requireTrue(RobotConstants.SERVO_COMMAND_EPSILON >= 0.0 && RobotConstants.SERVO_COMMAND_EPSILON < 0.1,
                "SERVO_COMMAND_EPSILON must be in [0, 0.1)", errors);
        requireTrue(RobotConstants.SERVO_RANGE_DEGREES > 0.0, "SERVO_RANGE_DEGREES must be > 0", errors);

        requireTrue(RobotConstants.VERIFY_MOTOR_POWER > 0.0 && RobotConstants.VERIFY_MOTOR_POWER <= 1.0,
                "VERIFY_MOTOR_POWER must be in (0, 1]", errors);
        requireTrue(RobotConstants.VERIFY_MOTOR_MOVE_COUNTS >= 1, "VERIFY_MOTOR_MOVE_COUNTS must be >= 1", errors);
        requireTrue(RobotConstants.VERIFY_MOTOR_TIMEOUT_SECONDS > 0.0 && RobotConstants.VERIFY_MOTOR_TIMEOUT_SECONDS <= 10.0,
                "VERIFY_MOTOR_TIMEOUT_SECONDS must be in (0, 10]", errors);
        requireTrue(RobotConstants.VERIFY_RETURN_TOLERANCE_COUNTS >= 1, "VERIFY_RETURN_TOLERANCE_COUNTS must be >= 1", errors);
        requireTrue(RobotConstants.VERIFY_SERVO_MOVE_DEGREES > 0.0
                        && RobotConstants.VERIFY_SERVO_MOVE_DEGREES <= RobotConstants.SERVO_RANGE_DEGREES / 4.0,
                "VERIFY_SERVO_MOVE_DEGREES must be > 0 and <= a quarter of SERVO_RANGE_DEGREES", errors);
        requireTrue(RobotConstants.VERIFY_SERVO_HOLD_SECONDS > 0.0 && RobotConstants.VERIFY_SERVO_HOLD_SECONDS <= 5.0,
                "VERIFY_SERVO_HOLD_SECONDS must be in (0, 5]", errors);
        requireTrue(RobotConstants.VERIFY_CR_POWER > 0.0 && RobotConstants.VERIFY_CR_POWER <= 1.0,
                "VERIFY_CR_POWER must be in (0, 1]", errors);
        requireTrue(RobotConstants.VERIFY_CR_SECONDS > 0.0 && RobotConstants.VERIFY_CR_SECONDS <= 5.0,
                "VERIFY_CR_SECONDS must be in (0, 5]", errors);
        requireTrue(RobotConstants.VERIFY_READBACK_TOLERANCE > 0.0 && RobotConstants.VERIFY_READBACK_TOLERANCE < 0.5,
                "VERIFY_READBACK_TOLERANCE must be in (0, 0.5)", errors);

        requireTrue(RobotConstants.SERVO_TRIM_STEP > 0.0
                        && RobotConstants.SERVO_TRIM_STEP <= RobotConstants.SERVO_TRIM_LIMIT,
                "SERVO_TRIM_STEP must be in (0, SERVO_TRIM_LIMIT] degrees", errors);
        requireTrue(RobotConstants.SERVO_TRIM_LIMIT > 0.0
                        && RobotConstants.SERVO_TRIM_LIMIT <= RobotConstants.SERVO_RANGE_DEGREES / 2.0,
                "SERVO_TRIM_LIMIT must be in (0, half the servo travel] degrees", errors);
        requireTrue(validTrim(RobotConstants.SERVO_TRIM_DEFAULT),
                "SERVO_TRIM_DEFAULT must be within +-" + RobotConstants.SERVO_TRIM_LIMIT + " degrees", errors);
        for (java.util.Map.Entry<String, Double> trim : RobotConstants.SERVO_TRIM.entrySet()) {
            requireTrue(trim.getValue() != null && validTrim(trim.getValue()),
                    "SERVO_TRIM for '" + trim.getKey() + "' must be within +-"
                            + RobotConstants.SERVO_TRIM_LIMIT + " degrees",
                    errors);
        }

        requireTrue(RobotConstants.JOYSTICK_DEADBAND >= 0.0 && RobotConstants.JOYSTICK_DEADBAND < 0.5,
                "JOYSTICK_DEADBAND must be in [0, 0.5)", errors);
        requireTrue(RobotConstants.TRIGGER_THRESHOLD >= 0.0 && RobotConstants.TRIGGER_THRESHOLD < 1.0,
                "TRIGGER_THRESHOLD must be in [0, 1)", errors);
        requireTrue(RobotConstants.GAMEPAD_SERVO_SPEED_PER_SECOND > 0.0,
                "GAMEPAD_SERVO_SPEED_PER_SECOND must be > 0", errors);

        requireTrue(RobotConstants.MAX_LOOP_DT_SECONDS > 0.0 && RobotConstants.MAX_LOOP_DT_SECONDS <= 1.0,
                "MAX_LOOP_DT_SECONDS must be in (0, 1]", errors);
        requireTrue(RobotConstants.TELEMETRY_INTERVAL_MS >= 20, "TELEMETRY_INTERVAL_MS must be >= 20", errors);

        requireTrue(RobotConstants.LINK_PORT >= 1024 && RobotConstants.LINK_PORT <= 65535,
                "LINK_PORT must be in 1024..65535", errors);
        requireTrue(RobotConstants.LINK_COMMAND_TIMEOUT_MS >= 100 && RobotConstants.LINK_COMMAND_TIMEOUT_MS <= 5000,
                "LINK_COMMAND_TIMEOUT_MS must be in 100..5000", errors);
        requireTrue(RobotConstants.LINK_SNAPSHOT_INTERVAL_MS >= 20, "LINK_SNAPSHOT_INTERVAL_MS must be >= 20", errors);
        requireTrue(RobotConstants.LINK_LOG_CAPACITY >= 50 && RobotConstants.LINK_LOG_CAPACITY <= 5000,
                "LINK_LOG_CAPACITY must be in 50..5000", errors);
        requireTrue(RobotConstants.LINK_ACCESS_TOKEN != null && !RobotConstants.LINK_ACCESS_TOKEN.isEmpty(),
                "LINK_ACCESS_TOKEN must not be empty", errors);
        return errors;
    }

    /** A trim, in degrees, must be a real number the servo can actually use. */
    private static boolean validTrim(double trim) {
        return !Double.isNaN(trim) && !Double.isInfinite(trim)
                && Math.abs(trim) <= RobotConstants.SERVO_TRIM_LIMIT;
    }

    private static void requireTrue(boolean condition, String message, List<String> errors) {
        if (!condition) {
            errors.add(message);
        }
    }
}
