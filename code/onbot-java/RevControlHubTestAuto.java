package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Autonomous(name = "REV Hub: HD Hex Autonomous Routine", group = "Autonomous")
public class RevControlHubTestAuto extends LinearOpMode {

    RevControlHubHardware robot = new RevControlHubHardware();

    // Every number this routine uses - distances, angles, powers, wheel size, counts per inch - is in
    // RobotSettings.java. Nothing to change in this file.

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);

        if (robot.motor0 != null) {
            robot.motor0.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            robot.motor0.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        if (robot.motor1 != null) {
            robot.motor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            robot.motor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        telemetry.addData("Status", "Initialized & Encoders Reset.");
        telemetry.addData("Battery Voltage", "%.2f V", robot.getBatteryVoltage());
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {

            // Step 1: Center Servos
            setServos(RobotSettings.SERVO_CENTRE, RobotSettings.SERVO_CENTRE);
            sleep(500);

            // Step 2: drive forward
            telemetry.addData("Auto Step", "1/5: Driving Forward %.0f in", RobotSettings.DRIVE_1_INCHES);
            telemetry.update();
            driveDistance(RobotSettings.DRIVE_1_INCHES, RobotSettings.DRIVE_POWER);

            // Step 3: Actuate Servos
            telemetry.addData("Auto Step", "2/5: Actuating Servos");
            telemetry.update();
            setServos(RobotSettings.SERVO_0_ACTIVE_POSITION, RobotSettings.SERVO_1_ACTIVE_POSITION);
            sleep(1000);

            // Step 4: turn on the IMU
            telemetry.addData("Auto Step", "3/5: Turning %.0f deg", RobotSettings.TURN_DEGREES);
            telemetry.update();
            turnToAngle(RobotSettings.TURN_DEGREES, RobotSettings.TURN_POWER);

            // Step 5: drive again
            telemetry.addData("Auto Step", "4/5: Driving Forward %.0f in", RobotSettings.DRIVE_2_INCHES);
            telemetry.update();
            driveDistance(RobotSettings.DRIVE_2_INCHES, RobotSettings.DRIVE_POWER);

            // Step 6: Reset Servos & Store Heading
            telemetry.addData("Auto Step", "5/5: Resetting Servos");
            telemetry.update();
            setServos(RobotSettings.SERVO_CENTRE, RobotSettings.SERVO_CENTRE);
            sleep(500);

            if (robot.imu != null) {
                PoseStorage.lastHeading = robot.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            }

            telemetry.addData("Status", "Autonomous Routine Complete!");
            telemetry.update();
        }
    }

    private void driveDistance(double inches, double power) {
        if (!opModeIsActive() || robot.motor0 == null || robot.motor1 == null) return;

        int moveTicks = (int) (inches * RobotSettings.COUNTS_PER_INCH);
        int targetLeft = robot.motor0.getCurrentPosition() + moveTicks;
        int targetRight = robot.motor1.getCurrentPosition() + moveTicks;

        robot.motor0.setTargetPosition(targetLeft);
        robot.motor1.setTargetPosition(targetRight);

        robot.motor0.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        robot.motor1.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        robot.motor0.setPower(Math.abs(power));
        robot.motor1.setPower(Math.abs(power));

        // Let the controller actually take the command before asking isBusy(): right after the mode change it
        // can report "not busy" for a tick, and the loop below would then exit before the robot moved.
        sleep(100);

        long started = System.currentTimeMillis();
        long lastPrint = 0L;
        while (opModeIsActive() && robot.motor0.isBusy() && robot.motor1.isBusy()) {
            long now = System.currentTimeMillis();
            if (now - started > RobotSettings.DRIVE_TIMEOUT_MS) {
                telemetry.addData("Driving", "gave up after %.0f s - a wheel is blocked or slipping",
                        RobotSettings.DRIVE_TIMEOUT_MS / 1000.0);
                telemetry.update();
                break;
            }
            // This loop used to run flat out: thousands of telemetry updates a second. Ten a second is plenty.
            if (now - lastPrint >= RobotSettings.TELEMETRY_INTERVAL_MS) {
                lastPrint = now;
                telemetry.addData("Driving", "Target: %.1f in (%d ticks)", inches, moveTicks);
                telemetry.addData("Motor 0 Ticks", "%d / %d", robot.motor0.getCurrentPosition(), targetLeft);
                telemetry.addData("Motor 1 Ticks", "%d / %d", robot.motor1.getCurrentPosition(), targetRight);
                telemetry.update();
            }
            sleep(20);
        }

        robot.motor0.setPower(0);
        robot.motor1.setPower(0);

        robot.motor0.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        robot.motor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    private void turnToAngle(double targetHeading, double power) {
        if (!opModeIsActive() || robot.imu == null) return;

        robot.imu.resetYaw();

        double error = targetHeading;
        long started = System.currentTimeMillis();
        long lastPrint = 0L;
        while (opModeIsActive() && Math.abs(error) > RobotSettings.TURN_TOLERANCE_DEGREES) {
            long now = System.currentTimeMillis();
            if (now - started > RobotSettings.TURN_TIMEOUT_MS) {
                telemetry.addData("Turning", "gave up %.0f deg short after %.0f s", error,
                        RobotSettings.TURN_TIMEOUT_MS / 1000.0);
                telemetry.update();
                break;
            }
            double currentYaw = robot.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            error = targetHeading - currentYaw;

            double want = Math.max(RobotSettings.TURN_MIN_POWER, Math.abs(error) * 0.015 + 0.1);
            double turnPower = Math.signum(error) * Math.min(Math.abs(power), want);

            if (robot.motor0 != null) robot.motor0.setPower(-turnPower);
            if (robot.motor1 != null) robot.motor1.setPower(turnPower);

            if (now - lastPrint >= RobotSettings.TELEMETRY_INTERVAL_MS) {
                lastPrint = now;
                telemetry.addData("Turning", "Target: %.1f° | Current: %.1f°", targetHeading, currentYaw);
                telemetry.update();
            }
            sleep(20);
        }

        if (robot.motor0 != null) robot.motor0.setPower(0);
        if (robot.motor1 != null) robot.motor1.setPower(0);
        sleep(250);
    }

    private void setServos(double servo0Pos, double servo1Pos) {
        robot.setServo0(servo0Pos);
        robot.setServo1(servo1Pos);
    }
}