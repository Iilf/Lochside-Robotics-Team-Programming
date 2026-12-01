package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.link.LinkLog;
import org.firstinspires.ftc.teamcode.link.RemoteCommands;
import org.firstinspires.ftc.teamcode.state.RobotState;

import java.util.ArrayList;
import java.util.List;

/**
 * BB 0 - the one OpMode that needs no setup and no device names:
 *
 * <ol>
 *   <li><b>INIT</b>: detects every motor, servo and continuous-rotation servo in the active robot
 *       configuration. Nothing moves.</li>
 *   <li><b>START</b>: (when {@code VERIFY_ON_START}) verifies each detected device one at a time with
 *       a short low-power test and reports PASS / FAIL / CHECK on the Driver Station, in the log and
 *       in the Windows app.</li>
 *   <li><b>Afterwards</b>: the Windows app can ARM and control every detected device, and can re-run
 *       the verification for one device or all of them with its Verify buttons.</li>
 * </ol>
 *
 * BENCH / PIT TESTING ONLY - not a driving mode. Safety:
 * <ul>
 *   <li>Gamepad1 <b>START</b> aborts verification, zeroes everything and disarms the PC. <b>X</b> skips the
 *       device currently being verified. <b>STOP</b> on the Driver Station always works (no blocking code).</li>
 *   <li>Verification and PC control use the low limits in {@code RobotConstants}.</li>
 *   <li>The PC must keep sending messages; after {@code LINK_COMMAND_TIMEOUT_MS} of silence it is disarmed.</li>
 * </ul>
 * FIRST competition rules restrict extra wireless communication with the robot during matches -
 * use this only away from the field.
 */
@TeleOp(name = "BB 0 - Detect, Verify & Control", group = "BIOBUZZ")
public class DetectVerifyControlOpMode extends BaseRobotOpMode {

    private boolean verifyRequestedByPc = false;
    private boolean prevX = false;

    @Override
    protected String getOpModeName() {
        return "BB 0 - Detect, Verify & Control";
    }

    @Override
    protected boolean supportsRemoteControl() {
        return true;
    }

    @Override
    protected void onRobotStart() {
        prevX = input.x;
        if (RobotConstants.VERIFY_ON_START && devices.count() > 0) {
            state = RobotState.VERIFYING;
            verifier.start(devices, null);     // PC control opens when this finishes
        }
        if (!verifier.isRunning()) {
            openForPcControl();
        }
    }

    @Override
    protected void onRobotLoop(double dtSeconds) {
        boolean xEdge = input.x && !prevX;
        prevX = input.x;

        // Gamepad START always wins: stop verification, zero everything, disarm the PC.
        if (input.startPressed) {
            if (verifier.isRunning()) {
                verifier.abort("START pressed on gamepad");
            }
            verifyRequestedByPc = false;
            RemoteCommands.disarm("START pressed on gamepad");
            devices.stopAll();
            if (!RemoteCommands.isAccepting()) {
                RemoteCommands.setAccepting(true);
            }
            state = RobotState.EMERGENCY_STOP;
            return;
        }

        if (verifier.isRunning()) {
            runVerification(dtSeconds, xEdge);
            return;
        }

        RemoteCommands.Command command = RemoteCommands.read(RobotConstants.LINK_COMMAND_TIMEOUT_MS);
        if (command.active && command.verify != null) {
            startPcVerification(command.verify);
            if (verifier.isRunning()) {
                return;
            }
        }
        if (command.active) {
            devices.apply(command, dtSeconds);
        } else {
            devices.endSession(); // acts once: zero motors, freeze servos
        }
        state = RobotState.REMOTE_CONTROL;
    }

    /** One loop of verification (started by START, or by the PC). */
    private void runVerification(double dtSeconds, boolean xEdge) {
        state = RobotState.VERIFYING;
        if (verifyRequestedByPc) {
            // The PC asked for this: if it disarms, hits E-STOP or goes silent, stop right away.
            RemoteCommands.Command command = RemoteCommands.read(RobotConstants.LINK_COMMAND_TIMEOUT_MS);
            if (!command.active) {
                verifier.abort("PC disarmed or link lost");
                verifyRequestedByPc = false;
                return;
            }
        }
        if (xEdge) {
            verifier.skipCurrent();
        }
        verifier.update(dtSeconds);
        if (!verifier.isRunning()) {
            if (verifyRequestedByPc) {
                RemoteCommands.clearValues();   // values sent during the test must not resume afterwards
            } else {
                openForPcControl();
            }
            verifyRequestedByPc = false;
            state = RobotState.REMOTE_CONTROL;
        }
    }

    private void startPcVerification(List<String> requested) {
        List<String> names = null;                     // null = every device
        if (!requested.contains("*")) {
            names = new ArrayList<>();
            for (String name : requested) {
                if (devices.find(name) != null) {
                    names.add(name);
                } else {
                    LinkLog.warn("PC asked to verify '" + name + "' but no such device was detected");
                }
            }
            if (names.isEmpty()) {
                return;
            }
        }
        devices.stopAll();                  // the verifier takes over the devices
        RemoteCommands.clearValues();       // old slider values must not resume afterwards
        verifier.start(devices, names);
        if (verifier.isRunning()) {
            verifyRequestedByPc = true;
            state = RobotState.VERIFYING;
        }
    }

    /** Detection and verification are done: the PC may now ARM. Nothing moves until it does. */
    private void openForPcControl() {
        RemoteCommands.setAccepting(true);
        state = RobotState.REMOTE_CONTROL;
    }

    @Override
    protected String getLinkStatusText() {
        if (verifier.isRunning()) {
            return "Verifying " + verifier.getCurrentName();
        }
        return RemoteCommands.isArmed() ? "PC session ARMED" : "Waiting for PC to arm";
    }

    @Override
    protected void addModeTelemetry() {
        robotTelemetry.addData("Remote", "%s", RemoteCommands.isArmed()
                ? "ARMED (age " + RemoteCommands.getAgeMs() + " ms)"
                : verifier.isRunning() ? "opens after verification" : "waiting - arm from the Windows app");
        robotTelemetry.addData("Stop", "%s", "START on gamepad1 = emergency stop | X = skip device");
    }
}
