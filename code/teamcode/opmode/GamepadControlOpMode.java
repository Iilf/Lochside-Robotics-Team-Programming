package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.hardware.DetectedDevices;
import org.firstinspires.ftc.teamcode.link.LinkLog;
import org.firstinspires.ftc.teamcode.state.RobotState;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * BB 1 - drive any detected device with the gamepad, no names and no setup.
 *
 * <pre>
 *   D-pad up / down    select the previous / next detected device
 *   right stick Y      motor or CR servo power (forward = up);  L2 / R2 override the stick
 *   left stick Y       nudge a selected servo
 *   A                  center the selected servo
 *   B                  stop everything (servos stay where they are)
 *   X                  invert the selected device - saved on the hub
 *   D-pad left/right   trim the selected servo by SERVO_TRIM_STEP - saved on the hub
 *   BACK               forget the saved direction and trim of the selected device
 *   START              emergency stop
 * </pre>
 *
 * The direction and trim you set here are remembered by the Control Hub and apply to every OpMode,
 * so this is the place to fix "this motor turns the wrong way" or "this servo is 5 % off centre"
 * once, without editing any code. Values for a device start from {@code RobotConstants}.
 *
 * Only the selected device is ever driven; changing the selection stops everything first. Power is
 * limited by {@code MOTOR_POWER_LIMIT} / {@code CR_SERVO_POWER_LIMIT}. This is the normal-Driver-Station
 * way to check a mechanism by hand; use BB 0 to verify devices automatically.
 */
@TeleOp(name = "BB 1 - Gamepad Control", group = "BIOBUZZ")
public class GamepadControlOpMode extends BaseRobotOpMode {

    private List<DetectedDevices.Entry> list = Collections.emptyList();
    private int selected = 0;
    private boolean prevUp, prevDown, prevLeft, prevRight, prevA, prevB, prevX, prevBack;

    @Override
    protected String getOpModeName() {
        return "BB 1 - Gamepad Control";
    }

    @Override
    protected void onRobotInit() {
        list = devices.all();
    }

    @Override
    protected void onRobotStart() {
        state = RobotState.MANUAL_CONTROL;
        rememberButtons();
        if (!list.isEmpty()) {
            LinkLog.info("Gamepad control: selected '" + list.get(0).getName() + "'");
        }
    }

    @Override
    protected void onRobotLoop(double dtSeconds) {
        boolean upEdge = input.dpadUp && !prevUp;
        boolean downEdge = input.dpadDown && !prevDown;
        boolean leftEdge = input.dpadLeft && !prevLeft;
        boolean rightEdge = input.dpadRight && !prevRight;
        boolean aEdge = input.a && !prevA;
        boolean bEdge = input.b && !prevB;
        boolean xEdge = input.x && !prevX;
        boolean backEdge = input.backPressed && !prevBack;
        rememberButtons();

        if (input.startPressed) {
            devices.stopAll();
            state = RobotState.EMERGENCY_STOP;
            return;
        }
        state = RobotState.MANUAL_CONTROL;
        if (list.isEmpty()) {
            return;
        }

        if (downEdge || upEdge) {
            devices.stopAll();                        // never leave the previous device running
            selected = (selected + (downEdge ? 1 : list.size() - 1)) % list.size();
            LinkLog.info("Gamepad control: selected '" + list.get(selected).getName() + "'");
        }
        if (bEdge) {
            devices.stopAll();
        }

        DetectedDevices.Entry entry = list.get(selected);

        // X: invert the selected device. Stop first so nothing keeps running through the change.
        if (xEdge) {
            devices.stopAll();
            entry.setInverted(!entry.isInverted());
            gamepad1.rumble(180);
            LinkLog.info("'" + entry.getName() + "' inverted: " + (entry.isInverted() ? "yes" : "no")
                    + (entry.hasSavedTuning() ? " (saved on the hub)" : ""));
        }

        // BACK: forget the saved values, back to what RobotConstants says.
        if (backEdge) {
            devices.stopAll();
            entry.resetTuning();
            gamepad1.rumbleBlips(2);
            LinkLog.info("'" + entry.getName() + "' reset to the values in RobotConstants");
        }

        // D-pad left / right: trim a servo. Motors ignore it.
        if (leftEdge || rightEdge) {
            if (entry instanceof DetectedDevices.ServoEntry) {
                double step = rightEdge ? RobotConstants.SERVO_TRIM_STEP : -RobotConstants.SERVO_TRIM_STEP;
                entry.setTrimDegrees(entry.getTrimDegrees() + step);
                LinkLog.info("'" + entry.getName() + "' trim "
                        + String.format(Locale.US, "%+.1f deg", entry.getTrimDegrees())
                        + (entry.hasSavedTuning() ? " (saved on the hub)" : ""));
            } else {
                LinkLog.info("Trim only applies to servos - '" + entry.getName() + "' is a " + entry.getKind());
            }
        }

        if (entry instanceof DetectedDevices.MotorEntry) {
            ((DetectedDevices.MotorEntry) entry).drive(input.motorCommand);
        } else if (entry instanceof DetectedDevices.CrServoEntry) {
            ((DetectedDevices.CrServoEntry) entry).drive(input.motorCommand);
        } else {
            DetectedDevices.ServoEntry servo = (DetectedDevices.ServoEntry) entry;
            if (aEdge) {
                servo.setTarget(0.5);
            } else if (input.servoCommand != 0.0) {
                servo.nudge(input.servoCommand * RobotConstants.GAMEPAD_SERVO_SPEED_PER_SECOND * dtSeconds);
            }
        }
        devices.updateServos(dtSeconds);
    }

    private void rememberButtons() {
        prevUp = input.dpadUp;
        prevDown = input.dpadDown;
        prevLeft = input.dpadLeft;
        prevRight = input.dpadRight;
        prevA = input.a;
        prevB = input.b;
        prevX = input.x;
        prevBack = input.backPressed;
    }

    @Override
    protected String getSelectedDeviceName() {
        return list.isEmpty() ? null : list.get(selected).getName();
    }

    @Override
    protected String getLinkStatusText() {
        return list.isEmpty() ? "No devices" : "Gamepad control: " + list.get(selected).getName();
    }

    @Override
    protected void addModeTelemetry() {
        robotTelemetry.addData("Controls", "%s",
                "D-pad up/down select | right stick / L2 R2 drive | left stick servo | A center | B stop | START e-stop");
        robotTelemetry.addData("Tuning", "%s",
                "X invert | D-pad left/right trim (servo) | BACK reset - all saved on the hub");
        if (!list.isEmpty()) {
            DetectedDevices.Entry entry = list.get(selected);
            String tuning = entry.describeTuning();
            robotTelemetry.addData("Selected", "'%s' %s | %s%s", entry.getName(), entry.getKind(),
                    tuning.isEmpty() ? "default" : tuning,
                    entry.hasSavedTuning() ? " (saved)" : " (from constants)");
        }
    }
}