package org.firstinspires.ftc.teamcode.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Every tunable number lives in this one file. The robot detects every motor, servo and
 * continuous-rotation servo from the Driver Station robot configuration and verifies them itself,
 * so no device names are needed - and the optional direction / trim lists below can also be set
 * from the gamepad instead of here (see {@link DeviceTuning}).
 *
 * <p>Values are deliberately conservative for first power-on. Change a value here, rebuild and
 * redeploy - no other file needs to be touched. {@link ConstantsValidator} checks these values at
 * OpMode init; if anything is nonsensical the OpModes refuse to move any hardware.
 *
 * <p>Servo positions are "logical" values in the range 0.0 - 1.0 (the FTC SDK handles direction).
 */
public final class RobotConstants {

    private RobotConstants() {
        // Constants holder - never instantiated.
    }

    // ------------------------------------------------------------------------------------
    // Safety limits applied to EVERY detected device, by every OpMode and by the PC link
    // ------------------------------------------------------------------------------------
    /** Power limit for motors (full stick / "100 %" in the app = this power). */
    public static final double MOTOR_POWER_LIMIT = 0.30;

    /** Hard ceiling. MOTOR_POWER_LIMIT can never effectively exceed this, whatever you type. */
    public static final double MOTOR_POWER_ABSOLUTE_MAX = 0.50;

    /** Power limit for continuous-rotation servos. */
    public static final double CR_SERVO_POWER_LIMIT = 0.30;

    /**
     * How fast a servo may move toward a commanded position, in position units per second
     * (1.0 = full travel in one second). Only applies when the servo's current position is known;
     * the very first command to a never-moved servo jumps (an FTC servo cannot report where it is).
     */
    public static final double SERVO_SPEED_PER_SECOND = 1.0;

    /** Servo commands that differ by less than this are not re-sent. */
    public static final double SERVO_COMMAND_EPSILON = 0.0005;

    /** Servo travel in degrees (REV Smart Robot Servo default is 270). Only used to size test nudges. */
    public static final double SERVO_RANGE_DEGREES = 270.0;

    // ------------------------------------------------------------------------------------
    // Per-device direction and servo trim - resolved by DeviceTuning.java
    //
    // You do NOT have to edit these. On the Driver Station, run "BB 1 - Gamepad Control",
    // select a device and press X to invert it, or D-pad left/right to trim a servo: the hub
    // remembers it, and nothing has to be rebuilt or redeployed.
    // Edit them only when you want the values to live in the code (to ship them to the team, or
    // to make a fresh hub behave the same with no button presses).
    // ------------------------------------------------------------------------------------
    /** Direction of every motor that is not listed in {@link #MOTOR_INVERTED}. */
    public static final boolean MOTOR_INVERTED_DEFAULT = false;

    /** Direction of every continuous-rotation servo not listed in {@link #CR_SERVO_INVERTED}. */
    public static final boolean CR_SERVO_INVERTED_DEFAULT = false;

    /** Direction of every servo not listed in {@link #SERVO_INVERTED}; true = mirrored (1 - position). */
    public static final boolean SERVO_INVERTED_DEFAULT = false;

    /** Trim in DEGREES added to every servo not listed in {@link #SERVO_TRIM}. */
    public static final double SERVO_TRIM_DEFAULT = 0.0;

    /** Motor names that turn the other way, e.g. {@code inverted("leftRear", "rightFront")}. */
    public static final Map<String, Boolean> MOTOR_INVERTED = inverted();

    /** Continuous-rotation servo names that turn the other way. */
    public static final Map<String, Boolean> CR_SERVO_INVERTED = inverted();

    /** Servo names that are mirrored. */
    public static final Map<String, Boolean> SERVO_INVERTED = inverted();

    /** Servo name to trim, in DEGREES of travel: {@code trims("claw", -13.5, "wrist", 8.0)}. */
    public static final Map<String, Double> SERVO_TRIM = trims();

    /** How much one D-pad left/right press in BB 1 changes a servo trim, in degrees (2.7 = 1 % of 270). */
    public static final double SERVO_TRIM_STEP = 2.7;

    /** Largest trim allowed on a servo, in degrees (beyond this the servo runs out of range). */
    public static final double SERVO_TRIM_LIMIT = 60.0;

