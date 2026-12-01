# TODO — build and test the robot, in order

A checklist for the first build. Tick them in order: several steps only work if the one before them is done.
Each step says what you should see. If it does not say that, stop there rather than carrying on.

---

## 1. Check what is in the box — done ✅

- [x] ~~Control Hub, 12 V battery and its charger.~~
- [x] ~~Two drive motors (HD Hex) and their cables.~~
- [x] ~~Driver Hub or Android phone, and a gamepad.~~
- [x] ~~USB-C data cable.~~
- [ ] **Servos** — not opened yet, and that is fine: their brackets and horns stay off until step 4. This is the
      only thing left in this step.

## 2. Fit the motors, not the servos — done ✅

- [x] ~~Fit the six wheels and the two motors: `motor0` drives the three on the left, `motor1` the three on the
      right, through chain and sprockets. Plugged into the hub's motor ports.~~
- [x] ~~Fit the wheels.~~
- [ ] **Plug the servo cables into the hub** — still to do. Do **not** fit the arms or brackets to the servos
      yet: step 4 works out where "centre" is first.

**You should see:** a rolling chassis with two motors and six wheels, and two bare servo shafts.

> On a six-wheel skid steer, omni wheels at the **front and back** with traction or grip in the **middle** turn
> best: the omnis slide instead of dragging, the middle wheel carries the weight and does the pushing. If it is
> already built the other way round, leave it — just expect turning to scrub more and the battery to dip.

## 3. Load the software

- [ ] Put the seven files from `code/onbot-java/` onto the hub and press **Build** — that is Part A and Part B of
      [SETUP.md](SETUP.md).
- [ ] Name the parts on the Driver Station — Part C of [SETUP.md](SETUP.md).

**You should see:** `BUILD SUCCESSFUL`, and `motor0`, `motor1`, `servo0`, `servo1`, `imu` in the configuration.

## 4. Centre the servos BEFORE fitting the brackets

A servo has no idea where it is. It goes wherever the program last told it to go. If you fit the bracket with the
servo in some random position, the arm will be off-centre and the code's "middle" will be your arm's "almost at
the end". So the bracket goes on while the servo is holding its middle position.

- [ ] Check the brackets/horns are still off the servo shafts.
- [ ] Power the robot, choose **REV Hub: Drive** on the Driver Station and press **INIT** —
      **not START**.
- [ ] Wait a couple of seconds. The OnBot code drives both servos to their centre (position `0.5`) at INIT.
- [ ] With the servos still holding centre, push the bracket/horn onto the shaft with the mechanism in the middle
      of its travel, and fit the screw.
- [ ] Press **STOP**, then power the robot off and on again.

**You should see:** with the robot powered and the program at INIT, the arm sits in the middle of its movement,
not hard against one end.

> Do not turn a servo horn by hand while the robot is powered: you are fighting the motor. Power off first.
> If it ends up a few degrees off, that is what `SERVO_0_TRIM_DEGREES` in `RevControlHubHardware.java` is for —
> see Part F of [SETUP.md](SETUP.md).

## 5. Test on blocks

- [ ] Put the robot on blocks so the wheels can spin freely.
- [ ] Run **REV Hub: Drive**: INIT, then START, then move the right stick. (If something is wrong, run
      **REV Hub: Debug** instead — same driving, but the screen shows the config, motor powers and heading.)
- [ ] Check the wheels go the same way and that pushing up rolls the robot forward. If not, Part F of
      [SETUP.md](SETUP.md).
- [ ] Look at the **Config** line on the Driver Station telemetry: it shows M0, M1, S0, S1 with their invert and
      trim. If it does not match the file you edited, the Build did not take.
- [ ] Check the servos swing the right way and return to centre. If not, the invert/trim constants.
- [ ] Press STOP.

**You should see:** both wheels the same way, servos centred, nothing grinding or buzzing.

## 6. Test on the floor

- [ ] Clear three feet of floor.
- [ ] Drive forward, turn both ways, stop.
- [ ] Run **REV Hub: Calibrate** once: measure how far it drove, then set `MEASURED_COUNTS_PER_INCH` (Part E of
      [SETUP.md](SETUP.md) explains the arithmetic).
- [ ] Run **REV Hub: HD Hex Autonomous Routine** once.

**You should see:** the robot drive about two feet, turn about a quarter circle, drive about a foot, and stop.

## 7. Before you pack it away

- [ ] Battery on charge.
- [ ] The four `.java` files are saved somewhere other than the hub (this repository, or a USB stick).
- [ ] The robot configuration is **activated**, not just saved.
- [ ] Wheels and servo arms are not going to be crushed in the box.

---

## If you are only setting up a hub, not a whole robot

Steps 1, 2, 4, 5 and 6 are about hardware. To get a hub ready on its own: [SETUP.md](SETUP.md) Part A (power and
Wi-Fi), Part B (paste and Build), Part C (names).
