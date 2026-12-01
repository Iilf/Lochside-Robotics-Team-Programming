package org.firstinspires.ftc.teamcode.state;

/** High-level state of the robot, shown on telemetry and used by the OpModes. */
public enum RobotState {
    UNINITIALIZED("Not initialized"),
    READY("Devices detected, waiting for START"),
    VERIFYING("Verifying every detected device"),
    REMOTE_CONTROL("Ready for control from the PC app"),
    MANUAL_CONTROL("Gamepad control of the selected device"),
    EMERGENCY_STOP("START held - everything forced to zero"),
    FAULT("Fault - all motion disabled"),
    STOPPED("OpMode stopped");

    private final String description;

    RobotState(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
