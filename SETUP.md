# Setting up the robot — for someone who has never written code

This takes you from a box of parts to a robot that drives. You use a web browser, a text editor that lives on
the robot itself, and an app on a handheld device. **You never install a programming program, and you never
write code — you copy and paste mine.**

## Words you will hear

* **Control Hub** — the small grey box in the robot. The robot's brain. It has its own Wi-Fi and runs off a 12 V
  battery.
* **Driver Station** — an app on a REV Driver Hub or an Android phone. You hold it like a remote control. **The
  gamepad plugs into that device, never into the robot.**
* **OnBot Java** — a code editor built into the Control Hub. You open it in an ordinary web browser on a laptop.
* **Build** — a button in OnBot Java. It turns the pasted text into a program the robot can run.
* **Program** (the manuals say *OpMode*) — one thing the robot knows how to do. Ours are **REV Hub: Drive** (you
  drive it), **REV Hub: Debug** (the same driving with every number on screen) and
  **REV Hub: HD Hex Autonomous Routine** (it drives itself).
* **Robot configuration** — a list kept in the robot of the parts plugged into it, and the names you gave them.
* **IMU** — a compass and tilt sensor built into the Control Hub. The self-driving routine uses it to turn 90°.
* **Telemetry** — the words the robot sends back to the Driver Station screen while it runs, like a dashboard.

---

> Are you building the robot too, not just the code? Do **[TODO.md](TODO.md)** first: it is the physical order,
> and it explains why the servo brackets are fitted *after* the servos have been told to centre.

## Before you start — count off four things

1. **The robot**, with a REV Control Hub and its 12 V battery.
2. **A REV Driver Hub or an Android phone** with the FTC Driver Station app on it, and a gamepad for it. If this
   is not set up yet, ask whoever looks after the school computers — the app usually cannot be installed from a
   school laptop.
3. **A laptop with a web browser.** Nothing to install. If the laptop refuses to join the robot's Wi-Fi, ask
   whoever looks after the school computers to allow it.
