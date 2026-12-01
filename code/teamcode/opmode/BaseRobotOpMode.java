package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.config.ConstantsValidator;
import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.control.GamepadController;
import org.firstinspires.ftc.teamcode.diagnostics.DeviceVerifier;
import org.firstinspires.ftc.teamcode.hardware.DetectedDevices;
import org.firstinspires.ftc.teamcode.link.LinkLog;
import org.firstinspires.ftc.teamcode.link.LinkServer;
import org.firstinspires.ftc.teamcode.link.RemoteCommands;
import org.firstinspires.ftc.teamcode.link.RobotSnapshotBuilder;
import org.firstinspires.ftc.teamcode.state.RobotState;
import org.firstinspires.ftc.teamcode.util.MathUtil;
import org.firstinspires.ftc.teamcode.util.RobotTelemetry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared skeleton for every BIOBUZZ OpMode. It does the safety-critical work once so the
 * individual OpModes stay small:
 *
 * <ul>
 *   <li>validates constants and DETECTS every motor, servo and CR servo in the robot configuration
 *       (nothing is moved at init, and no device names are hard-coded anywhere)</li>
 *   <li>reads the gamepad and computes a capped loop delta-time every loop</li>
 *   <li>catches unexpected exceptions, stops everything, and enters the FAULT state</li>
 *   <li>always stops every device (and aborts verification) in {@link #stop()}</li>
 *   <li>sends one consistent telemetry report per loop</li>
 *   <li>publishes a state snapshot for the optional Windows PC link (never affects the robot if it fails)</li>
 * </ul>
 *
 * Subclasses override the {@code onRobot...} hooks. This is the iterative {@link OpMode}
 * (init / init_loop / start / loop / stop), so there are no blocking or unbounded loops.
 */
public abstract class BaseRobotOpMode extends OpMode {

    /** Every detected device. Null only if the constants are invalid or the scan failed (FAULT). */
    protected DetectedDevices devices;
    /** Verifies the detected devices (shared by every OpMode). */
    protected final DeviceVerifier verifier = new DeviceVerifier();
    protected RobotTelemetry robotTelemetry;
    protected RobotState state = RobotState.UNINITIALIZED;
    /** Processed gamepad1 input for the current loop. */
    protected GamepadController.State input = GamepadController.State.neutral();

    private final GamepadController gamepadController = new GamepadController();
    private final ElapsedTime loopTimer = new ElapsedTime();
    private List<String> configErrors = Collections.emptyList();
    private String faultMessage = null;

    // PC link bookkeeping
    private String phase = "INIT";
    private String linkError = null;
    private long lastLinkPublishMs = 0L;

    // ------------------------------------------------------------------ hooks for subclasses

    /** Name shown on the Driver Station telemetry. */
    protected abstract String getOpModeName();

    /** Called once after devices were detected (not called in the FAULT state). */
    protected void onRobotInit() {
    }

    /** Called every init_loop (before START) while not faulted. Never move actuators here. */
    protected void onRobotInitLoop() {
    }

    /** Called once when START is pressed on the Driver Station. */
    protected void onRobotStart() {
    }

    /** Called every loop while not faulted. {@code dtSeconds} is already capped. */
    protected abstract void onRobotLoop(double dtSeconds);

    /** Called from stop() before everything is stopped. Must not throw. */
    protected void onRobotStop() {
    }

    /** True for OpModes that may be driven from the Windows app (others are view-only). */
    protected boolean supportsRemoteControl() {
        return false;
    }

    /** One-line status text sent to the PC (what the OpMode is doing right now). */
    protected String getLinkStatusText() {
        return "";
    }

    /** Name of the device the gamepad has selected (BB 1), or null. */
    protected String getSelectedDeviceName() {
        return null;
    }

    /** Extra warnings/errors a subclass wants listed on telemetry. */
    protected List<String> getModeMessages() {
        return Collections.emptyList();
    }

    /** Builds this OpMode's telemetry. Default = standard layout; override for custom layouts. */
    protected void buildTelemetry() {
        robotTelemetry.addHeader(getOpModeName(), state);
        addModeTelemetry();
        robotTelemetry.addVerification(verifier);
        robotTelemetry.addDevices(devices, verifier, getSelectedDeviceName());
        robotTelemetry.addGamepad(input);
        robotTelemetry.addData("PC link", "%s", describeLink());
        robotTelemetry.addMessages("Error", collectMessages());
    }

    /** Lines inserted between the header and the verification section. */
    protected void addModeTelemetry() {
    }

    // ------------------------------------------------------------------ OpMode lifecycle

    @Override
    public final void init() {
        robotTelemetry = new RobotTelemetry(telemetry);
        robotTelemetry.configure();
        configErrors = ConstantsValidator.validate();
        loopTimer.reset();
        phase = "INIT";
        startLink();
        LinkLog.info("OpMode '" + getOpModeName() + "' INIT");
        for (String error : configErrors) {
            LinkLog.error("Constants: " + error);
        }

        try {
            if (!configErrors.isEmpty()) {
                enterFault("Invalid constants - fix RobotConstants.java");
            } else {
                devices = DetectedDevices.scan(hardwareMap);   // finds everything, moves nothing
                state = RobotState.READY;
                onRobotInit();
            }
        } catch (RuntimeException e) {
            enterFault("Init exception: " + e);
        }
        reportTelemetry();
    }

    @Override
    public final void init_loop() {
        input = gamepadController.read(gamepad1);
        if (state != RobotState.FAULT) {
            try {
                onRobotInitLoop();
            } catch (RuntimeException e) {
                enterFault("Init-loop exception: " + e);
            }
        }
        reportTelemetry();
    }

    @Override
    public final void start() {
        phase = "RUNNING";
        LinkLog.info("OpMode '" + getOpModeName() + "' START");
        loopTimer.reset();
        if (state != RobotState.FAULT) {
            try {
                onRobotStart();
            } catch (RuntimeException e) {
                enterFault("Start exception: " + e);
            }
        }
    }

    @Override
    public final void loop() {
        double dt = MathUtil.clamp(loopTimer.seconds(), 0.0, RobotConstants.MAX_LOOP_DT_SECONDS);
        loopTimer.reset();
        input = gamepadController.read(gamepad1);

        if (state == RobotState.FAULT) {
            stopEverything("fault");
        } else {
            try {
                onRobotLoop(dt);
            } catch (RuntimeException e) {
                enterFault("Loop exception: " + e);
            }
        }
        reportTelemetry();
    }

    @Override
    public final void stop() {
        try {
            onRobotStop();
        } catch (RuntimeException ignored) {
            // Nothing may prevent the stop below.
        } finally {
            stopEverything("OpMode stopped");
            state = RobotState.STOPPED;
            phase = "STOPPED";
            LinkLog.info("OpMode '" + getOpModeName() + "' STOPPED");
            RemoteCommands.setAccepting(false); // always drop any remote session
            publishLink(true);
        }
    }

    // ------------------------------------------------------------------ internals

    /** Aborts any verification and zeroes every motor / CR servo. Never throws. */
    protected final void stopEverything(String why) {
        try {
            verifier.abort(why);
        } catch (RuntimeException ignored) {
            // keep going
        }
        if (devices != null) {
            devices.stopAll();
        }
    }

    /** Stops everything and latches the FAULT state until the OpMode is restarted. */
    protected final void enterFault(String message) {
        faultMessage = message;
        LinkLog.error("FAULT: " + message);
        state = RobotState.FAULT;
        stopEverything("fault: " + message);
    }

    /** All messages worth showing: config problems, device errors, runtime faults, warnings. */
    protected final List<String> collectMessages() {
        Set<String> messages = new LinkedHashSet<>(configErrors);
        if (faultMessage != null) {
            messages.add(faultMessage);
        }
        if (devices != null) {
            messages.addAll(devices.errors());
        }
        messages.addAll(getModeMessages());
        if (linkError != null) {
            messages.add(linkError);
        }
        return new ArrayList<>(messages);
    }

    private void reportTelemetry() {
        buildTelemetry();
        robotTelemetry.update();
        publishLink(false);
    }

    // ------------------------------------------------------------------ PC link (optional)

    /** Starts the shared link server (once per app process). Failure is reported, never fatal. */
    private void startLink() {
        linkError = null;
        RemoteCommands.setAccepting(false); // remote control is enabled only after START
        if (!RobotConstants.LINK_ENABLED) {
            return;
        }
        try {
            LinkServer server = LinkServer.ensureStarted();
            LinkLog.info("PC link listening on port " + server.getPort());
        } catch (IOException | RuntimeException e) {
            linkError = "PC link unavailable: " + e.getMessage();
            LinkLog.error(linkError);
        }
    }

    private void publishLink(boolean force) {
        LinkServer server = LinkServer.getInstanceOrNull();
        if (!RobotConstants.LINK_ENABLED || linkError != null || server == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!force && now - lastLinkPublishMs < RobotConstants.LINK_SNAPSHOT_INTERVAL_MS) {
            return;
        }
        lastLinkPublishMs = now;
        try {
            server.publish(RobotSnapshotBuilder.build(getOpModeName(), phase, state, hardwareMap,
                    devices, verifier, input, gamepad1, collectMessages(), getLinkStatusText(),
                    supportsRemoteControl()));
        } catch (RuntimeException e) {
            linkError = "PC link snapshot failed: " + e;
        }
    }

    private String describeLink() {
        if (!RobotConstants.LINK_ENABLED) {
            return "off";
        }
        if (linkError != null) {
            return "unavailable";
        }
        String text = "port " + RobotConstants.LINK_PORT;
        if (RemoteCommands.isArmed()) {
            text += " | REMOTE ARMED";
        }
        return text;
    }
}
