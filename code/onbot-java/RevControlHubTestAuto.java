package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Autonomous(name = "REV Hub: HD Hex Autonomous Routine", group = "Autonomous")
public class RevControlHubTestAuto extends LinearOpMode {

    RevControlHubHardware robot = new RevControlHubHardware();

    // REV HD Hex Motor Constants (20:1 Spur Gearbox & 90mm Wheel)
    private static final double COUNTS_PER_MOTOR_REV = 560.0;
    private static final double WHEEL_DIAMETER_INCHES = 3.5433;
    private static final double COUNTS_PER_INCH = COUNTS_PER_MOTOR_REV / (WHEEL_DIAMETER_INCHES * Math.PI);

    // Turn, in degrees. Negative = clockwise (right) on the IMU. This is the one number to change.
    private static final double TURN_DEGREES = -90.0;
    private static final double TURN_TOLERANCE_DEGREES = 2.0;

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
            setServos(0.5, 0.5);
            sleep(500);

            // Step 2: Drive Forward 24 Inches
            telemetry.addData("Auto Step", "1/5: Driving Forward 24 in");
            telemetry.update();
            driveDistance(24.0, 0.5);

            // Step 3: Actuate Servos
            telemetry.addData("Auto Step", "2/5: Actuating Servos");
            telemetry.update();
            setServos(1.0, 0.0);
            sleep(1000);

            // Step 4: Turn 90 Degrees Right (IMU)
            telemetry.addData("Auto Step", "3/5: Turning 90 Deg Right");
            telemetry.update();
            turnToAngle(TURN_DEGREES, 0.4);

            // Step 5: Drive Forward 12 Inches
            telemetry.addData("Auto Step", "4/5: Driving Forward 12 in");
            telemetry.update();
            driveDistance(12.0, 0.5);

            // Step 6: Reset Servos & Store Heading
            telemetry.addData("Auto Step", "5/5: Resetting Servos");
            telemetry.update();
            setServos(0.5, 0.5);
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

        int moveTicks = (int) (inches * COUNTS_PER_INCH);
        int targetLeft = robot.motor0.getCurrentPosition() + moveTicks;
        int targetRight = robot.motor1.getCurrentPosition() + moveTicks;

        robot.motor0.setTargetPosition(targetLeft);
        robot.motor1.setTargetPosition(targetRight);

        robot.motor0.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        robot.motor1.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        robot.motor0.setPower(Math.abs(power));
        robot.motor1.setPower(Math.abs(power));

        while (opModeIsActive() && robot.motor0.isBusy() && robot.motor1.isBusy()) {
            telemetry.addData("Driving", "Target: %.1f in (%d ticks)", inches, moveTicks);
            telemetry.addData("Motor 0 Ticks", "%d / %d", robot.motor0.getCurrentPosition(), targetLeft);
            telemetry.addData("Motor 1 Ticks", "%d / %d", robot.motor1.getCurrentPosition(), targetRight);
            telemetry.update();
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
        while (opModeIsActive() && Math.abs(error) > TURN_TOLERANCE_DEGREES) {
            double currentYaw = robot.imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            error = targetHeading - currentYaw;

            double turnPower = Math.signum(error) * Math.min(Math.abs(power), Math.abs(error) * 0.015 + 0.1);

            if (robot.motor0 != null) robot.motor0.setPower(-turnPower);
            if (robot.motor1 != null) robot.motor1.setPower(turnPower);

            telemetry.addData("Turning", "Target: %.1f° | Current: %.1f°", targetHeading, currentYaw);
            telemetry.update();
        }

        if (robot.motor0 != null) robot.motor0.setPower(0);
        if (robot.motor1 != null) robot.motor1.setPower(0);
        sleep(250);
    }

    private void setServos(double servo0Pos, double servo1Pos) {
        if (robot.servo0 != null) robot.servo0.setPosition(servo0Pos);
        if (robot.servo1 != null) robot.servo1.setPosition(servo1Pos);
    }
}