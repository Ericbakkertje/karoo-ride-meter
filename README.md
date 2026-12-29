# Ride Meter

_Formerly called Karoo Ride Meter. Since 1.5.4 the app is simply called **Ride Meter** on the Karoo._

A combined graphical data field for the Hammerhead Karoo 3 (also reported working on the Karoo 2), built on the official
[`io.hammerhead:karoo-ext`](https://github.com/hammerheadnav/karoo-ext) SDK (1.1.9):

- speed on a 270° dial face with numbers and a red pointer — or power, power 3s, heart rate or cadence: each is its
  own field (**Ride Meter Power**, **Ride Meter Power 3s**, **Ride Meter Heart Rate**, **Ride Meter Cadence**), with a
  scale that fits (power from your FTP, heart rate 60–200, cadence 0–140) and speed in the first round field,
- two spots above the dial, chosen in Settings: by default the shifting battery on the left (SRAM AXS or Campagnolo level from
  the Karoo, or Shimano Di2 % from the [Ki2](https://github.com/valterc/ki2) extension) and the gear (front / rear
  teeth, 52 / 17) on the right; or the gear number (2 - 8), distance, distance to finish, temperature, grade (on a block in its colour), heart rate,
  heart rate as % of max, power, power 3s, cadence (zone coloured), altitude, elevation gain, or nothing (for mechanical shifting; with both set to nothing the dial
  moves up); for each spot you can also pick what to show instead when a bike has no gear or shifting battery data,
  so one setup works on bikes with and without electronic shifting; big values with the label beside them, under them, or hidden,
- distance or average speed under the speed (your choice), in big numbers; distance has two decimals below 100 and one from 100 up,
- on the power and heart rate dials, the ring fills up to the needle in your zone colours (from your FTP, max heart
  rate and zones in the Karoo settings under **Training metrics**); on the speed and cadence dials it fills in red,
  so the reading stays visible in bright sunlight,
- three round fields you choose in "Ride Meter Settings" (slope, cadence, power, HR, HR % of max, gear number, …), coloured by
  your zones; shown as a number in a coloured circle or as small dials with a needle, in a row or in a triangle
  (bigger round fields, slightly smaller dial),
- colours: normal (neon), bright, classic (blue, green, yellow, orange, real red), or Karoo zones (grey, blue,
  green, yellow, orange, red),
- follows the Karoo's light or dark mode,
- follows the Karoo's units: mph, mi, ft and °F when the Karoo is set to imperial.

| Full page | Light mode | Half page |
|---|---|---|
| ![Ride Meter, full page](docs/ride_meter_cadence_hr_power3s_478x721.png) | ![Ride Meter in light mode](docs/ride_meter_light_478x721.png) | ![Ride Meter, half page](docs/ride_meter_cadence_hr_power3s_478x456.png) |

| Power | Heart rate | Imperial |
|---|---|---|
| ![Ride Meter Power](docs/ride_meter_power_478x721.png) | ![Ride Meter Heart Rate](docs/ride_meter_heart_rate_478x721.png) | ![Ride Meter in mph](docs/ride_meter_imperial_478x721.png) |

| Small dials | Classic colours | Average speed |
|---|---|---|
| ![Round fields as small dials](docs/ride_meter_mini_dials_478x721.png) | ![Ride Meter Power, classic colours](docs/ride_meter_classic_power_478x721.png) | ![Average speed under the speed](docs/ride_meter_avg_speed_478x721.png) |

| Labels beside the values | Karoo zones, heart rate | Triangle layout |
|---|---|---|
| ![Grade and HR % of max above the dial](docs/ride_meter_top_labels_478x721.png) | ![Ride Meter Heart Rate, Karoo zone colours](docs/ride_meter_karoo_heart_rate_478x721.png) | ![Round fields in a triangle](docs/ride_meter_triangle_478x721.png) |

| Red arc for bright sunlight | HR and power above the dial |
|---|---|
| ![Speed dial with a red arc up to the needle](docs/ride_meter_red_arc_478x721.png) | ![Heart rate and power above the dial](docs/ride_meter_top_hr_power_478x721.png) |

_Rendered by the app's own drawing code (versions 1.4.0 to 1.5.3) with example values. Overview: [docs/ride_meter_info_1.4.0.png](docs/ride_meter_info_1.4.0.png)._

Status: see `PROJECT_STATUS.md`. Installing and what's new: see `INSTALL.md`. Questions: see the [FAQ](FAQ.md).

## Support

Ride Meter is free and made in spare time. If you enjoy it and want to say thanks, you can buy me a coffee.
Completely optional, feedback and ideas are just as welcome!

[![Support me on Ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/karooridemeter)

## Build

Requirements: JDK 17, Android SDK (platform 34), and a GitHub token with `read:packages` in
`~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`).

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest assembleDebug
```

## Release build

Needs `keystore.properties` in the project root (git-ignored) pointing to the release key:

```properties
storeFile=/path/to/karoo-release.jks
storePassword=...
keyAlias=karoo
keyPassword=...
```

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`. Install notes: `INSTALL.md`.

## Install on the Karoo

**With your phone (Karoo 3, Hammerhead app):** open the
[latest release](https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest) on your phone, long-press the
`.apk` file and choose **Share → Hammerhead**. Keep the Karoo on, awake and on Wi-Fi.

> **Android tip:** if you get "transfer failed", Android probably shared the release page instead of the APK. Send
> yourself the direct link (for example by email):
> `https://github.com/Ericbakkertje/karoo-ride-meter/releases/latest/download/KarooRideMeter-<version>.apk`,
> then tap it there and choose **Share → Hammerhead**.

**Karoo 2 (with a computer):** installing through the Hammerhead app only works on the Karoo 3. On the Karoo 2,
turn on Developer options and USB debugging, connect it by USB, then:

```bash
adb devices
adb install -r KarooRideMeter-<version>.apk
```

and restart the Karoo. More questions: see the [FAQ](FAQ.md).

Then add the field from the page editor: **Ride Meter → Ride Meter** (or Ride Meter Power / Power 3s / Heart Rate / Cadence). For Shimano Di2 gear data, add the
Di2 in the Karoo as a sensor (Sensors → + → Extensions → Ki2).

## Settings

All settings are in a separate app on the Karoo: open **Ride Meter Settings** from the Karoo's list of apps (not in
the page editor). There you choose the speed scale, what is under the speed (distance or average speed), the two
spots above the dial (and how their labels show), the colours, and the three round fields (numbers or small dials,
in a row or a triangle).
Every choice is saved straight away; tap **Done** (or the back button) to leave. An open Ride Meter updates within a second.

## License

Copyright (C) 2026 Ericbakkertje

Ride Meter is free software: you can redistribute it and/or modify it under the terms of the
[GNU General Public License v3.0](LICENSE) as published by the Free Software Foundation. It comes with
no warranty.
