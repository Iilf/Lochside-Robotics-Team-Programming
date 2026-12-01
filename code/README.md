# The code

Two independent sets. Pick **one** route — do not mix them in the same project.

**Nothing in `teamcode/` is needed to drive the robot.** The seven files in `onbot-java/` are the complete,
working route; `teamcode/` is an optional diagnostic framework that needs Android Studio.

| Folder | Written by | Where it goes |
| --- | --- | --- |
| `onbot-java/` | **us, by hand**, in the Control Hub's own editor | the hub, nothing else — see [below](#onbot-java--our-own-test-scripts) |
| `teamcode/` | AI-assisted framework (compiled, never run on a hub) | `<project>/TeamCode/src/main/java/org/firstinspires/ftc/teamcode/` |

## `teamcode/` — the framework (Android Studio)

All of it is package `org.firstinspires.ftc.teamcode` and below, which is why the folder names must stay as
they are. Copy the whole set; the files import each other. See [../SETUP.md](../SETUP.md).

| Folder | File | What it does |
| --- | --- | --- |
| `config/` | `RobotConstants.java` | **the only file you normally edit**: power limits, verification limits, link port and token, plus the optional direction/trim lists |
| `config/` | `DeviceTuning.java` | direction and servo trim: which value wins, and how it is saved on the hub |
| `config/` | `ConstantsValidator.java` | checks those values at INIT; an invalid value puts the OpMode in FAULT and nothing moves |
| `hardware/` | `DetectedDevices.java` | scans the hardware map, wraps every motor / servo / CR servo, enforces the limits |
| `diagnostics/` | `DeviceVerifier.java` | the non-blocking PASS / FAIL / CHECK state machine |
| `control/` | `GamepadController.java` | deadband, sign handling, button edges |
| `opmode/` | `BaseRobotOpMode.java` | shared safety skeleton (the two OpModes below are thin layers on top) |
| `opmode/` | `DetectVerifyControlOpMode.java` | **BB 0 - Detect, Verify & Control** |
| `opmode/` | `GamepadControlOpMode.java` | **BB 1 - Gamepad Control** |
| `state/` | `RobotState.java` | the state the OpMode thread publishes |
| `util/` | `MathUtil.java` | clamp / deadband helpers |
| `util/` | `RobotTelemetry.java` | telemetry formatting |
| `link/` | `LinkServer.java` | tiny HTTP server on port 8765, `java.net` only, started by every OpMode |
| `link/` | `RemoteCommands.java` | thread-safe mailbox between the network threads and the OpMode thread |
| `link/` | `RobotSnapshotBuilder.java` | builds the JSON state a PC client reads |
| `link/` | `JsonWriter.java` | minimal JSON string builder (no libraries) |
| `link/` | `LinkLog.java` | the ring-buffer log a PC client shows |

### Why all eight packages? Can I delete the "extra" ones?

`opmode/` is the only part you ever launch, and it looks like the rest is plumbing — `hardware/`,
`diagnostics/`, `link/`. It is not optional:

```
opmode/BaseRobotOpMode      ->  hardware/DetectedDevices, diagnostics/DeviceVerifier, link/*, config/*, state/*
opmode/GamepadControlOpMode ->  hardware/
util/RobotTelemetry         ->  hardware/, diagnostics/
diagnostics/DeviceVerifier  ->  hardware/
```

Delete `hardware/` and `diagnostics/` and the project stops compiling — 100+ errors of the form
`package org.firstinspires.ftc.teamcode.hardware does not exist`. **The smallest working version of this
route is all 17 files.** The folders are not decoration: each one is a Java package, and the folder name
has to match the `package` line inside the file, or the robot cannot find the class.

Rules the code keeps, if you extend it: network threads never touch hardware (they only fill the mailbox and
read snapshots), every power command is clamped, nothing moves at INIT, and any unexpected exception stops
everything and enters FAULT.

### Direction and servo trim

The two things that differ on every robot. Three layers, highest priority first:

1. **saved on the hub** - in `BB 1`: `X` inverts the selected device, `D-pad left/right` trims a servo,
   `BACK` forgets it. Survives restarts and redeploys. No rebuild, no code.
2. **the name lists** in `RobotConstants`: `MOTOR_INVERTED`, `SERVO_INVERTED`, `CR_SERVO_INVERTED`, `SERVO_TRIM`
   (in **degrees**: `trims("claw", -13.5)`).
3. **the defaults** in `RobotConstants`: `MOTOR_INVERTED_DEFAULT`, `SERVO_INVERTED_DEFAULT`,
   `CR_SERVO_INVERTED_DEFAULT`, `SERVO_TRIM_DEFAULT`.

`DetectedDevices` applies them, and only there: everything above it - OpModes, verification, telemetry, the
client - works in **logical** values, where forward is positive and `0.0`-`1.0` is the travel of a servo.

## `onbot-java/` — our own test scripts

Seven files, package `org.firstinspires.ftc.teamcode`. Written by hand in the hub's **OnBot Java** editor,
which keeps everything in one flat folder — so there are no sub-packages here on purpose, and they need
nothing else from this repo (no Android Studio, no laptop build).

| File | OpMode name | What it does |
| --- | --- | --- |
| `RobotSettings.java` | — | **every adjustable number in the project** — directions, servo limits and trim, speeds, distances, angles, wheel size. Edit this file, not the others |
| `RevControlHubHardware.java` | — | hardware class: motors `motor0`–`motor3`, servos `servo0`/`servo1`, IMU, touch + distance sensor, battery voltage — **plus `MOTOR_x_INVERTED` / `SERVO_x_INVERTED` / `SERVO_x_TRIM_DEGREES` at the top** |
| `RevControlHubDriveTeleOp.java` | *REV Hub: Drive* | **normal mode** — arcade drive with cubic input and ramping, **X** toggles turbo, self-centring servos; two lines of telemetry |
| `RevControlHubTestTeleOp.java` | *REV Hub: Debug* | **debug mode** — identical driving, plus config, motor powers, servo positions and heading on screen |
| `RevControlHubTestAuto.java` | *REV Hub: HD Hex Autonomous Routine* | drive 24 in on encoders → move servos → turn 90° on the IMU → drive 12 in → park |
| `RevControlHubCalibrate.java` | *REV Hub: Calibrate* | **setup helper** — drives 1000 encoder counts and shows the number, so you can measure counts-per-inch once and put it in the routine |
| `PoseStorage.java` | — | carries the final heading from Auto to TeleOp |

These expect **named** devices (`motor0`, `motor1`, `servo0`, …) in the Driver Station configuration. They are a
quick hardware check, not the season code — the main `teamcode/` set needs no device names at all.
