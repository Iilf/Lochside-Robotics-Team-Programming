package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import java.util.Locale;

@TeleOp(name = "REV Hub: Debug", group = "Debug")
public class RevControlHubTestTeleOp extends LinearOpMode {

    RevControlHubHardware robot = new RevControlHubHardware();

    // Speeds, ramp rate and deadband live in RevControlHubHardware, so Drive mode and Debug mode
    // always drive the same. Change them there, once.

    private double currentMotor0Power = 0.0;
    private double currentMotor1Power = 0.0;

    // Turbo Toggle State
    private boolean isTurboMode = false;
    private boolean previousXState = false;

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);

        telemetry.addData("Status", "Initialized. Press Play to Start TeleOp Test.");
        telemetry.addData("Config", "%s", RevControlHubHardware.describeConfig());
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // --- 1. TURBO TOGGLE & HAPTIC RUMBLE (X BUTTON) ---
            boolean currentXState = gamepad1.x;
            if (currentXState && !previousXState) {
                isTurboMode = !isTurboMode;
                
                if (isTurboMode) {
                    gamepad1.rumble(200); // 200ms pulse for Turbo ON
                } else {
                    gamepad1.rumbleBlips(2); // Two quick blips for Turbo OFF
                }
            }
            previousXState = currentXState;

            double speedMultiplier = isTurboMode ? RobotSettings.FAST_SPEED : RobotSettings.SLOW_SPEED;


            // --- 2. RIGHT JOYSTICK DRIVE (EXPO CURVE + DEADBAND) ---
            double filteredY = applyDeadband(-gamepad1.right_stick_y, RobotSettings.JOYSTICK_DEADBAND);
            double filteredX = applyDeadband(gamepad1.right_stick_x, RobotSettings.JOYSTICK_DEADBAND);

            // Cubed inputs for micro-precision at small stick tilts
            double throttle = Math.pow(filteredY, 3) * speedMultiplier;
            double turn = Math.pow(filteredX, 3) * speedMultiplier;

            double targetMotor0Power = throttle + turn; // Left Wheel
            double targetMotor1Power = throttle - turn; // Right Wheel

            double maxPower = Math.max(Math.abs(targetMotor0Power), Math.abs(targetMotor1Power));
            if (maxPower > 1.0) {
                targetMotor0Power /= maxPower;
                targetMotor1Power /= maxPower;
            }

            // Acceleration/deceleration ramping
            currentMotor0Power = rampPower(currentMotor0Power, targetMotor0Power, RobotSettings.MAX_RAMP_RATE);
            currentMotor1Power = rampPower(currentMotor1Power, targetMotor1Power, RobotSettings.MAX_RAMP_RATE);

            if (robot.motor0 != null) robot.motor0.setPower(currentMotor0Power);
            if (robot.motor1 != null) robot.motor1.setPower(currentMotor1Power);


            // --- 3. LEFT JOYSTICK SERVOS (SELF-CENTERING) ---
            double filteredServoY = applyDeadband(gamepad1.left_stick_y, RobotSettings.JOYSTICK_DEADBAND);
            double filteredServoX = applyDeadband(gamepad1.left_stick_x, RobotSettings.JOYSTICK_DEADBAND);

            double servo0Pos = stickToServo(-filteredServoY, RobotSettings.SERVO_0_MIN, RobotSettings.SERVO_0_MAX);
            double servo1Pos = stickToServo(filteredServoX, RobotSettings.SERVO_1_MIN, RobotSettings.SERVO_1_MAX);

            robot.setServo0(servo0Pos);
            robot.setServo1(servo1Pos);


            // --- 4. TELEMETRY DISPLAY ---
            telemetry.addData("=== CONFIG ===", "%s", RevControlHubHardware.describeConfig());
            telemetry.addData("=== BATTERY ===", "%.2f V", robot.getBatteryVoltage());
            telemetry.addData("=== MODE ===", "Turbo: %s (Press X)",
                    isTurboMode ? String.format(Locale.US, "ON [%.0f%%]", RobotSettings.FAST_SPEED * 100)
                            : String.format(Locale.US, "OFF [%.0f%%]", RobotSettings.SLOW_SPEED * 100));
            telemetry.addData("=== MOTORS ===", "L: %.2f | R: %.2f", currentMotor0Power, currentMotor1Power);
            telemetry.addData("=== SERVO 0 ===", "%.2f  = %3.0f deg  (%.2f..%.2f | trim %+.0f)",
                    servo0Pos, RevControlHubHardware.servoDegrees(servo0Pos),
                    RobotSettings.SERVO_0_MIN, RobotSettings.SERVO_0_MAX, RobotSettings.SERVO_0_TRIM_DEGREES);
            telemetry.addData("=== SERVO 1 ===", "%.2f  = %3.0f deg  (%.2f..%.2f | trim %+.0f)",
                    servo1Pos, RevControlHubHardware.servoDegrees(servo1Pos),
                    RobotSettings.SERVO_1_MIN, RobotSettings.SERVO_1_MAX, RobotSettings.SERVO_1_TRIM_DEGREES);

            if (robot.imu != null) {
                telemetry.addData("=== IMU YAW ===", "%.2f deg", robot.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
            }

            telemetry.update();
            sleep(20);
        }

        robot.stopDrive();
    }

    /** Maps a stick (-1..1) onto a servo's allowed range, so full deflection just reaches the limits. */
    private static double stickToServo(double stick, double min, double max) {
        double centre = (min + max) / 2.0;
        double half = (max - min) / 2.0;
        double clamped = Math.max(-1.0, Math.min(1.0, stick));
        return centre + clamped * half;
    }

    private double applyDeadband(double input, double threshold) {
        // A deadband of 1.0 would divide by zero; keep it usable.
        double t = Math.min(0.9, Math.max(0.0, threshold));
        if (Math.abs(input) < t) {
            return 0.0;
        }
        return (input - Math.signum(input) * t) / (1.0 - t);
    }

    private double rampPower(double currentPower, double targetPower, double maxRate) {
        double delta = targetPower - currentPower;
        if (Math.abs(delta) > maxRate) {
            return currentPower + Math.signum(delta) * maxRate;
        } else {
            return targetPower;
        }
    }
}