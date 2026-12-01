# Downloads

Links checked when this was written. For the main route you need **one** of these — the REV Hardware Client.

| What | Needed for | Size |
| --- | --- | --- |
| [REV Hardware Client](#1-rev-hardware-client) | hub setup, firmware, USB driver — install this first | ~1 MB + updates |
| [FTC Driver Station app](#2-ftc-driver-station-app) | the device that drives the robot | ~40 MB |
| [FTC Robot Controller app](#3-ftc-robot-controller-app-optional) | only if a phone is the robot controller | ~55 MB |
| [Android Studio](#4-android-studio-optional) | only for the optional framework in `code/teamcode/` | ~1.2 GB |
| [REV Hardware Client, offline copy](#5-rev-hardware-client-offline-copy) | the whole app in a zip, no download or install | 168 MB |
| [Everything in one zip](#7-everything-in-one-file) | code + guides, if downloads are filtered | 69 KB |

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

### On a school laptop

The 778 KB download above is a **stub, not the program**. It downloads the ~355 MB app and deploys it
(the binary contains `download_uri_to_tmp` and `do_install`). That matters, because a zip only defeats one kind
of block:

| What the school blocks | Zipping the 778 KB stub | Zipping the installed folder |
| --- | --- | --- |
| `.exe` downloads | helps | helps |
| `rhc2.revrobotics.com` or its CDN | **no** - it downloads again at install time | **yes** - nothing is downloaded |
| Running unapproved software (AppLocker) | no | no |
| No administrator rights | no - it elevates to deploy the app *and* the USB driver | partly - the app runs, the **driver** step still needs admin |

So if you need it offline, copy the **installed folder**, not the installer: `C:\Program Files\REV Hardware Client`
is self-contained and `REV Hardware Client.exe` runs from anywhere. The USB driver inside it
(`dpinst_amd64.exe`, `wdi-simple.exe`) still needs admin rights to install.

**The cheapest answer for a class:** the client is needed **once per hub**, not once per student. Update every
hub on one laptop where you have admin rights, then students need nothing but a browser for the code.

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

## 5. REV Hardware Client, offline copy

**Download:** <https://github.com/Iilf/Lochside-Robotics-Team-Programming/releases/download/rev-hardware-client/REV-Hardware-Client.zip>
— 168 MB. This is the **whole program in a folder**, not an installer: unzip it anywhere (a USB stick is fine) and
run `REV Hardware Client.exe` from inside. It is the same app the 778 KB downloader in section 1 installs,
packaged so it can be used where the downloader cannot — no admin rights to install, no internet to fetch the
355 MB payload, or a filter that blocks `.exe` downloads.

Two honest notes:

* This is **REV Robotics' software, not mine.** It is here only so a class can use it offline. The official
  download is in [section 1](#1-rev-hardware-client), and if REV publishes a newer version, that one wins.
* The **USB driver** inside it (`dpinst_amd64.exe`, `wdi-simple.exe`) still needs administrator rights to install.
  If the hub never shows up as a device, that is the step that failed.

Windows may warn that the folder came from another computer: **More info ▸ Run anyway**.

It has its own package release (`rev-hardware-client`) rather than riding along with every code release: one
168 MB download, and the code releases stay small.

## 6. Documentation

| Link | What for |
| --- | --- |
| <https://ftc-docs.firstinspires.org/> | official FTC documentation |
| <https://ftc-docs.firstinspires.org/en/latest/programming_resources/shared/control_system_intro/The-FTC-Control-System.html> | how Control Hub / Driver Hub / Driver Station fit together |
| <https://docs.revrobotics.com/rev-hardware-client/> | REV Hardware Client manual |

## 7. Everything in one file

**Download:** <https://github.com/Iilf/Lochside-Robotics-Team-Programming/releases/latest/download/Lochside-Robot-Kit.zip>
— 69 KB. The code, this guide, `SETUP.md`, `TODO.md` and the licence, in one zip. (No software: it is all text.)

You can also use GitHub's **Code ▸ Download ZIP** button on the repository page, which needs no release.

## 8. Experimental build (faster)

A **pre-release** with the five speed numbers turned up sits next to the normal one:
<https://github.com/Iilf/Lochside-Robotics-Team-Programming/releases/tag/experimental-fast>

Slower to list, harder to stop: it accelerates faster, drives harder and turns with more authority. On a 6×6
that means more current, and a battery that sags under load browns out the hub — which looks like the robot
freezing, not like a speed problem. **Blocks first, then a clear floor, and watch the battery voltage.** It is not
for competition and it is not the first thing to run on a new robot.

## If your school blocks the download

Administrators can block this at four different levels, and a zip only helps with the first one:

| What is blocked | Does a `.zip` help? |
| --- | --- |
| **The file type** - the filter refuses `.exe` downloads | **Yes, usually.** `.zip` gets through far more often. That is what the kit zip is for. |
| **The site** - `github.com`, `objects.githubusercontent.com` or `revrobotics.com` are blocked | **No.** Nothing hosted there will load, however it is packaged. |
| **Running unsigned programs** - AppLocker, SmartScreen, antivirus policy | **No.** Extracting a zip does not change what the file is, and Windows still marks it as downloaded. |
| **Installing** - no administrator rights | **No.** The REV Hardware Client installs drivers and needs elevation. |

What actually works, in order:

1. **The main route needs no installer at all.** [SETUP.md](SETUP.md) uses the hub's own browser editor: a browser,
   the hub's Wi-Fi, done. Nothing to download, nothing to run on the school laptop.
2. **The kit zip** - if only `.exe` downloads are filtered, this usually gets through. For the REV client itself,
   the offline copy in [section 5](#5-rev-hardware-client-offline-copy) is the one to hand round.
3. **The REV Hardware Client is needed once per hub**, not once per student, and it needs admin rights: run it on a
   teacher's laptop, or at home before the lesson.
4. **Ask IT to allow-list** `github.com`, `raw.githubusercontent.com` and `revrobotics.com`, mentioning that these are
   the official FIRST/REV tools. That fixes it permanently, for the whole class.

The Driver Station app is not something students install - a REV Driver Hub ships with it already.
