package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * CALIBRATION - works out how far the robot really goes per encoder count.
 *
 * <p>The autonomous routine converts encoder counts into inches using the wheel size. That is only right
 * if the motor turns the wheel one-to-one. Chain or gear reduction between the motor and the wheels breaks
 * that assumption, and every distance comes out wrong by the ratio.
 *
 * <p>So measure it instead:
 * <ol>
 *   <li>Put the robot on the floor with four feet of clear space, and mark where its front edge starts.</li>
 *   <li>Run this, press START. It drives slowly forward until the encoder has moved {@link #TARGET_COUNTS}.
 *       It stops itself.</li>
 *   <li>Measure how far the robot actually travelled, in inches.</li>
 *   <li>counts per inch = {@link #TARGET_COUNTS} divided by those inches.</li>
 *   <li>Put that number into {@code MEASURED_COUNTS_PER_INCH} at the top of RevControlHubTestAuto.java.</li>
 * </ol>
 */
@TeleOp(name = "REV Hub: Calibrate", group = "Setup")
public class RevControlHubCalibrate extends LinearOpMode {

    /** How far the encoder moves before it stops. Bigger = more accurate, but a longer walk. */
    private static final int TARGET_COUNTS = 1000;

    /** Gentle power - this is a measurement, not a race. */
    private static final double POWER = 0.35;

    /** Safety stop if a wheel is blocked or the encoder is not counting. */
    private static final long TIMEOUT_MS = 5000;

    @Override
    public void runOpMode() {
        RevControlHubHardware robot = new RevControlHubHardware();
        robot.init(hardwareMap);

        resetEncoders(robot);

        telemetry.addData("Ready", "everyone clear? Press START");
        telemetry.addData("It will", "drive forward slowly, about a foot");
        telemetry.addData("Then", "measure how far it went, in inches");
        telemetry.update();

        waitForStart();

        int startLeft = position(robot.motor0);
        int startRight = position(robot.motor1);
        int moved = 0;
        long startedAt = System.currentTimeMillis();

        if (opModeIsActive() && robot.motor0 != null) {
            robot.motor0.setPower(POWER);
            if (robot.motor1 != null) {
                robot.motor1.setPower(POWER);
            }

            while (opModeIsActive()) {
                moved = position(robot.motor0) - startLeft;
                if (moved >= TARGET_COUNTS) {
                    break;
                }
                if (System.currentTimeMillis() - startedAt > TIMEOUT_MS) {
                    break;
                }
                sleep(20);
            }

            robot.motor0.setPower(0);
            if (robot.motor1 != null) {
                robot.motor1.setPower(0);
            }
        }

        sleep(300);

        int leftCounts = position(robot.motor0) - startLeft;
        int rightCounts = position(robot.motor1) - startRight;
        int average = (int) ((Math.abs(leftCounts) + Math.abs(rightCounts)) / 2.0);

        while (opModeIsActive()) {
            telemetry.addData("Left motor counts", "%d", leftCounts);
            telemetry.addData("Right motor counts", "%d", rightCounts);
            telemetry.addData("Average", "%d", average);
            telemetry.addData("", "Now measure how far the robot went, in inches.");
            telemetry.addData("", "counts per inch = %d / inches", average);
            telemetry.addData("", "Put that in MEASURED_COUNTS_PER_INCH.");
            telemetry.update();
            sleep(100);
        }
    }

    private static void resetEncoders(RevControlHubHardware robot) {
        if (robot.motor0 != null) {
            robot.motor0.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            robot.motor0.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        if (robot.motor1 != null) {
            robot.motor1.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            robot.motor1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
    }

    private static int position(DcMotor motor) {
        return motor == null ? 0 : motor.getCurrentPosition();
    }
}