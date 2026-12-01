package org.firstinspires.ftc.teamcode;

/**
 * EVERY ADJUSTABLE NUMBER IN THE PROJECT LIVES HERE.
 *
 * <p>You should not need to open any other file to set a robot up. Change a value, press BUILD in OnBot Java,
 * run it again. Every program - Drive, Debug, Calibrate and the autonomous routine - reads these values, so they
 * cannot drift apart.
 *
 * <p>Nothing in here moves the robot; it is only numbers. The file is imported by {@link RevControlHubHardware}.
 */
public final class RobotSettings {

    private RobotSettings() {
        // Settings holder - never instantiated.
    }

    // =====================================================================================
    // DIRECTION
    // =====================================================================================

    /** true = this motor runs the other way. */
    public static final boolean MOTOR_0_INVERTED = false;
    public static final boolean MOTOR_1_INVERTED = false;

    /** true = this servo is mirrored (its 0.0 and 1.0 swap). */
    public static final boolean SERVO_0_INVERTED = false;
    public static final boolean SERVO_1_INVERTED = false;

    // =====================================================================================
    // SERVOS
    // =====================================================================================

    /** Full travel of the servo, in degrees. REV Smart Robot Servo = 270. */
    public static final double SERVO_RANGE_DEGREES = 270.0;

    /** Where "centre" is, as a fraction of travel (0.5 = halfway). */
    public static final double SERVO_CENTRE = 0.5;

    /**
     * MECHANICAL LIMITS, as a fraction of travel. A command is clamped into [MIN, MAX] before it is sent, so a
     * stick, a routine or a finger cannot drive the mechanism past these and strip a gear.
     *
     * <p>Set them to the range your arm can actually move through, not the servo's whole travel: 0.10 and 0.90
     * is a good safe pair to start with.
     */
    public static final double SERVO_0_MIN = 0.10;
    public static final double SERVO_0_MAX = 0.90;
    public static final double SERVO_1_MIN = 0.10;
    public static final double SERVO_1_MAX = 0.90;

    /** Trim in DEGREES: shifts where the servo thinks its centre is. 5 = five degrees further round. */
    public static final double SERVO_0_TRIM_DEGREES = 0.0;
    public static final double SERVO_1_TRIM_DEGREES = 0.0;

    /** Anything bigger than this is almost always a wiring problem, not a trim. */
    public static final double MAX_TRIM_DEGREES = 60.0;

    // =====================================================================================
    // DRIVING (Drive and Debug modes)
    // =====================================================================================

    /** Speed with turbo on (X). 0 to 1. */
    public static final double FAST_SPEED = 1.0;

    /** Speed with turbo off - the safe default. 0 to 1. */
    public static final double SLOW_SPEED = 0.5;

    /** How quickly the motors ramp up and down each loop. Smaller = gentler. */
    public static final double MAX_RAMP_RATE = 0.05;

    /** Joystick values below this are ignored (stick drift). */
    public static final double JOYSTICK_DEADBAND = 0.05;

    /** How often the Driver Station screen is redrawn, in milliseconds. 100 = ten times a second. */
    public static final int TELEMETRY_INTERVAL_MS = 100;

    /** How often the battery voltage is actually read, in milliseconds. It does not change fast. */
    public static final int BATTERY_READ_INTERVAL_MS = 250;

    /** A motor is only re-commanded when its power changes by at least this much. */
    public static final double MOTOR_WRITE_EPSILON = 0.001;

    // =====================================================================================
    // AUTONOMOUS ROUTINE
    // =====================================================================================

    /** How far to drive on the first leg, in inches. */
    public static final double DRIVE_1_INCHES = 24.0;

    /** How far to drive after the turn, in inches. */
    public static final double DRIVE_2_INCHES = 12.0;

    /** How hard to drive, 0 to 1. */
    public static final double DRIVE_POWER = 0.5;

    /** Turn, in DEGREES. Negative = clockwise (to the robot's right). Flip the sign if it turns the wrong way. */
    public static final double TURN_DEGREES = -90.0;

    /** How close counts as finished, in degrees. 4 is realistic for six wheels scrubbing sideways. */
    public static final double TURN_TOLERANCE_DEGREES = 4.0;

    /** How hard to turn, 0 to 1. Six wheels fighting the floor need a firm push, not a gentle one. */
    public static final double TURN_POWER = 0.5;

    /** Never turn slower than this, or the robot stalls and the turn never finishes. */
    public static final double TURN_MIN_POWER = 0.25;

    /** Give up on a turn after this long and carry on, rather than spinning for ever. */
    public static final long TURN_TIMEOUT_MS = 6000;

    /** Give up on a drive segment after this long (a stalled wheel would otherwise hang here). */
    public static final long DRIVE_TIMEOUT_MS = 6000;

    /** Where the servos go in the middle of the routine, 0 to 1. Clamped to the limits above. */
    public static final double SERVO_0_ACTIVE_POSITION = 0.90;
    public static final double SERVO_1_ACTIVE_POSITION = 0.10;

    // =====================================================================================
    // WHEELS AND ENCODERS
    // =====================================================================================

    /** Encoder counts per turn of the motor shaft: HD Hex 20:1 = 560, 40:1 = 1120. */
    public static final double COUNTS_PER_MOTOR_REV = 560.0;

    /** Wheel diameter in inches: 90 mm = 3.5433, 96 mm = 3.7795. */
    public static final double WHEEL_DIAMETER_INCHES = 3.5433;

    /**
     * Measured counts per inch of travel, from "REV Hub: Calibrate". Leave at 0 to use the wheel size above.
     *
     * <p>This matters because the motors drive the wheels through chain and sprockets: the wheel-size sum is only
     * correct for a one-to-one drive, so measuring once is more accurate than any guess.
     */
    public static final double MEASURED_COUNTS_PER_INCH = 0.0;

    /** Counts the encoders must turn to move the robot one inch. Measured value wins if you set one. */
    public static final double COUNTS_PER_INCH = MEASURED_COUNTS_PER_INCH > 0.0
            ? MEASURED_COUNTS_PER_INCH
            : COUNTS_PER_MOTOR_REV / (WHEEL_DIAMETER_INCHES * Math.PI);
}