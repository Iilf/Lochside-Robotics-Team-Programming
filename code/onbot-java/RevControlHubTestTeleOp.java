package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "REV Hub: Pro Arcade & Servo TeleOp", group = "Testing")
public class RevControlHubTestTeleOp extends LinearOpMode {

    RevControlHubHardware robot = new RevControlHubHardware();

    // Tuning Parameters
    private static final double MAX_RAMP_RATE = 0.05; // Acceleration smoothing rate
    private static final double DEADBAND = 0.05;      // Joystick drift threshold

    private double currentMotor0Power = 0.0;
    private double currentMotor1Power = 0.0;

    // Turbo Toggle State
    private boolean isTurboMode = false;
    private boolean previousXState = false;

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);

        telemetry.addData("Status", "Initialized. Press Play to Start TeleOp Test.");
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

            double speedMultiplier = isTurboMode ? 1.0 : 0.5;


            // --- 2. RIGHT JOYSTICK DRIVE (EXPO CURVE + DEADBAND) ---
            double filteredY = applyDeadband(-gamepad1.right_stick_y, DEADBAND);
            double filteredX = applyDeadband(gamepad1.right_stick_x, DEADBAND);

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
            currentMotor0Power = rampPower(currentMotor0Power, targetMotor0Power, MAX_RAMP_RATE);
            currentMotor1Power = rampPower(currentMotor1Power, targetMotor1Power, MAX_RAMP_RATE);

            if (robot.motor0 != null) robot.motor0.setPower(currentMotor0Power);
            if (robot.motor1 != null) robot.motor1.setPower(currentMotor1Power);


            // --- 3. LEFT JOYSTICK SERVOS (SELF-CENTERING) ---
            double filteredServoY = applyDeadband(gamepad1.left_stick_y, DEADBAND);
            double filteredServoX = applyDeadband(gamepad1.left_stick_x, DEADBAND);

            double servo0Pos = 0.5 - (filteredServoY * 0.5); // Servo 0 (Y-Axis)
            double servo1Pos = 0.5 + (filteredServoX * 0.5); // Servo 1 (X-Axis)

            if (robot.servo0 != null) robot.servo0.setPosition(servo0Pos);
            if (robot.servo1 != null) robot.servo1.setPosition(servo1Pos);


            // --- 4. TELEMETRY DISPLAY ---
            telemetry.addData("=== BATTERY ===", "%.2f V", robot.getBatteryVoltage());
            telemetry.addData("=== MODE ===", "Turbo: %s (Press X)", isTurboMode ? "ON [100%%]" : "OFF [50%%]");
            telemetry.addData("=== MOTORS ===", "L: %.2f | R: %.2f", currentMotor0Power, currentMotor1Power);
            telemetry.addData("=== SERVOS ===", "S0: %.2f | S1: %.2f", servo0Pos, servo1Pos);

            if (robot.imu != null) {
                telemetry.addData("=== IMU YAW ===", "%.2f deg", robot.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
            }

            telemetry.update();
            sleep(20);
        }
    }

    private double applyDeadband(double input, double threshold) {
        if (Math.abs(input) < threshold) {
            return 0.0;
        }
        return (input - Math.signum(input) * threshold) / (1.0 - threshold);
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