# Lochside robot code

Seven Java files for a REV Control Hub. **No Android Studio, no SDK download** — the hub has its own code
editor (OnBot Java): you paste the files into a browser and press Build.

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

So: the TeleOp is the thing that drives. It is a **6×6 skid steer** — six wheels, three per side, and each side driven by one motor, so it turns by dragging the wheels sideways — no mecanum, no odometry, no vision,
no field-centric control. The autonomous routine is a fixed sequence, not a real autonomous.

Both scripts need the hardware to match their names — `motor0`, `motor1`, `servo0`, `servo1` — see
[SETUP.md](SETUP.md).

## What is in the repo

Everything is in `code/onbot-java/` — seven files in **one flat folder**, on purpose: OnBot Java has no
packages, so the files live side by side. There is no Android Studio project here and nothing to install.

> **Provenance, so nobody is misled:** the seven OnBot Java scripts are my own hand-written test code. They
> have been compiled against the SDK v12.0 classes; they have not yet been run on a real hub.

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

All of it is in **one file, `RobotSettings.java`** — no logic to rewrite:

| Setting | What it does |
| --- | --- |
| `MOTOR_0_INVERTED`, `MOTOR_1_INVERTED` | flip a side of the drive |
| `SERVO_0_INVERTED`, `SERVO_1_INVERTED` | mirror a servo |
| `SERVO_0_TRIM_DEGREES`, `SERVO_1_TRIM_DEGREES` | nudge a servo's centre, in degrees |
| `SERVO_0_MIN` / `MAX`, `SERVO_1_MIN` / `MAX` | the stops the arm is never driven past |

Change a value, press **Build** again. That is the whole loop.

## Licence

Same BSD-style licence as the FTC SDK it builds on — see [LICENSE](LICENSE).


