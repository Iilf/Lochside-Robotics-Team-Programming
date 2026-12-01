package org.firstinspires.ftc.teamcode.control;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.util.MathUtil;

/**
 * Turns raw gamepad values into clean, driver-intent values (deadbanded, sign-corrected).
 *
 * <p>FTC reports stick Y as NEGATIVE when pushed UP. This class flips it, so in the processed
 * values "up" is always positive = forward.
 */
public final class GamepadController {

    /** Immutable snapshot of one loop's processed gamepad input. */
    public static final class State {
        public final double rawLeftX;
        public final double rawLeftY;
        public final double rawRightX;
        public final double rawRightY;
        public final double leftTrigger;
        public final double rightTrigger;

        /** Motor / CR-servo command, -1..1, positive = forward: right stick Y, overridden by R2 - L2. */
        public final double motorCommand;
        /** True when L2 and/or R2 are overriding the right stick. */
        public final boolean triggerOverrideActive;
        /** Servo nudge command, -1..1, positive = up: left stick Y. */
        public final double servoCommand;

        public final boolean startPressed;
        public final boolean backPressed;
        public final boolean dpadUp;
        public final boolean dpadDown;
        public final boolean dpadLeft;
        public final boolean dpadRight;
        public final boolean a;
        public final boolean b;
        public final boolean x;

        State(double rawLeftX, double rawLeftY, double rawRightX, double rawRightY,
              double leftTrigger, double rightTrigger, double motorCommand, boolean triggerOverrideActive,
              double servoCommand, boolean startPressed, boolean backPressed,
              boolean dpadUp, boolean dpadDown, boolean dpadLeft, boolean dpadRight,
              boolean a, boolean b, boolean x) {
            this.rawLeftX = rawLeftX;
            this.rawLeftY = rawLeftY;
            this.rawRightX = rawRightX;
            this.rawRightY = rawRightY;
            this.leftTrigger = leftTrigger;
            this.rightTrigger = rightTrigger;
            this.motorCommand = motorCommand;
            this.triggerOverrideActive = triggerOverrideActive;
            this.servoCommand = servoCommand;
            this.startPressed = startPressed;
            this.backPressed = backPressed;
            this.dpadUp = dpadUp;
            this.dpadDown = dpadDown;
            this.dpadLeft = dpadLeft;
            this.dpadRight = dpadRight;
            this.a = a;
            this.b = b;
            this.x = x;
        }

        /** An all-zero state (used before the first read). */
        public static State neutral() {
            return new State(0, 0, 0, 0, 0, 0, 0, false, 0, false, false,
                    false, false, false, false, false, false, false);
        }
    }

    /** Reads and processes a real FTC gamepad. */
    public State read(Gamepad gamepad) {
        double deadband = RobotConstants.JOYSTICK_DEADBAND;
        double stick = MathUtil.applyDeadband(-gamepad.right_stick_y, deadband);
        double r2 = gamepad.right_trigger > RobotConstants.TRIGGER_THRESHOLD ? gamepad.right_trigger : 0.0;
        double l2 = gamepad.left_trigger > RobotConstants.TRIGGER_THRESHOLD ? gamepad.left_trigger : 0.0;
        boolean override = r2 > 0.0 || l2 > 0.0;
        double motor = MathUtil.clamp(override ? (r2 - l2) : stick, -1.0, 1.0);
        double servo = MathUtil.applyDeadband(-gamepad.left_stick_y, deadband);
        return new State(gamepad.left_stick_x, gamepad.left_stick_y, gamepad.right_stick_x, gamepad.right_stick_y,
                gamepad.left_trigger, gamepad.right_trigger, motor, override, servo,
                gamepad.start, gamepad.back, gamepad.dpad_up, gamepad.dpad_down,
                gamepad.dpad_left, gamepad.dpad_right, gamepad.a, gamepad.b, gamepad.x);
    }
}