    // ------------------------------------------------------------------------------------
    // Automatic verification (BB 0 on START, and the "Verify" buttons in the Windows app)
    // ------------------------------------------------------------------------------------
    /** true: BB 0 verifies every detected device automatically right after START. */
    public static final boolean VERIFY_ON_START = true;

    /** Motor test power (capped by MOTOR_POWER_LIMIT). The motor runs only until it has moved a little. */
    public static final double VERIFY_MOTOR_POWER = 0.25;

    /** Encoder counts the motor must move to count as "responding". */
    public static final int VERIFY_MOTOR_MOVE_COUNTS = 30;

    /** A motor test (forward, and the return) gives up after this long. */
    public static final double VERIFY_MOTOR_TIMEOUT_SECONDS = 1.5;

    /** The motor is considered "back at the start" within this many counts. */
    public static final int VERIFY_RETURN_TOLERANCE_COUNTS = 8;

    /** Servo test nudge, in degrees (it moves this far and comes back). */
    public static final double VERIFY_SERVO_MOVE_DEGREES = 10.0;

    /** How long each servo position is held while checking. */
    public static final double VERIFY_SERVO_HOLD_SECONDS = 0.5;

    /** Continuous-rotation servo test power (capped by CR_SERVO_POWER_LIMIT) and time per direction. */
    public static final double VERIFY_CR_POWER = 0.15;
    public static final double VERIFY_CR_SECONDS = 0.5;

    /** Allowed difference between a commanded value and what the hub reports back. */
    public static final double VERIFY_READBACK_TOLERANCE = 0.02;

    // ------------------------------------------------------------------------------------
    // Gamepad (BB 1)
    // ------------------------------------------------------------------------------------
    /** Stick values smaller than this are treated as zero (stick drift). */
    public static final double JOYSTICK_DEADBAND = 0.08;

    /** L2/R2 values smaller than this are ignored. */
    public static final double TRIGGER_THRESHOLD = 0.05;

    /** How fast the left stick moves a selected servo, in position units per second at full deflection. */
    public static final double GAMEPAD_SERVO_SPEED_PER_SECOND = 0.35;

    // ------------------------------------------------------------------------------------
    // Loop / telemetry
    // ------------------------------------------------------------------------------------
    /** A single loop's delta-time is capped at this, so a hiccup cannot cause a servo jump. */
    public static final double MAX_LOOP_DT_SECONDS = 0.10;

    /** Minimum time between telemetry transmissions to the Driver Station. */
    public static final int TELEMETRY_INTERVAL_MS = 100;

    // ------------------------------------------------------------------------------------
    // PC link (Windows app <-> Control Hub). Bench/pit testing only - see BIOBUZZ_SETUP.md.
    // ------------------------------------------------------------------------------------
    /** Master switch. false = no network server is ever started. */
    public static final boolean LINK_ENABLED = true;

    /** TCP port the Control Hub listens on. The Windows app uses the same default. */
    public static final int LINK_PORT = 8765;

    /**
     * Shared secret the PC must send to issue commands (reading state needs no token).
     * CHANGE THIS for your team; it must match the token in the Windows app's settings.
     */
    public static final String LINK_ACCESS_TOKEN = "biobuzz";

    /** If no message arrives for this long the remote session DISARMS and every motor stops. */
    public static final int LINK_COMMAND_TIMEOUT_MS = 500;

    /** Minimum time between published state snapshots (10 Hz keeps hub bus traffic low). */
    public static final int LINK_SNAPSHOT_INTERVAL_MS = 100;

    /** Number of log lines the robot keeps for the Windows app's log view. */
    public static final int LINK_LOG_CAPACITY = 500;

    // ------------------------------------------------------------------------------------
    // Small builders for the direction / trim lists above, so they stay one line each.
    // ------------------------------------------------------------------------------------

    /** Builds an immutable name -> true map out of device names. */
    private static Map<String, Boolean> inverted(String... names) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        for (String name : names) {
            map.put(name, Boolean.TRUE);
        }
        return Collections.unmodifiableMap(map);
    }

    /** Builds an immutable name -> trim map out of (name, value, name, value, ...) pairs. */
    private static Map<String, Double> trims(Object... nameValuePairs) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < nameValuePairs.length; i += 2) {
            map.put(String.valueOf(nameValuePairs[i]), ((Number) nameValuePairs[i + 1]).doubleValue());
        }
        return Collections.unmodifiableMap(map);
    }
}
