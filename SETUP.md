# Setup — from nothing to a driving robot

**You do not need Android Studio, the FTC SDK, or Gradle for this.** The Control Hub runs its own Java
editor in a browser (OnBot Java): you paste four files, press Build, and drive.

| # | Step | Time |
| --- | --- | --- |
| 1 | What you need | — |
| 2 | Connect to the hub | 5 min |
| 3 | Paste the four files | 10 min |
| 4 | Name the devices in the Driver Station config | 5 min |
| 5 | Build and run the TeleOp | 2 min |
| 6 | Fix direction and trim, if needed | 5 min |
| 7 | Try the autonomous routine | 5 min |

---

## 1. What you need

* A **REV Control Hub** with a 12 V battery (or a charged one).
* A **REV Driver Hub** or an Android phone with the FTC **Driver Station** app (v12.0).
* A gamepad plugged into the Driver Station device — **not** into the hub. Assign it with **START + A**.
* A laptop on the same Wi-Fi as the hub, for the browser editor.
* Optionally a **2-wheel chassis** with REV HD Hex motors (20:1) — that is what the drive code assumes.

Downloads: [DOWNLOADS.md](DOWNLOADS.md). The REV Hardware Client is the one to install first if the hub is
brand new — it updates the hub and installs the USB driver.

## 2. Connect to the hub

1. Power the hub from the battery. Wait for the green light.
2. On the laptop, join the hub's Wi-Fi (the network is named after the hub, e.g. `REV-XXXX-XX`).
3. Open **<http://192.168.43.1:8080>** → **OnBot Java**.

If the page does not load, the hub is not on the default address: on the Driver Station look under
**Settings → Robot Controller** (or the program-and-manage menu) for the IP it shows, and use that instead.
USB works too (`adb forward tcp:8080 tcp:8080`), but the browser over Wi-Fi is simpler.

## 3. Paste the four files

In OnBot Java, click **+** (new file) and create each of these **exactly**, pasting the matching file from
`code/onbot-java/`:

| File | What it is |
| --- | --- |
| `RevControlHubHardware.java` | hardware class: 4 motor slots, 2 servos, IMU, touch/distance sensor, battery — **and the direction/trim constants** |
| `RevControlHubTestTeleOp.java` | **REV Hub: Pro Arcade & Servo TeleOp** — the one that drives |
| `RevControlHubTestAuto.java` | **REV Hub: HD Hex Autonomous Routine** — the fixed sequence |
| `PoseStorage.java` | carries the heading from Auto to TeleOp |

Names matter: the file name must match the `public class` inside it, and OnBot Java keeps everything in a
flat folder — that is why there are no sub-folders here.

