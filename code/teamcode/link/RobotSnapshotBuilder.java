package org.firstinspires.ftc.teamcode.link;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.control.GamepadController;
import org.firstinspires.ftc.teamcode.diagnostics.DeviceVerifier;
import org.firstinspires.ftc.teamcode.hardware.DetectedDevices;
import org.firstinspires.ftc.teamcode.state.RobotState;
import org.firstinspires.ftc.teamcode.util.MathUtil;

import java.util.List;
import java.util.Map;

/**
 * Builds the JSON "robot" object the Windows app displays. Must be called from the OpMode
 * thread (it reads hardware). It lists EVERY motor, servo and CR servo present in the active
 * robot configuration together with each device's verification result - no device is special.
 *
 * <p>Note: the FTC SDK only knows about devices in the active configuration. A device that is
 * physically plugged in but not configured cannot be detected.
 */
public final class RobotSnapshotBuilder {

    private RobotSnapshotBuilder() {
    }

    public static String build(String opModeName, String phase, RobotState state,
                               HardwareMap hardwareMap, DetectedDevices devices, DeviceVerifier verifier,
                               GamepadController.State input, Gamepad gamepad,
                               List<String> messages, String modeStatus, boolean remoteCapable) {
        JsonWriter w = new JsonWriter();
        w.beginObject();
        w.field("timeMs", System.currentTimeMillis());
        w.field("opMode", opModeName);
        w.field("phase", phase);
        w.field("state", state.name());
        w.field("stateDescription", state.getDescription());
        w.field("modeStatus", modeStatus == null ? "" : modeStatus);
        w.field("batteryVolts", readLowestBatteryVoltage(hardwareMap));

        w.name("config").beginObject()
                .field("motorPowerLimit", MathUtil.effectiveMotorPowerLimit())
                .field("crServoPowerLimit", MathUtil.effectiveCrServoPowerLimit())
                .field("servoSpeedPerSecond", RobotConstants.SERVO_SPEED_PER_SECOND)
                .field("servoRangeDegrees", RobotConstants.SERVO_RANGE_DEGREES)
                .field("commandTimeoutMs", (long) RobotConstants.LINK_COMMAND_TIMEOUT_MS)
                .endObject();

        w.name("remote").beginObject()
                .field("capable", remoteCapable)
                .field("accepting", RemoteCommands.isAccepting())
                .field("armed", RemoteCommands.isArmed())
                .field("commandAgeMs", RemoteCommands.getAgeMs())
                .field("lastDisarmReason", RemoteCommands.getLastDisarmReason())
                .endObject();

        w.name("verify").beginObject()
                .field("running", verifier.isRunning())
                .field("current", verifier.getCurrentName())
                .field("pass", (long) verifier.count(DeviceVerifier.Status.PASS))
                .field("fail", (long) verifier.count(DeviceVerifier.Status.FAIL))
                .field("check", (long) verifier.count(DeviceVerifier.Status.CHECK))
                .field("skipped", (long) verifier.count(DeviceVerifier.Status.SKIPPED))
                .field("total", (long) verifier.total())
                .field("summary", verifier.total() == 0 ? "not verified yet" : verifier.summary())
                .endObject();

        writeMotors(w, hardwareMap, devices, verifier, remoteCapable);
        writeServos(w, hardwareMap, devices, verifier, remoteCapable);
        writeCrServos(w, hardwareMap, devices, verifier, remoteCapable);
        writeGamepad(w, input, gamepad);

        w.name("messages").beginArray();
        for (String message : messages) {
            w.value(message);
        }
        w.endArray();

        w.endObject();
        return w.toString();
    }

    // ------------------------------------------------------------------ devices

    private static void writeVerify(JsonWriter w, DeviceVerifier verifier, String kind, String name) {
        DeviceVerifier.Result r = verifier.get(kind, name);
        w.name("verify");
        if (r == null) {
            w.nullValue();
        } else {
            w.beginObject().field("status", r.getStatus().name()).field("detail", r.getDetail()).endObject();
        }
    }

    private static void writeMotors(JsonWriter w, HardwareMap hardwareMap, DetectedDevices devices,
                                    DeviceVerifier verifier, boolean remoteCapable) {
        w.name("motors").beginArray();
        for (Map.Entry<String, DcMotor> entry : hardwareMap.dcMotor.entrySet()) {
            String name = entry.getKey();
            DcMotor motor = entry.getValue();
            DetectedDevices.MotorEntry item = devices == null ? null : devices.motor(name);

            String error = null;
            String type = "", connection = "", mode = "", direction = "", zeroPower = "";
            int port = -1, position = 0;
            double power = Double.NaN;
            Integer target = null;
            try {
                type = motor.getDeviceName();
                connection = motor.getConnectionInfo();
                port = motor.getPortNumber();
                power = motor.getPower();
                if (item != null) {
                    power = item.readPower();   // logical: positive is forward, whatever the inversion
                }
                DcMotor.RunMode runMode = motor.getMode();
                mode = runMode.name();
                direction = motor.getDirection().name();
                zeroPower = motor.getZeroPowerBehavior().name();
                position = motor.getCurrentPosition();
                if (runMode == DcMotor.RunMode.RUN_TO_POSITION) {
                    target = motor.getTargetPosition();
                }
            } catch (RuntimeException e) {
                error = String.valueOf(e.getMessage());
            }

            w.beginObject();
            w.field("name", name);
            w.field("controllable", remoteCapable && item != null);
            w.field("controlled", item != null && item.isControlled());
            if (item != null) {
                w.field("commanded", item.getCommandedPower());
                w.field("limit", MathUtil.effectiveMotorPowerLimit());
                w.field("inverted", item.isInverted());
            }
            w.field("type", type);
            w.field("connection", connection);
            w.field("port", (long) port);
            w.field("power", power);
            w.field("mode", mode);
            w.field("direction", direction);
            w.field("zeroPowerBehavior", zeroPower);
            w.field("position", (long) position);
            w.name("target");
            if (target == null) {
                w.nullValue();
            } else {
                w.value((long) target);
            }
            writeVerify(w, verifier, DetectedDevices.KIND_MOTOR, name);
            w.name("error").value(error != null ? error : item == null ? null : item.getError());
            w.endObject();
        }
        w.endArray();
    }

