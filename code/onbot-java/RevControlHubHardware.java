package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import java.util.Locale;

/**
 * The hardware itself: what is plugged in, and the only place that writes to it.
 *
 * <p><b>Every number is in {@link RobotSettings}</b> - this file reads them, it does not define them. Open
 * RobotSettings.java to change a direction, a trim, a limit, a speed or a distance.
 *
 * <p>Servo commands should go through {@link #setServo0(double)} / {@link #setServo1(double)} rather than
 * {@code servo0.setPosition(...)}, because those two apply the mechanical limits.
 */
public class RevControlHubHardware {

    // Motors: motor0 drives the three left wheels, motor1 the three right ones (6x6 skid steer).
    public DcMotorEx motor0 = null; // Left side
    public DcMotorEx motor1 = null; // Right side
    public DcMotorEx motor2 = null;
    public DcMotorEx motor3 = null;

    // Servos (Ports 0 & 1)
    public Servo servo0 = null;
    public Servo servo1 = null;

    // Built-in Hub Sensors
    public IMU imu = null;
    public DigitalChannel touchSensor = null;
    public DistanceSensor distanceSensor = null;
    public VoltageSensor batteryVoltageSensor = null;

    private HardwareMap hwMap = null;

    public void init(HardwareMap ahwMap) {
        hwMap = ahwMap;

        // --- MOTORS INITIALIZATION ---
        // One try per motor: a missing motor0 must not stop motor1 from being set up.
        try {
            motor0 = hwMap.get(DcMotorEx.class, "motor0");
            // Base wiring: the right-hand side is mounted mirrored, so motor1 is REVERSED.
            // RobotSettings.MOTOR_x_INVERTED flips that choice if your robot is wired the other way round.
            motor0.setDirection(flip(DcMotor.Direction.FORWARD, RobotSettings.MOTOR_0_INVERTED));
        } catch (Exception ignored) {}

        try {
            motor1 = hwMap.get(DcMotorEx.class, "motor1");
            motor1.setDirection(flip(DcMotor.Direction.REVERSE, RobotSettings.MOTOR_1_INVERTED));
        } catch (Exception ignored) {}

        try {
            setMotorRunModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            setMotorRunModes(DcMotor.RunMode.RUN_USING_ENCODER);
            setMotorZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        } catch (Exception ignored) {}

        try {
            motor2 = hwMap.get(DcMotorEx.class, "motor2");
            motor3 = hwMap.get(DcMotorEx.class, "motor3");
        } catch (Exception ignored) {}

        // --- SERVOS INITIALIZATION ---
        try {
            servo0 = hwMap.get(Servo.class, "servo0");
            servo1 = hwMap.get(Servo.class, "servo1");
            configureServo(servo0, RobotSettings.SERVO_0_INVERTED, RobotSettings.SERVO_0_TRIM_DEGREES);
            configureServo(servo1, RobotSettings.SERVO_1_INVERTED, RobotSettings.SERVO_1_TRIM_DEGREES);
            setServo0(RobotSettings.SERVO_CENTRE);
            setServo1(RobotSettings.SERVO_CENTRE);
        } catch (Exception ignored) {}

        // --- IMU INITIALIZATION (SDK 8.0+) ---
        try {
            imu = hwMap.get(IMU.class, "imu");
            IMU.Parameters parameters = new IMU.Parameters(
                new RevHubOrientationOnRobot(
                    RevHubOrientationOnRobot.LogoFacingDirection.UP,
                    RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
                )
            );
            imu.initialize(parameters);
        } catch (Exception ignored) {}

        // --- SENSORS INITIALIZATION ---
        try {
            touchSensor = hwMap.get(DigitalChannel.class, "touchSensor");
            touchSensor.setMode(DigitalChannel.Mode.INPUT);
        } catch (Exception ignored) {}

        try {
            distanceSensor = hwMap.get(DistanceSensor.class, "distanceSensor");
        } catch (Exception ignored) {}

        try {
            batteryVoltageSensor = hwMap.voltageSensor.iterator().next();
        } catch (Exception ignored) {}
    }

    // ------------------------------------------------------------------ servos, with limits

    /**
     * Moves servo 0: the trim is added first, then the result is clamped into SERVO_0_MIN .. SERVO_0_MAX, so
     * the mechanical limits always win - including when a trim is set. Use this, not servo0.setPosition().
     */
    public void setServo0(double position) {
        if (servo0 != null) {
            servo0.setPosition(clamp(position + trimUnits(RobotSettings.SERVO_0_TRIM_DEGREES),
                    RobotSettings.SERVO_0_MIN, RobotSettings.SERVO_0_MAX));
        }
    }

