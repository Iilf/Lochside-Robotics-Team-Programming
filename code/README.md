# The code

Seven Java files, one flat folder, package `org.firstinspires.ftc.teamcode`. OnBot Java has no packages, so the
files live side by side — that is why there are no sub-folders to copy, and why the file names matter.

**Start with `RobotSettings.java`.** Every adjustable number is in it: directions, servo limits and trim, speeds,
distances, turn angle, wheel size. The other six files only read it.

| File | OpMode name | What it does |
| --- | --- | --- |
| `RobotSettings.java` | — | **every number in the project.** Edit this, not the others |
| `RevControlHubHardware.java` | — | what is plugged in: 6x6 drive, servos, IMU, sensors — and the only place that writes to hardware |
| `RevControlHubDriveTeleOp.java` | *REV Hub: Drive* | **normal mode** — arcade drive, X toggles turbo, self-centring servos; two lines of telemetry |
| `RevControlHubTestTeleOp.java` | *REV Hub: Debug* | **debug mode** — identical driving, plus config, motor powers, servo positions in degrees, heading |
| `RevControlHubTestAuto.java` | *REV Hub: HD Hex Autonomous Routine* | forward, servos, 90° on the IMU, forward again, park |
| `RevControlHubCalibrate.java` | *REV Hub: Calibrate* | measures counts-per-inch once, for the routine's distances |
| `PoseStorage.java` | — | carries the final heading from Auto to TeleOp |

## How the pieces fit

* `RobotSettings` holds the numbers; `RevControlHubHardware` reads them and is the **only** file that touches a
  motor, a servo or a sensor.
* Servo commands go through `robot.setServo0()` / `setServo1()`, which apply the trim and then clamp into
  `SERVO_x_MIN .. SERVO_x_MAX`, so the mechanical stops always win.
* Drive and Debug share the same maths — same cubic stick curve, same ramp, same deadband — so switching to Debug
  never changes how the robot behaves, only what it prints.

## Things worth knowing before you change the code

* Servo positions are **0..1 of travel**, not degrees. `RobotSettings.SERVO_RANGE_DEGREES` (270 for a REV servo) is
  only used to turn a position into the angle shown on telemetry, and to turn a trim in degrees into travel.
* The routine converts inches to encoder counts with `COUNTS_PER_INCH`. Because the motors drive through chain and
  sprockets, measure it with *REV Hub: Calibrate* and set `MEASURED_COUNTS_PER_INCH` rather than trusting the wheel
  size.
* The turn loop gives up after `TURN_TIMEOUT_MS` and every drive segment after `DRIVE_TIMEOUT_MS`, so a stalled
  robot reports instead of waiting for STOP.