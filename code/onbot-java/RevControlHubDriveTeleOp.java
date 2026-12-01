package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * NORMAL DRIVE MODE - the one to use when you just want to drive.
 *
 * <p>It drives exactly like Debug mode: same speeds, same ramp, same ramp-up, and the same direction
 * and trim settings from {@link RevControlHubHardware}. The difference is the screen - this one shows
 * two lines, so nothing gets in the way of the numbers a driver actually needs.
 *
 * <p>Use "REV Hub: Debug" instead when something is wrong and you want to see what the robot thinks.
 *
 * <pre>
 *   right stick Y   throttle, up = forward
 *   right stick X   turn
 *   left stick      servo 0 (up/down) and servo 1 (left/right)
 *   X               turbo on / off (the gamepad buzzes)
 * </pre>
 */
@TeleOp(name = "REV Hub: Drive", group = "Drive")
public class RevControlHubDriveTeleOp extends LinearOpMode {

    RevControlHubHardware robot = new RevControlHubHardware();

    private double motor0Power = 0.0;
    private double motor1Power = 0.0;
    private double sent0 = Double.NaN;
    private double sent1 = Double.NaN;
    private boolean turbo = false;
    private boolean previousX = false;

    // Cached values, so the loop does not read the battery or rebuild strings fifty times a second.
    private double batteryVolts = 0.0;
    private long lastBatteryMs = 0L;
    private long lastTelemetryMs = 0L;

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);

        telemetry.addData("Status", "Ready - press START to drive");
        telemetry.addData("Speed", "%s", speedText());
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Turbo: tap X. The gamepad tells you which way it went.
            if (gamepad1.x && !previousX) {
                turbo = !turbo;
                if (turbo) {
                    gamepad1.rumble(150);
                } else {
                    gamepad1.rumbleBlips(2);
                }
            }
            previousX = gamepad1.x;

            double speed = turbo ? RobotSettings.FAST_SPEED : RobotSettings.SLOW_SPEED;

            // Cubic input keeps small stick movements gentle; the speed multiplier is the turbo setting.
            double throttle = Math.pow(applyDeadband(-gamepad1.right_stick_y), 3) * speed;
            double turn = Math.pow(applyDeadband(gamepad1.right_stick_x), 3) * speed;

            double targetLeft = throttle + turn;
            double targetRight = throttle - turn;
            double max = Math.max(Math.abs(targetLeft), Math.abs(targetRight));
            if (max > 1.0) {
                targetLeft /= max;
                targetRight /= max;
            }

            motor0Power = ramp(motor0Power, targetLeft);
            motor1Power = ramp(motor1Power, targetRight);

            // Only re-command a motor when the number actually changed: a held stick used to send the same
            // power to the hub fifty times a second.
            if (robot.motor0 != null && changed(motor0Power, sent0)) {
                robot.motor0.setPower(motor0Power);
                sent0 = motor0Power;
            }
            if (robot.motor1 != null && changed(motor1Power, sent1)) {
                robot.motor1.setPower(motor1Power);
                sent1 = motor1Power;
            }

            // Servos follow the left stick and return to centre when it is released.
            double upDown = applyDeadband(-gamepad1.left_stick_y);
            double leftRight = applyDeadband(gamepad1.left_stick_x);
            if (robot.servo0 != null) {
                robot.setServo0(stickToServo(upDown, RobotSettings.SERVO_0_MIN, RobotSettings.SERVO_0_MAX));
            }
            if (robot.servo1 != null) {
                robot.setServo1(stickToServo(leftRight, RobotSettings.SERVO_1_MIN, RobotSettings.SERVO_1_MAX));
            }

            long now = System.currentTimeMillis();
            if (now - lastBatteryMs >= RobotSettings.BATTERY_READ_INTERVAL_MS) {
                batteryVolts = robot.getBatteryVoltage();
                lastBatteryMs = now;
            }
            if (now - lastTelemetryMs >= RobotSettings.TELEMETRY_INTERVAL_MS) {
                telemetry.addData("Battery", "%.1f V", batteryVolts);
                telemetry.addData("Speed", "%s", speedText());
                telemetry.update();
                lastTelemetryMs = now;
            }
            sleep(20);
        }

        // Leaving the OpMode must never leave a wheel driving.
        if (robot.motor0 != null) {
            robot.motor0.setPower(0);
        }
        if (robot.motor1 != null) {
            robot.motor1.setPower(0);
        }
    }

    private String speedText() {
        return turbo ? "TURBO" : "slow - press X for turbo";
    }

    /** True when a power value is worth sending again (or has never been sent). */
    private static boolean changed(double value, double lastSent) {
        return Double.isNaN(lastSent) || Math.abs(value - lastSent) >= RobotSettings.MOTOR_WRITE_EPSILON;
    }

    /** Maps a stick (-1..1) onto a servo's allowed range, so full deflection just reaches the limits. */
    private static double stickToServo(double stick, double min, double max) {
        double centre = (min + max) / 2.0;
        double half = (max - min) / 2.0;
        double clamped = Math.max(-1.0, Math.min(1.0, stick));
        return centre + clamped * half;
    }

    private static double applyDeadband(double input) {
        // A deadband of 1.0 would divide by zero; keep it usable.
        double threshold = Math.min(0.9, Math.max(0.0, RobotSettings.JOYSTICK_DEADBAND));
        if (Math.abs(input) < threshold) {
            return 0.0;
        }
        return (input - Math.signum(input) * threshold) / (1.0 - threshold);
    }

    private static double ramp(double current, double target) {
        double delta = target - current;
        if (Math.abs(delta) > RobotSettings.MAX_RAMP_RATE) {
            return current + Math.signum(delta) * RobotSettings.MAX_RAMP_RATE;
        }
        return target;
    }
}