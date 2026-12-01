# Lochside robot code — class drop

Seven Java files for a REV Control Hub, plus an optional Android Studio project. **No Android Studio and no
SDK download are needed for the main route** — the hub has its own code editor (OnBot Java), you paste the
files in and press Build.

**[What it does](#what-it-actually-does)** &nbsp;·&nbsp; **[Build it](TODO.md)** &nbsp;·&nbsp; **[Set it up](SETUP.md)** &nbsp;·&nbsp; **[Downloads](DOWNLOADS.md)**

Never written code before? **[SETUP.md](SETUP.md)** is written for you: one action per step, a line starting
*"You should see:"* after each one, and a short glossary of the words on the way.

Building the robot as well as the code? **[TODO.md](TODO.md)** is the order to do it in — including when the
servo brackets go on, which is **after** the servos have been told to centre, not before.

---

## What it actually does

| Thing | Can it drive? | What it does |
| --- | --- | --- |
| **REV Hub: Drive** | **Yes** | arcade drive (skid steer) on the right stick, X toggles turbo (50 % / 100 %) with rumble, left stick sweeps two servos. Screen: battery and speed only |
| **REV Hub: Debug** | **Yes** | exactly the same driving, but the screen also shows the config, motor powers, servo positions and compass heading — for when something is wrong |
| **REV Hub: HD Hex Autonomous Routine** | **Yes, on encoders** | drives 24 in, moves the servos, turns 90° on the IMU, drives 12 in, parks |
| **BB 0 / BB 1** (optional, Android Studio) | **No** | a diagnostic harness: finds every device, tests it PASS/FAIL/CHECK, drives **one device at a time** |

So: the TeleOp is the thing that drives. It is a **6×6 skid steer** — six wheels, three per side, and each side driven by one motor, so it turns by dragging the wheels sideways (no mecanum, no odometry, no vision,
no field-centric control. The autonomous routine is a fixed sequence, not a real autonomous.

Both scripts need the hardware to match their names — `motor0`, `motor1`, `servo0`, `servo1` — see
[SETUP.md](SETUP.md).

## Two sets — you probably only want the first

| Set | Where | Written by | Needs |
| --- | --- | --- | --- |
| **Hub scripts** | `code/onbot-java/` | us, by hand, in the hub's editor | just the hub |
| **Framework** | `code/teamcode/` | AI-assisted in an earlier session | Android Studio + the SDK v12.0 project |

The seven scripts are one flat folder on purpose: OnBot Java has no packages, so the files live side by side.
The framework has 8 package folders and cannot be used from OnBot Java at all — it needs a real Android
Studio project, and it is **not** required for anything above.

> **Provenance, so nobody is misled:** the seven OnBot Java scripts are our own hand-written test code.
> The `code/teamcode/` framework was produced with AI assistance; it has been compiled against the SDK v12.0
> jars but never run on a real hub.

## Where the code goes

**OnBot Java (no install):**

1. Connect to the hub's Wi-Fi, open `192.168.43.1:8080` in a browser, choose **OnBot Java**.
2. Create seven files with exactly these names, and paste the contents of the seven files from
   `code/onbot-java/`:

   ```
   RobotSettings.java
   PoseStorage.java
   RevControlHubHardware.java
   RevControlHubDriveTeleOp.java
   RevControlHubTestTeleOp.java
   RevControlHubTestAuto.java
   RevControlHubCalibrate.java
   ```

3. Press **Build**. The programs then appear in the Driver Station list under *Drive*, *Debug* and *Autonomous*.

Nothing else is needed — no Gradle, no SDK. [SETUP.md](SETUP.md) walks through all of it, step by step,
including naming the parts and what to do when a wheel spins the wrong way.

## What you press

| Gamepad | TeleOp |
| --- | --- |
| Right stick up/down | throttle |
| Right stick left/right | turn |
| **X** | turbo on/off (rumble confirms; off = 50 % speed) |
| Left stick up/down | servo 0 |
| Left stick left/right | servo 1 |

## A motor spins the wrong way, or a servo is off centre

Both routes have this, as plain constants — no logic to rewrite:

| Route | Where |
| --- | --- |
| OnBot Java | top of `RevControlHubHardware.java`: `MOTOR_0_INVERTED`, `MOTOR_1_INVERTED`, `SERVO_0_INVERTED`, `SERVO_1_INVERTED`, `SERVO_0_TRIM_DEGREES`, `SERVO_1_TRIM_DEGREES` (5 = 5°) |
| Framework | in BB 1 on the gamepad: **X** inverts the selected device, **D-pad left/right** trims a servo by 2.7°, **BACK** resets — saved on the hub |

Change a constant, press **Build** again. That is the whole loop.

## Option B: the Android Studio framework

Only worth it if you already have Android Studio and the FTC SDK v12.0 project. It adds device detection,
low-power verification and a gamepad page for driving one device at a time — it does **not** replace the
TeleOp for driving a robot. See [SETUP.md](SETUP.md#option-b-the-android-studio-framework) and
[code/README.md](code/README.md).

## Licence

Same BSD-style licence as the FTC SDK it builds on — see [LICENSE](LICENSE).

---

<details>
<summary><b>Publishing this folder (team lead)</b></summary>

```bash
cd "github publish"
git init -b main
git add .
git commit -m "Lochside robot code"
git remote add origin https://github.com/<user>/<repo>.git
git push -u origin main
```

Then send classmates the link to the repo. The release `v1.4` already carries two downloads:
`Lochside-Robot-Kit.zip` (all the text, 69 KB) and `REV-Hardware-Client.zip` (the offline copy of REV's program).

</details>