4. **The seven code files.** Download the kit zip
   (<https://github.com/Iilf/Lochside-Robotics-Team-Programming/releases/latest/download/Lochside-Robot-Kit.zip>),
   right-click it, choose **Extract All**, and open the folder `code\onbot-java`. The seven files are in there:
   `RevControlHubHardware.java`, `RevControlHubDriveTeleOp.java`, `RevControlHubTestTeleOp.java`,
   `RevControlHubTestAuto.java`, `RevControlHubCalibrate.java`, `PoseStorage.java`, `RobotSettings.java`.

> **You do not need Android Studio.** That is a large programming program, and it is only for a second, optional
> set of code this guide does not use.

---

## Part A — wake up the robot

1. Plug the 12 V battery into the robot and switch the robot on if it has a switch. (Where the plug goes depends
   on how the robot is built — ask your team lead if you are not sure.)

   **You should see:** a light on the Control Hub come on.

2. Wait about one minute. Do not go on before that.

   **You should see:** the light stays on. If no light comes on after a minute, the battery is flat or the plug is
   not pushed fully home.

3. On the laptop, click the Wi-Fi icon in the corner of the screen. Look for a network name like `REV-XXXX-XX` —
   that is the hub's own Wi-Fi. Click it, then Connect.

   **You should see:** the laptop say it is connected to that network. It may warn that there is no internet on
   it — that is normal and fine: you are talking straight to the robot.

   **If it asks for a password:** a Control Hub straight out of the box uses **`password`** — all lower case,
   that exact word. If that is refused, somebody has changed it: ask your team lead, who can set it back or read
   the new one from the hub's own *Manage* page. If nobody knows it, you can put the hub back to its factory
   name and password with the button on the hub — see *If nobody knows the Wi-Fi password* below.

4. Open the browser (Chrome or Edge is fine). In the address bar at the top type exactly `192.168.43.1:8080` and
   press Enter.

   **You should see:** a page with a link or button saying **OnBot Java**. If the browser says "This site can't be
   reached", wait 30 seconds and try once more — then see *If the browser page will not load* below.

5. Click **OnBot Java**.

   **You should see:** a list of files on one side, a blank editing area, and a row of small icons along the top.
   That is the editor.

---

## Part B — paste in the seven files

You do the same four actions once per file: make a new file, give it the exact name, paste in the matching text.
The names must be letter-for-letter correct, including capitals.

1. Click the **+** (new file) button in OnBot Java.

   **You should see:** a small box asking for a file name.

2. Type exactly `RevControlHubHardware.java` and accept (OK / Create).

   **You should see:** a new file with that name in the list on the left, and an empty page in the middle.

3. On the laptop, open my file `RevControlHubHardware.java` in Notepad (right-click → Open with → Notepad).
   Select all (Ctrl+A), copy (Ctrl+C), click into the empty editor page, paste (Ctrl+V).

   **You should see:** the page fill with text. Do not worry what any of it means.

4. Repeat steps 1–3 for the other six, one at a time: `RevControlHubDriveTeleOp.java`, then
   `RevControlHubTestTeleOp.java`, then `RevControlHubTestAuto.java`, then `RevControlHubCalibrate.java`, then
   `PoseStorage.java`, then `RobotSettings.java`.

   **You should see:** seven files in the list on the left, each with text in it.

5. Click **Build** once (wrench icon, top of the editor).

   **You should see:** messages scroll past in a log at the bottom, ending with `BUILD SUCCESSFUL`. If you see red
   errors instead, do not panic — it is almost always a paste that did not go in whole. See *If Build shows red
   errors* below.

> Building here does **not** test the robot. It only checks that the pasted text is complete, so it is normal —
> and expected — that the robot's parts are not named yet. The names only matter when you press **INIT** in Part D.

---

## Part C — tell the robot the names of its parts

The programs look parts up **by name**: `motor0` and `motor1` are the two wheel motors, `servo0` and `servo1`
are optional arm parts, and `imu` is the compass inside the hub. The names you set here must match exactly.

1. Pick up the Driver Hub or phone and plug the gamepad into **it** (USB cable or small wireless dongle — never
   into the robot). Switch the gamepad on.

   **You should see:** the Driver Station app on its main screen, showing the robot's Wi-Fi name and, after a few
   seconds, a battery voltage number.

2. Press **START** and **A** on the gamepad at the same time.

   **You should see:** the app show the gamepad as assigned (usually "Gamepad 1" gets a name or lights up).
   Nothing on the robot moves.

3. On the Driver Station, open the menu (three lines or three dots) and choose **Configure Robot**.

   **You should see:** a screen for the robot's configuration. The wording of the buttons varies between app
   versions — the one you want is the one that lets you start a **new** configuration.

4. Choose **New**, then **Control Hub Portal**, then **Control Hub**.

   **You should see:** empty device slots grouped by type — motors, servos, and so on.

5. Tap the slot for the socket the **left wheel's motor cable is actually plugged into**, and name it exactly
   `motor0`. Do the same for the right wheel's socket, naming it `motor1`.

   **You should see:** two slots now read `motor0` and `motor1`.

   **It is the name the program uses, not the port number.** The two motors do not have to be in ports 0 and 1 —
   pick the slot that matches the socket the cable is really in, then give that slot the right name. Naming an
   empty slot is the one way to end up with a robot that does nothing and no error to explain it.

6. If the robot has servos plugged in, name the first `servo0` and the second `servo1`. If it has none, leave
   those slots alone — they are optional.

   **You should see:** two named servo slots, or untouched slots.

7. Add the hub's **built-in IMU** from the hub's own list of parts (nothing gets plugged in — it is inside the
   hub) and name it exactly `imu`.

   **You should see:** an entry called `imu` in the list.

8. Save, then **Activate** the configuration (the app may ask to restart the robot — accept).

   **You should see:** a message that the configuration is active. The names now live inside the robot.

> **Which wheel is which?** The code calls `motor0` the left wheel and `motor1` the right wheel, but which one is
> physically left depends on how your robot is built. **Nothing breaks if you get it the wrong way round** — you
> will see it immediately in Part D, and Part F shows the one-word fix.

---

## Part D — drive it, with the wheels off the ground

There are two driving programs. **Start with Drive.**

| Program | Use it for | Screen shows |
| --- | --- | --- |
| **REV Hub: Drive** | driving | battery and speed mode, nothing else |
| **REV Hub: Debug** | working out why it is not driving properly | battery, speed, config, motor powers, servo positions, compass heading |

They drive identically — same speeds, same ramp, same direction and trim settings. Only the screen differs, so
switching to Debug does not change how the robot behaves.

1. Put the robot up on blocks so the wheels can spin without it moving.

   **You should see:** the robot sitting still with its wheels in the air.

2. On the Driver Station, open the **TeleOp** list (group *Drive*) and tap **REV Hub: Drive**.

   **You should see:** that name highlighted as the chosen program.

3. Tap **INIT**.

   **You should see:** the screen say the program is initialized. **The wheels must not move.** If they do, press
   **STOP** at once and ask for help.

4. Press **START**.

   **You should see:** words appear on the Driver Station screen — battery voltage and a compass heading. The
   wheels stay still until you move a stick.

5. Push the **right stick** gently up, then let it spring back.

   **You should see:** both wheels spin the same way, then stop when the stick centres. If one wheel spins the
   opposite way, go to **Part F**.

6. Push the right stick gently left and right.

   **You should see:** the wheels spin opposite ways — that is the robot turning on the spot.

7. Press **X** on the gamepad.

   **You should see:** the gamepad buzz. That is the speed mode toggling: off is half speed (the safe default),
   on is full speed. Press X again and it buzzes again.

8. If the robot has servos, move the **left stick** around.

   **You should see:** the servos swing and return towards the middle when you let go.

9. Press **STOP** on the Driver Station.

   **You should see:** everything stops. That STOP button is your emergency stop — keep it within reach whenever
   the robot is powered.

10. Put the robot on the floor in a clear space, press **START**, and push the right stick gently up again.

    **You should see:** the robot roll forward and stop when you centre the stick.

---

## Part E — the robot drives itself

The routine is a fixed list of moves: forward about 24 inches, move the servos, turn 90°, forward 12 inches,
park. It does not look at anything and does not correct itself — it does the same thing every time.

> **Do this first, once: `REV Hub: Calibrate`.** The routine converts wheel turns into inches, which is only
> right if the motor turns the wheel one-to-one. Yours drives the wheels through **chain and gears**, so the
> real number is different and every distance would be wrong by that ratio.
>
> Put the robot on the floor, mark where it starts, run *Calibrate*, press START. It drives slowly for 1000
> encoder counts and stops. Measure how far it went in inches, divide 1000 by that number, and put the answer in
> `MEASURED_COUNTS_PER_INCH` at the top of `RevControlHubTestAuto.java`. Build, and the distances are real.

1. Put the robot on the floor with at least three feet of clear space ahead and to its right.

2. On the Driver Station, open the **Autonomous** list and tap **REV Hub: HD Hex Autonomous Routine**.

3. Tap **INIT**, stand back, then press **START**.

   **You should see:** the robot drive forward about two feet, pause, turn about a quarter circle, drive forward
   one foot, and stop by itself.

4. Press **STOP** at any time if something looks wrong.

If it turns the wrong way, the number to change is at the top of `RevControlHubTestAuto.java`:
`TURN_DEGREES = -90.0`. OnBot Java → change it to `90.0` → **Build** → try again. If the distances are badly
wrong (it crawls, or overshoots), the usual causes are a loose motor cable or wheels that are not the size the
code assumes — show a team lead rather than guessing numbers.

---

## Part F — if one wheel spins the wrong way

1. In OnBot Java, click `RobotSettings.java` in the file list.

2. Near the top you will find `MOTOR_0_INVERTED = false` and `MOTOR_1_INVERTED = false`. Change the `false` to
   `true` for the wheel that spins the wrong way — that one word only.

   **You should see:** the line now reads `= true`.

3. Click **Build** again.

   **You should see:** `BUILD SUCCESSFUL` at the bottom.

4. Repeat Part D, steps 3–5.

   **You should see:** both wheels now spin the same way.

If **both** wheels spin the wrong way (the robot drives backwards when you push the stick up), set **both** flags
to `true`, Build, and check again. If the robot then turns the opposite way to the stick, stop guessing: the two
motor cables are most likely in each other's ports, and the fix is to swap the two names in the robot
configuration (Part C) — a two-minute job for your team lead, not a code change.

---

## Every setting, in two tables

There is no settings screen. **Every number is in one file: `RobotSettings.java`.** Change one, press **Build**,
run it again. Nothing else in the project needs editing.

| If the robot… | Change in `RobotSettings.java` |
| --- | --- |
| has a wheel spinning the wrong way | `MOTOR_0_INVERTED` or `MOTOR_1_INVERTED`: `false` → `true` |
| has a servo swinging the wrong way | `SERVO_0_INVERTED` or `SERVO_1_INVERTED`: `false` → `true` |
| has a servo sitting off-centre | `SERVO_0_TRIM_DEGREES` or `SERVO_1_TRIM_DEGREES`: `5` means five degrees |
| must not push its arm past a stop | `SERVO_0_MIN` / `SERVO_0_MAX`, `SERVO_1_MIN` / `SERVO_1_MAX` — as a fraction of travel, `0.10` to `0.90` |

| If the routine… | Change in `RobotSettings.java` |
| --- | --- |
| turns the wrong way | `TURN_DEGREES`: flip the sign, `-90` ↔ `90` |
| turns for ages, or stops short | `TURN_TOLERANCE_DEGREES` (4° is realistic with six wheels scrubbing), `TURN_POWER`, `TURN_MIN_POWER`, `TURN_TIMEOUT_MS` |
| drives the wrong distance *everywhere* | `MEASURED_COUNTS_PER_INCH` — run *REV Hub: Calibrate* and measure, rather than trusting the wheel size |
| drives too far or not far enough | `DRIVE_1_INCHES`, `DRIVE_2_INCHES` — but if it is off by the same *proportion* every time, it is the wheel size: `WHEEL_DIAMETER_INCHES` and `COUNTS_PER_MOTOR_REV` |
| is too fast or too violent | `DRIVE_POWER`, `TURN_POWER` (0 to 1) |
| feels wrong in turbo | `FAST_SPEED`, `SLOW_SPEED` |

**Servo limits** are the safety net: every servo command - from the stick, from the routine, from a stray
`setPosition` - is clamped into `MIN..MAX` before it is sent. Set them to the range the arm really moves
through, not the servo's full 270°.

**Did my change take?** Press **INIT** and read the Driver Station: there is a **Config** line showing
`M0`, `M1`, `S0`, `S1` with their invert and trim. If it does not show what you typed, the Build did not take —
press **Build** again and wait for `BUILD SUCCESSFUL`.

## If something goes wrong

**If nobody knows the Wi-Fi password.** You can put the hub back to its factory name and password **without
installing anything** — there is a button on the Control Hub:

1. Switch the robot's power off and wait 5 seconds.
2. Press and hold the button on the Control Hub.
3. Switch the power on **while still holding** the button.
4. Watch the light on the hub: it starts solid blue, then blinks purple, yellow, blue, red, about five times in
   quick succession.
5. Let go of the button once that blinking has finished, then wait about 30 seconds.

The hub now has its factory network name (starting `FTC-`) and the password `password` again. According to
FIRST's instructions, **your programs and the robot configuration are not deleted** by this — but the hub's name
changes, so the Wi-Fi network you join in Part A step 3 will have a different name. Rejoin it and carry on.

A reset does **not** change how new the hub's software is. If Build fails with `cannot find symbol: IMU`, the
hub's Robot Controller app is old; it has to be updated, and that is a file copy rather than a reset (see
*The hub's software is old* below).

**The hub's software is old** (Build fails with `cannot find symbol: IMU`). The Robot Controller app on the hub
can be updated **without installing anything on the laptop**: when a Control Hub starts up, it installs any
Android app (APK) sitting in its `FIRST/updates/` folder, then deletes the file.

1. On the laptop, download the official app:
   <https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases/download/v12.0/FtcRobotController-release.apk>
2. Connect the Control Hub to the laptop with a USB-C **data** cable. It should appear as a storage device, like
   a phone.
3. Open it, go into the `FIRST` folder, then `updates`, and copy the APK in there.
4. Unplug, switch the hub's power off and on again, and wait a couple of minutes.

You should not have to do this on a hub that is already up to date. If the hub never appears as a storage device,
that is a USB driver problem — ask whoever looks after the school computers.

**The browser page will not load** (Part A step 4). First check the laptop is still on the hub's Wi-Fi and try the
address once more after 30 seconds — that fixes it most of the time. If it still will not load, the hub may use a
different address: once you have the Driver Station running (Part C), look under its **Settings** for the Robot
Controller / IP address and type that number instead of `192.168.43.1:8080`. Until then, ask whoever looks after
the school computers — do not start changing the code.

**Build shows red errors.** Almost always a paste that did not go in whole: open each of the seven files in
Notepad again, copy everything, paste it over what is in the editor, Build. If the error mentions a file name and
a class name not matching, the file was made with a typo in its name — delete it, create it again with the exact
name, paste, Build.

**The program starts but the wheels do nothing.** Check the battery is connected and switched on (the Driver
Station shows the voltage — a healthy 12 V battery reads about 12 to 13). Check the motor cables are pushed fully
home.

**A servo sits off-centre or moves the wrong way.** Same file, same recipe: `SERVO_0_INVERTED`, `SERVO_1_INVERTED`
(change `false` to `true`), or `SERVO_0_TRIM_DEGREES`, `SERVO_1_TRIM_DEGREES` (change the number — 5 means five
degrees further round). Build, try again.

---

## Safety rules — short, but not optional

* The first run of any new program happens with the robot on blocks.
* Keep the Driver Station **STOP** button within reach whenever the robot is powered.
* Keep fingers, hair and loose clothing away from wheels and servos.
* This is practice code: six-wheel skid-steer driving, a fixed routine, no camera and no game strategy. It is not
  competition code.
* Use only the official, unmodified Driver Station app.

---

## Option B — the Android Studio project (you can ignore this)

`code/teamcode/` is a second, optional set of code: a diagnostic framework that finds every device on the robot
and tests it. It needs **Android Studio** (a big programming program) and the stock FTC SDK v12.0 project,
because it uses Java packages, which OnBot Java does not support.

1. Get the SDK: <https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases/tag/v12.0>
2. Copy the eight folders from `code/teamcode/` into
   `<project>/TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`
3. Open the project, let it sync, pick the **TeamCode** run configuration, Run with the hub on USB-C.

It gives you **BB 0 - Detect, Verify & Control** (finds every device, tests each one PASS/FAIL/CHECK) and **BB 1 -
Gamepad Control** (drives one device at a time, and where X / D-pad / BACK set direction and trim on the hub).
It does **not** drive a robot. Details: [code/README.md](code/README.md).