Press **Build** (the wrench icon). The log at the bottom should end with `BUILD SUCCESSFUL`. Anything red is
a paste problem — see [step 8](#8-if-it-will-not-build).

## 4. Name the devices

The scripts use **fixed names**. On the Driver Station: **Configure Robot → New → Control Hub Portal →
Control Hub**, then add and name:

| Name | Type | Needed? |
| --- | --- | --- |
| `motor0` | motor (left wheel) | **yes** |
| `motor1` | motor (right wheel) | **yes** |
| `servo0` | servo | optional |
| `servo1` | servo | optional |
| `motor2`, `motor3` | motors | optional, never driven |
| `imu` | built-in IMU | for the 90° turn |
| `touchSensor`, `distanceSensor` | digital / I2C | optional, only read by the hardware class |

Save, then **Activate** the configuration. Miss a required name and the file compiles but the OpMode throws
when it starts.

## 5. Build and run the TeleOp

1. Driver Station → **TeleOp** → **REV Hub: Pro Arcade & Servo TeleOp** → **INIT**.
2. **START**, then drive: right stick up/down = throttle, left/right = turn, **X** = turbo on/off (rumble
   confirms). Left stick sweeps `servo0` and `servo1`.
3. **STOP** on the Driver Station stops everything.

Put the robot on blocks the first time. The code ramps power (0.05 per loop) and starts in the slow 50 %
mode, but nothing else protects your fingers.

## 6. If a motor spins the wrong way, or a servo is off centre

Open `RevControlHubHardware.java` in OnBot Java. At the top:

```java
public static final boolean MOTOR_0_INVERTED = false;   // flip the left wheel
public static final boolean MOTOR_1_INVERTED = false;   // flip the right wheel
public static final boolean SERVO_0_INVERTED = false;   // mirror the servo
public static final double  SERVO_0_TRIM_DEGREES = 0.0;  // 5 = five degrees further round
```

Change the one you need, press **Build**, run again. `motor1` is already `REVERSE` underneath because the right
wheel is mounted mirrored — `MOTOR_1_INVERTED = true` undoes that if your chassis is the other way round.
Trim is in **degrees** of servo travel (the class assumes 270°, the REV Smart Robot Servo default), so 13.5
degrees = 5 % of the range. It is applied with the servo's own `scaleRange()`, which shifts the whole travel
instead of just one end; keep it inside ±60°.

## 7. The autonomous routine

**REV Hub: HD Hex Autonomous Routine**, INIT, START. It drives 24 in, moves the servos to 1.0 / 0.0, turns 90°
right on the IMU, drives 12 in, and returns the servos to centre.

Things it assumes, so you know what to change:

* **The turn is `TURN_DEGREES` at the top of the file** (-90 = 90° clockwise), with a 2° tolerance.
* **90 mm (3.543") wheels and 20:1 HD Hex motors** — `COUNTS_PER_MOTOR_REV = 560` and `WHEEL_DIAMETER_INCHES`.
  Different wheel or gearbox = wrong distances.
* **Encoders working on both motors.** Unplugged encoder cables are the usual reason it creeps.
* **The hub is mounted logo-up, USB forward.** That is what `RevHubOrientationOnRobot` is told in
  `RevControlHubHardware.init()`. Mount it differently and the 90° turn will be wrong.
* It is a **fixed sequence**: no camera, no odometry, no correction. It will do the same thing every time, and
  it will not know where it is.

## 8. If it will not build

| Symptom | Cause |
| --- | --- |
| `class X is public, should be declared in a file named X.java` | the OnBot file name does not match the class name |
| `cannot find symbol ... IMU` | the hub's Robot Controller app is older than SDK 8.0 — update it with the REV Hardware Client |
| `error: cannot find symbol: method setPosition` on a servo | a `CRServo` was configured instead of a `Servo` |
| Builds, but the OpMode crashes on INIT | a device name in [step 4](#4-name-the-devices) is missing or misspelled |
| Builds, runs, nothing moves | 12 V battery connected? Driver Station shows the battery voltage |
| Robot drives the wrong way | [step 6](#6-if-a-motor-spins-the-wrong-way-or-a-servo-is-off-centre) |

## 9. Rules and safety

* This is a development build. Nothing here is competition-ready: no field elements, no match strategy.
* Keep the robot on blocks for the first run of anything, and keep the Driver Station **STOP** within reach.
* The Driver Station app must stay the official unmodified build.

---

## Option B: the Android Studio framework

`code/teamcode/` is a separate, optional set — it needs Android Studio (Narwhal 3 Feature Drop or newer) and
the stock **FTC SDK v12.0** project, because it uses Java packages, which OnBot Java does not support.

1. Get the SDK: <https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases/tag/v12.0>.
2. Copy the eight folders from `code/teamcode/` into `<project>/TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`.
3. Open the project, let Gradle sync, pick the **TeamCode** run configuration, Run with the hub on USB-C.

It gives you **BB 0 - Detect, Verify & Control** (finds every device, tests each one PASS/FAIL/CHECK) and
**BB 1 - Gamepad Control** (drives one device at a time, and where X / D-pad / BACK set direction and trim on
the hub). It does **not** drive a drivetrain. Details: [code/README.md](code/README.md).
