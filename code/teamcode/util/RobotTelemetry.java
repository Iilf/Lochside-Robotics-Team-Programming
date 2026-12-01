package org.firstinspires.ftc.teamcode.util;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.config.RobotConstants;
import org.firstinspires.ftc.teamcode.control.GamepadController;
import org.firstinspires.ftc.teamcode.diagnostics.DeviceVerifier;
import org.firstinspires.ftc.teamcode.hardware.DetectedDevices;
import org.firstinspires.ftc.teamcode.state.RobotState;

import java.util.Collection;
import java.util.Locale;

/**
 * Builds the compact Driver Station telemetry layout so every OpMode shows the same,
 * readable sections. Transmission is rate-limited by the SDK to avoid flooding the display.
 */
public final class RobotTelemetry {

    private final Telemetry telemetry;

    public RobotTelemetry(Telemetry telemetry) {
        this.telemetry = telemetry;
    }

    /** One-time setup. Call from init(). */
    public void configure() {
        telemetry.setMsTransmissionInterval(RobotConstants.TELEMETRY_INTERVAL_MS);
    }

    public void addHeader(String opModeName, RobotState state) {
        telemetry.addData("OpMode", opModeName);
        telemetry.addData("State", "%s - %s", state.name(), state.getDescription());
    }

    /** Free-form line for OpMode-specific information. */
    public void addData(String caption, String format, Object... args) {
        telemetry.addData(caption, format, args);
    }

    /**
     * One line per detected device: live value plus its verification result.
     *
     * @param selectedName device to mark with an arrow (BB 1), or null
     */
    public void addDevices(DetectedDevices devices, DeviceVerifier verifier, String selectedName) {
        if (devices == null || devices.count() == 0) {
            telemetry.addData("Devices", "none detected - add motors/servos in the Driver Station configuration");
            return;
        }
        telemetry.addData("Devices", "%s", devices.describe());
        for (DetectedDevices.Entry entry : devices.all()) {
            String marker = entry.getName().equals(selectedName) ? "> " : "  ";
            DeviceVerifier.Result r = verifier == null ? null : verifier.get(entry.getKind(), entry.getName());
            String verdict = r == null ? "not verified" : r.getStatus().name();
            telemetry.addData(marker + entry.getName(), "%s | %s | %s", entry.getKind(), live(entry), verdict);
        }
    }

    private static String live(DetectedDevices.Entry entry) {
        try {
            String tuning = entry.describeTuning();
            String suffix = tuning.isEmpty() ? "" : " | " + tuning;
            if (entry instanceof DetectedDevices.MotorEntry) {
                DetectedDevices.MotorEntry m = (DetectedDevices.MotorEntry) entry;
                return String.format(Locale.US, "power %+.2f | enc %d", m.getCommandedPower(), m.readPosition()) + suffix;
            }
            if (entry instanceof DetectedDevices.ServoEntry) {
                double p = ((DetectedDevices.ServoEntry) entry).readPosition();
                return (Double.isNaN(p) ? "pos unknown" : String.format(Locale.US, "pos %.3f", p)) + suffix;
            }
            return String.format(Locale.US, "power %+.2f",
                    ((DetectedDevices.CrServoEntry) entry).getCommandedPower()) + suffix;
        } catch (RuntimeException e) {
            return "read error";
        }
    }

    /** Verification progress / summary. */
    public void addVerification(DeviceVerifier verifier) {
        if (verifier.isRunning()) {
            telemetry.addData("Verifying", "%s (%d of %d done) - X skips, START aborts",
                    verifier.getCurrentName().isEmpty() ? "..." : verifier.getCurrentName(),
                    doneCount(verifier), verifier.total());
        } else if (verifier.total() > 0) {
            telemetry.addData("Verification", verifier.summary());
        } else {
            telemetry.addData("Verification", "not run yet");
        }
        for (DeviceVerifier.Result r : verifier.getResults()) {
            if (r.getStatus() == DeviceVerifier.Status.FAIL || r.getStatus() == DeviceVerifier.Status.CHECK) {
                telemetry.addData("  " + r.getStatus().name() + " " + r.name, r.getDetail());
            }
        }
    }

    private static int doneCount(DeviceVerifier verifier) {
        int n = 0;
        for (DeviceVerifier.Result r : verifier.getResults()) {
            if (r.getStatus() != DeviceVerifier.Status.PENDING && r.getStatus() != DeviceVerifier.Status.RUNNING) {
                n++;
            }
        }
        return n;
    }

    public void addGamepad(GamepadController.State g) {
        telemetry.addData("Left stick", "X %+.2f  Y %+.2f", g.rawLeftX, g.rawLeftY);
        telemetry.addData("Right stick", "X %+.2f  Y %+.2f", g.rawRightX, g.rawRightY);
        telemetry.addData("L2 / R2", "%.2f / %.2f%s", g.leftTrigger, g.rightTrigger,
                g.triggerOverrideActive ? "  (override)" : "");
    }

    /** Shows each message on its own line, or "none" if empty. */
    public void addMessages(String caption, Collection<String> messages) {
        if (messages.isEmpty()) {
            telemetry.addData(caption, "none");
            return;
        }
        int index = 1;
        for (String message : messages) {
            telemetry.addData(caption + " " + index, message);
            index++;
        }
    }

    public void update() {
        telemetry.update();
    }
}