    private static void writeServos(JsonWriter w, HardwareMap hardwareMap, DetectedDevices devices,
                                    DeviceVerifier verifier, boolean remoteCapable) {
        w.name("servos").beginArray();
        for (Map.Entry<String, Servo> entry : hardwareMap.servo.entrySet()) {
            String name = entry.getKey();
            Servo servo = entry.getValue();
            DetectedDevices.ServoEntry item = devices == null ? null : devices.servo(name);

            String error = null;
            String type = "", connection = "", direction = "";
            int port = -1;
            double position = Double.NaN;
            try {
                type = servo.getDeviceName();
                connection = servo.getConnectionInfo();
                port = servo.getPortNumber();
                direction = servo.getDirection().name();
                position = servo.getPosition();
                if (item != null) {
                    double logical = item.readPosition();   // trim and inversion removed
                    if (!Double.isNaN(logical)) {
                        position = logical;
                    }
                    if (!Double.isNaN(item.getCommanded())) {
                        position = item.getCommanded();
                    }
                }
            } catch (RuntimeException e) {
                error = String.valueOf(e.getMessage());
            }

            w.beginObject();
            w.field("name", name);
            w.field("controllable", remoteCapable && item != null);
            w.field("controlled", item != null && item.isControlled());
            if (item != null) {
                w.field("remoteTarget", item.getTarget());
                w.field("inverted", item.isInverted());
                w.field("trim", item.getTrimDegrees());
            }
            w.field("type", type);
            w.field("connection", connection);
            w.field("port", (long) port);
            w.field("direction", direction);
            w.field("position", position);
            writeVerify(w, verifier, DetectedDevices.KIND_SERVO, name);
            w.name("error").value(error != null ? error : item == null ? null : item.getError());
            w.endObject();
        }
        w.endArray();
    }

    private static void writeCrServos(JsonWriter w, HardwareMap hardwareMap, DetectedDevices devices,
                                      DeviceVerifier verifier, boolean remoteCapable) {
        w.name("crServos").beginArray();
        for (Map.Entry<String, CRServo> entry : hardwareMap.crservo.entrySet()) {
            String name = entry.getKey();
            CRServo servo = entry.getValue();
            DetectedDevices.CrServoEntry item = devices == null ? null : devices.crServo(name);
            String error = null;
            String type = "", connection = "", direction = "";
            int port = -1;
            double power = Double.NaN;
            try {
                type = servo.getDeviceName();
                connection = servo.getConnectionInfo();
                port = servo.getPortNumber();
                direction = servo.getDirection().name();
                power = servo.getPower();
                if (item != null) {
                    power = item.readPower();   // logical: positive is forward
                }
            } catch (RuntimeException e) {
                error = String.valueOf(e.getMessage());
            }
            w.beginObject()
                    .field("name", name)
                    .field("type", type)
                    .field("connection", connection)
                    .field("port", (long) port)
                    .field("direction", direction)
                    .field("power", power)
                    .field("controllable", remoteCapable && item != null)
                    .field("controlled", item != null && item.isControlled());
            if (item != null) {
                w.field("commanded", item.getCommandedPower());
                w.field("limit", MathUtil.effectiveCrServoPowerLimit());
                w.field("inverted", item.isInverted());
            }
            writeVerify(w, verifier, DetectedDevices.KIND_CR_SERVO, name);
            w.name("error").value(error != null ? error : item == null ? null : item.getError());
            w.endObject();
        }
        w.endArray();
    }

    private static void writeGamepad(JsonWriter w, GamepadController.State input, Gamepad gamepad) {
        boolean assigned = false;
        String type = "";
        try {
            assigned = gamepad.getGamepadId() != Gamepad.ID_UNASSOCIATED;
            type = String.valueOf(gamepad.type());
        } catch (RuntimeException ignored) {
            // leave defaults
        }
        w.name("gamepad").beginObject()
                .field("assigned", assigned)
                .field("type", type)
                .field("leftX", input.rawLeftX)
                .field("leftY", input.rawLeftY)
                .field("rightX", input.rawRightX)
                .field("rightY", input.rawRightY)
                .field("l2", input.leftTrigger)
                .field("r2", input.rightTrigger)
                .field("start", input.startPressed)
                .endObject();
    }

    private static double readLowestBatteryVoltage(HardwareMap hardwareMap) {
        double lowest = Double.POSITIVE_INFINITY;
        try {
            for (VoltageSensor sensor : hardwareMap.voltageSensor) {
                double volts = sensor.getVoltage();
                if (volts > 0.0 && volts < lowest) {
                    lowest = volts;
                }
            }
        } catch (RuntimeException e) {
            return Double.NaN;
        }
        return Double.isInfinite(lowest) ? Double.NaN : lowest;
    }
}
