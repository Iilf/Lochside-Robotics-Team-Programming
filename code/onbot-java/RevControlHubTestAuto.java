package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Autonomous(name = "REV Hub: HD Hex Autonomous Routine", group = "Autonomous")
public class RevControlHubTestAuto extends LinearOpMode {

    RevControlHubHardware robot = new RevControlHubHardware();

    // =====================================================================================
    // SETTINGS - every number you might want to change is in this block.
    // Change one, press BUILD in OnBot Java, run it again. Nothing else needs editing.
    // =====================================================================================

    /** How far to drive on the first leg, in inches. */
    private static final double DRIVE_1_INCHES = 24.0;

    /** How far to drive after the turn, in inches. */
    private static final double DRIVE_2_INCHES = 12.0;

    /** How hard to drive, 0 to 1. Lower is slower and gentler. */
    private static final double DRIVE_POWER = 0.5;

    /** Turn, in DEGREES. Negative = clockwise (to the robot's right). Flip the sign if it turns the wrong way. */
    private static final double TURN_DEGREES = -90.0;

    /** How close to the target angle counts as finished, in degrees. */
    private static final double TURN_TOLERANCE_DEGREES = 2.0;

    /** How hard to turn, 0 to 1. */
    private static final double TURN_POWER = 0.4;

    /** Where the two servos go in the middle of the routine, 0 to 1 (0.5 is centre). */
    private static final double SERVO_0_ACTIVE_POSITION = 1.0;
    private static final double SERVO_1_ACTIVE_POSITION = 0.0;

    // --- The two lines below describe your wheels. Only change them if you change wheels or gearboxes. ---
    /** Encoder counts per turn of the motor shaft: HD Hex 20:1 = 560, 40:1 = 1120. */
    private static final double COUNTS_PER_MOTOR_REV = 560.0;

    /** Wheel diameter in inches: 90 mm = 3.5433, 96 mm = 3.7795. */
    private static final double WHEEL_DIAMETER_INCHES = 3.5433;

    private static final double COUNTS_PER_INCH = COUNTS_PER_MOTOR_REV / (WHEEL_DIAMETER_INCHES * Math.PI);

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

            // Step 2: drive forward
            telemetry.addData("Auto Step", "1/5: Driving Forward %.0f in", DRIVE_1_INCHES);
            telemetry.update();
            driveDistance(DRIVE_1_INCHES, DRIVE_POWER);

            // Step 3: Actuate Servos
            telemetry.addData("Auto Step", "2/5: Actuating Servos");
            telemetry.update();
            setServos(SERVO_0_ACTIVE_POSITION, SERVO_1_ACTIVE_POSITION);
            sleep(1000);

            // Step 4: turn on the IMU
            telemetry.addData("Auto Step", "3/5: Turning %.0f deg", TURN_DEGREES);
            telemetry.update();
            turnToAngle(TURN_DEGREES, TURN_POWER);

            // Step 5: drive again
            telemetry.addData("Auto Step", "4/5: Driving Forward %.0f in", DRIVE_2_INCHES);
            telemetry.update();
            driveDistance(DRIVE_2_INCHES, DRIVE_POWER);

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