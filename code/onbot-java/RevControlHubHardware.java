package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

import java.util.Locale;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

public class RevControlHubHardware {

    // Motors: motor0 drives the three left wheels, motor1 the three right ones (6x6 skid steer).
    public DcMotorEx motor0 = null; // Left Motor
    public DcMotorEx motor1 = null; // Right Motor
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

    // =====================================================================================
    // DIRECTION AND TRIM - the two things that differ on every robot.
    // Change a value here, press BUILD in OnBot Java, run it again. Nothing else to edit.
    // =====================================================================================

    /** true = this motor turns the other way. */
    public static final boolean MOTOR_0_INVERTED = false;
    public static final boolean MOTOR_1_INVERTED = false;

    /** true = this servo is mirrored (its 0.0 and 1.0 swap). */
    public static final boolean SERVO_0_INVERTED = false;
    public static final boolean SERVO_1_INVERTED = false;

    /** Shifts the servo's travel, in DEGREES: 5 = five degrees further round. Keep it small. */
    public static final double SERVO_0_TRIM_DEGREES = 0.0;
    public static final double SERVO_1_TRIM_DEGREES = 0.0;

    /** Full travel of the servo, in degrees (REV Smart Robot Servo default is 270). */
    public static final double SERVO_RANGE_DEGREES = 270.0;

    /** Anything bigger than this is almost always a wiring problem, not a trim. */
    public static final double MAX_TRIM_DEGREES = 60.0;

    // ---- driving: shared by both drive programs, so they always feel the same ----

    /** Speed with turbo on (X). 0 to 1. */
    public static final double FAST_SPEED = 1.0;

    /** Speed with turbo off - the safe default. 0 to 1. */
    public static final double SLOW_SPEED = 0.5;

    /** How quickly the motors ramp up and down each loop. Smaller = gentler. */
    public static final double MAX_RAMP_RATE = 0.05;

    /** Joystick values below this are ignored (stick drift). */
    public static final double JOYSTICK_DEADBAND = 0.05;

    public void init(HardwareMap ahwMap) {
        hwMap = ahwMap;

        // --- MOTORS INITIALIZATION ---
        try {
            motor0 = hwMap.get(DcMotorEx.class, "motor0");
            motor1 = hwMap.get(DcMotorEx.class, "motor1");

            // Base wiring: in this 2-wheel chassis motor1 is mounted mirrored, so it is REVERSED.
            // MOTOR_x_INVERTED flips that choice if your robot is wired the other way round.
            motor0.setDirection(flip(DcMotor.Direction.FORWARD, MOTOR_0_INVERTED));
            motor1.setDirection(flip(DcMotor.Direction.REVERSE, MOTOR_1_INVERTED));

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
            configureServo(servo0, SERVO_0_INVERTED, SERVO_0_TRIM_DEGREES);
            configureServo(servo1, SERVO_1_INVERTED, SERVO_1_TRIM_DEGREES);
            servo0.setPosition(0.5);
            servo1.setPosition(0.5);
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

    /**
     * The settings above, on one line, so you can see on the Driver Station that your Build really
     * took them. Both programs show this.
     */
    public static String describeConfig() {
        return String.format(Locale.US, "M0 %s | M1 %s | S0 %s trim %+.0f deg | S1 %s trim %+.0f deg",
                MOTOR_0_INVERTED ? "INV" : "fwd",
                MOTOR_1_INVERTED ? "INV" : "fwd",
                SERVO_0_INVERTED ? "INV" : "fwd", SERVO_0_TRIM_DEGREES,
                SERVO_1_INVERTED ? "INV" : "fwd", SERVO_1_TRIM_DEGREES);
    }

    /** Keeps the wiring default, or flips it when the motor is inverted in the constants above. */
    private static DcMotor.Direction flip(DcMotor.Direction base, boolean invert) {
        if (!invert) {
            return base;
        }
        return base == DcMotor.Direction.FORWARD ? DcMotor.Direction.REVERSE : DcMotor.Direction.FORWARD;
    }

    /**
     * Applies the mirror and the trim to a servo. The trim is given in degrees and converted to the
     * 0..1 travel the SDK uses, then {@code scaleRange} shifts the whole range by that much - which
     * is exactly what a trim is: +13.5 degrees on a 270 degree servo = "everything 5 % further round".
     */
    private static void configureServo(Servo servo, boolean inverted, double trimDegrees) {
        if (servo == null) {
            return;
        }
        if (inverted) {
            servo.setDirection(Servo.Direction.REVERSE);
        }
        double degrees = trimDegrees;
        if (Double.isNaN(degrees) || degrees > MAX_TRIM_DEGREES) {
            degrees = MAX_TRIM_DEGREES;
        } else if (degrees < -MAX_TRIM_DEGREES) {
            degrees = -MAX_TRIM_DEGREES;
        }
        double t = degrees / SERVO_RANGE_DEGREES;
        if (t > 0.0) {
            servo.scaleRange(t, 1.0);
        } else if (t < 0.0) {
            servo.scaleRange(0.0, 1.0 + t);
        }
    }

    public double getBatteryVoltage() {
        if (batteryVoltageSensor != null) {
            return batteryVoltageSensor.getVoltage();
        }
        return 0.0;
    }
}