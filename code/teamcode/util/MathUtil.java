package org.firstinspires.ftc.teamcode.util;

import org.firstinspires.ftc.teamcode.config.RobotConstants;

/** Small pure helpers (no SDK objects), easy to unit-test on a PC. */
public final class MathUtil {

    private MathUtil() {
    }

    /** Clamps {@code value} to [min, max]. NaN becomes {@code min} clamped toward 0 (never passes through). */
    public static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return Math.max(min, Math.min(max, 0.0));
        }
        return Math.max(min, Math.min(max, value));
    }

    /** Zero inside the deadband, otherwise rescaled so the output still reaches +-1. */
    public static double applyDeadband(double value, double deadband) {
        if (Math.abs(value) <= deadband) {
            return 0.0;
        }
        double scaled = (Math.abs(value) - deadband) / (1.0 - deadband);
        return Math.copySign(Math.min(1.0, scaled), value);
    }

    /** Moves {@code current} toward {@code target} by at most {@code maxStep}. */
    public static double moveToward(double current, double target, double maxStep) {
        double step = Math.abs(maxStep);
        if (Math.abs(target - current) <= step) {
            return target;
        }
        return current + Math.copySign(step, target - current);
    }

    /** Converts servo travel in degrees to servo position units (0..1 over SERVO_RANGE_DEGREES). */
    public static double servoDegreesToPositionUnits(double degrees) {
        return degrees / RobotConstants.SERVO_RANGE_DEGREES;
    }

    /** The motor power limit actually enforced: MOTOR_POWER_LIMIT capped by the absolute max. */
    public static double effectiveMotorPowerLimit() {
        return clamp(RobotConstants.MOTOR_POWER_LIMIT, 0.0,
                Math.min(RobotConstants.MOTOR_POWER_ABSOLUTE_MAX, 1.0));
    }

    /** The continuous-rotation servo power limit actually enforced. */
    public static double effectiveCrServoPowerLimit() {
        return clamp(RobotConstants.CR_SERVO_POWER_LIMIT, 0.0, 1.0);
    }
}