    /** Moves servo 1: trim, then clamp into SERVO_1_MIN .. SERVO_1_MAX. Use this, not servo1.setPosition(). */
    public void setServo1(double position) {
        if (servo1 != null) {
            servo1.setPosition(clamp(position + trimUnits(RobotSettings.SERVO_1_TRIM_DEGREES),
                    RobotSettings.SERVO_1_MIN, RobotSettings.SERVO_1_MAX));
        }
    }

    /** A servo position (0..1) as an angle in degrees, for the telemetry. */
    public static double servoDegrees(double position) {
        return position * RobotSettings.SERVO_RANGE_DEGREES;
    }

    /** Keeps a position inside [min, max], and turns NaN into the middle of the range. */
    public static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return (min + max) / 2.0;
        }
        return Math.max(min, Math.min(max, value));
    }

    // ------------------------------------------------------------------ motors

    public void setMotorRunModes(DcMotor.RunMode mode) {
        if (motor0 != null) motor0.setMode(mode);
        if (motor1 != null) motor1.setMode(mode);
        if (motor2 != null) motor2.setMode(mode);
        if (motor3 != null) motor3.setMode(mode);
    }

    public void setMotorZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
        if (motor0 != null) motor0.setZeroPowerBehavior(behavior);
        if (motor1 != null) motor1.setZeroPowerBehavior(behavior);
        if (motor2 != null) motor2.setZeroPowerBehavior(behavior);
        if (motor3 != null) motor3.setZeroPowerBehavior(behavior);
    }

    /** Stops both drive motors. Call it when an OpMode ends. */
    public void stopDrive() {
        if (motor0 != null) motor0.setPower(0);
        if (motor1 != null) motor1.setPower(0);
    }

    // ------------------------------------------------------------------ settings readout

    /**
     * The settings, on one line, so you can see on the Driver Station that your Build really took them.
     * Debug mode shows this.
     */
    public static String describeConfig() {
        return String.format(Locale.US,
                "M0 %s | M1 %s | S0 %s %.2f-%.2f trim %+.0f | S1 %s %.2f-%.2f trim %+.0f",
                RobotSettings.MOTOR_0_INVERTED ? "INV" : "fwd",
                RobotSettings.MOTOR_1_INVERTED ? "INV" : "fwd",
                RobotSettings.SERVO_0_INVERTED ? "INV" : "fwd",
                RobotSettings.SERVO_0_MIN, RobotSettings.SERVO_0_MAX, RobotSettings.SERVO_0_TRIM_DEGREES,
                RobotSettings.SERVO_1_INVERTED ? "INV" : "fwd",
                RobotSettings.SERVO_1_MIN, RobotSettings.SERVO_1_MAX, RobotSettings.SERVO_1_TRIM_DEGREES);
    }

    // ------------------------------------------------------------------ internals

    /** Keeps the wiring default, or flips it when the motor is inverted in RobotSettings. */
    private static DcMotor.Direction flip(DcMotor.Direction base, boolean invert) {
        if (!invert) {
            return base;
        }
        return base == DcMotor.Direction.FORWARD ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD;
    }

    /** Applies the mirror to a servo. The trim is applied on every command instead - see setServo0/setServo1. */
    private static void configureServo(Servo servo, boolean inverted, double trimDegrees) {
        if (servo == null) {
            return;
        }
        if (inverted) {
            servo.setDirection(Servo.Direction.REVERSE);
        }
    }

    /** A trim in degrees, as a fraction of servo travel, clamped to MAX_TRIM_DEGREES. */
    private static double trimUnits(double trimDegrees) {
        double degrees = trimDegrees;
        if (Double.isNaN(degrees)) {
            return 0.0;
        }
        if (degrees > RobotSettings.MAX_TRIM_DEGREES) {
            degrees = RobotSettings.MAX_TRIM_DEGREES;
        } else if (degrees < -RobotSettings.MAX_TRIM_DEGREES) {
            degrees = -RobotSettings.MAX_TRIM_DEGREES;
        }
        return degrees / RobotSettings.SERVO_RANGE_DEGREES;
    }

    public double getBatteryVoltage() {
        if (batteryVoltageSensor != null) {
            return batteryVoltageSensor.getVoltage();
        }
        return 0.0;
    }
}