# Downloads

Links checked when this was written. For the main route you need **one** of these — the REV Hardware Client.

| What | Needed for | Size |
| --- | --- | --- |
| [REV Hardware Client](#1-rev-hardware-client) | hub setup, firmware, USB driver — install this first | ~1 MB + updates |
| [FTC Driver Station app](#2-ftc-driver-station-app) | the device that drives the robot | ~40 MB |
| [FTC Robot Controller app](#3-ftc-robot-controller-app-optional) | only if a phone is the robot controller | ~55 MB |
| [Android Studio](#4-android-studio-optional) | only for the optional framework in `code/teamcode/` | ~1.2 GB |
| [BiobuzzLink](#5-biobuzzlink-windows-optional) | optional debug console, needs the framework | 6.4 MB |

---

## 1. REV Hardware Client

**Download:** <https://rhc2.revrobotics.com/download/rev-hardware-client.exe>
&nbsp;·&nbsp; landing page: <https://rhc2.revrobotics.com/download/download.html>

This is the client you actually need. It will:

* update the **Robot Controller Application** and Expansion Hub firmware on the Control Hub,
* install the **REV USB driver** (the usual fix when Windows does not list the hub),
* scan and identify hubs over USB.

Run it with the hub plugged in over USB-C and the 12 V battery connected. Keep the app up to date — an old
Robot Controller app is the usual reason OnBot Java refuses to compile modern code.

The old page `https://www.revrobotics.com/rev-hardware-client/` now returns 404; use the links above.

## 2. FTC Driver Station app

**Download (APK):** <https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases/download/v12.0/FtcDriverStation-release.apk>

Runs on the REV Driver Hub or an Android phone. It pairs the gamepad, holds the robot configuration and
starts the OpModes. To install by hand, allow *"install unknown apps"* for your browser first.
**Never modify it** — the official build is required for competition.

## 3. FTC Robot Controller app (optional)

**Download (APK):** <https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases/download/v12.0/FtcRobotController-release.apk>

Only if a **phone** is the robot controller. A Control Hub gets its app from the REV Hardware Client instead.
On a hub, an APK dropped into `/sdcard/FIRST/updates/` is installed on the next boot, then deleted.

## 4. Android Studio (optional)

**Download:** <https://developer.android.com/studio> &nbsp;·&nbsp; **Narwhal 3 Feature Drop or newer** — SDK v12.0
ships with Android Gradle Plugin 8.13.2, which older versions refuse to open.

Only needed for the framework in `code/teamcode/`, which uses Java packages and therefore cannot run on the
hub's own editor. If you only want to drive the robot, skip this.

## 5. BiobuzzLink (Windows, optional)

**Download:** [BiobuzzLink.exe](client/BiobuzzLink.exe) — 6.4 MB, no installer. Windows may warn because it is
unsigned: **More info ▸ Run anyway**.

A debug console that shows every device on the hub with its PASS / FAIL / CHECK result and sliders to drive
one device at a time. **It only works together with the framework in `code/teamcode/`** (it talks to the HTTP
server on port 8765 that the BB OpModes start), so it does nothing with the OnBot Java scripts.

## 6. Documentation

| Link | What for |
| --- | --- |
| <https://ftc-docs.firstinspires.org/> | official FTC documentation |
| <https://ftc-docs.firstinspires.org/en/latest/programming_resources/shared/control_system_intro/The-FTC-Control-System.html> | how Control Hub / Driver Hub / Driver Station fit together |
| <https://docs.revrobotics.com/rev-hardware-client/> | REV Hardware Client manual |
