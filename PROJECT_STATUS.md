# Ride Meter — Project Status

_Last updated: 2026-12-29 — 1.5.5 built and committed (gear number); not yet released on GitHub. Waiting for Hammerhead's Extension Library approval._

## Version

| | |
|---|---|
| App version | **1.5.5** (`versionCode 15`) |
| Application ID | `com.karooridemeter` |
| Extension ID | `karoo-ride-meter` (field typeIds `ride-meter`, `ride-meter-power`, `ride-meter-power-3s`, `ride-meter-heart-rate`, `ride-meter-cadence`) |
| Hammerhead SDK | `io.hammerhead:karoo-ext:1.1.9` |
| Toolchain | Kotlin 2.0.0, Android Gradle Plugin 8.5.2, Gradle 8.8 (wrapper), JDK 17 |
| Android | compileSdk/targetSdk 34, minSdk 23. Karoo 3 (Android 12) tested by the developer; Karoo 2 works (testers); Karoo 1 cannot run extensions |
| Tests | 54 committed (`RideMeterTest` 43, `SettingsActivityTest` 9, `ZonesTest` 2) plus the local `writesManualImages`; all passing |
| License | GPL-3.0 (`LICENSE`) |

## Where things are

| What | Where |
|---|---|
| Project | `~/Developer/karoo-ride-meter` (GitHub `Ericbakkertje/karoo-ride-meter`, branch `main`) |
| Release key | `~/Developer/karoo-signing/karoo-release.jks` (alias `karoo`, certificate SHA-256 `5a8c8cbe…415ae4`); passwords in `keystore.properties` (project root, git-ignored) with a backup in the same signing folder. **Every release must be signed with this key**, or users cannot update over their installed version. Keep a backup of that folder. |
| Release files | `dist/` (git-ignored): APK, `manifest.json`, `icon.png`, `release-notes-<version>.md` |
| Previews | `app/build/gauge-previews/` (written by the `writesPreviews…` tests) |
| Download counts | `python3 -I tools/downloads.py` |

The test `writesManualImages` (manual pictures in `dist/manual`) stays in the working copy only; it is never committed.

## Build, test, install

```bash
cd ~/Developer/karoo-ride-meter
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home ./gradlew -q testDebugUnitTest assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Requires a GitHub token with `read:packages` in `~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`).
Install release builds only (a debug build does not install over a release build). Check that adb sees the Karoo
(model `Karoo`) and not another Android device, and do not install while a ride is open.

## Releasing

1. Bump `versionCode` / `versionName` in `app/build.gradle.kts`; update `INSTALL.md` (version, file name, SHA-256,
   "Nieuw in"), `FAQ.md` (APK name), `README.md` where needed, and this file.
2. Build and test; copy the APK to `dist/KarooRideMeter-<version>.apk`; update `dist/manifest.json`
   (`latestVersion`, `latestVersionCode`, the APK name in `latestApkUrl`, `releaseNotes`); write `dist/release-notes-<version>.md`.
3. Commit (without `writesManualImages`), the user pushes with GitHub Desktop.
4. GitHub release `v<version>` on `main` with three assets: the APK, `manifest.json` and `icon.png`.
5. Check online: `releases/latest` points to the new tag, the manifest shows the new version, the APK checksum matches.

Since 1.4.0 the app has `io.hammerhead.karooext.MANIFEST_URL` meta-data pointing to
`releases/latest/download/manifest.json`; that lets the Karoo offer updates under Extensions. `developer` in the
manifest is "Eric Bakker". So far the update only showed up on the developer's own Karoo; riders reported they had
to install manually (Steven, Brian, December 2026). Probably needs the Extension Library approval.

## Extension Library (Hammerhead)

Manifest URL added in the Hammerhead developer dashboard on 2026-11-21 (status Pending). Approval by SRAM via
hammerhead.integrations@sram.com, plus the SDK licence agreement. On 2026-12-01 they asked for a postal address for
the developer licence agreement; reply and agreement are with the user.

## Open items

4. Larger, non-bold small text (user request, "old eyes"): previews first, maybe as a Settings option.
10. Leave room for a radar sidebar (user Michael Andrews, Facebook 2026-11-26: the Karoo's radar bar from a Magene
    radar, set on the right side, covers the top-right spot). Idea: Settings option "Leave room for radar: none / left /
    right". Workaround: set that top spot to Nothing. Check how wide the radar bar is and whether karoo-ext tells an
    extension that radar is active.
- **Power stays on the last value after you stop pedalling** (forum, Marc Pontif, 2026-12-02): the Karoo's own power
  field drops to 0, the Ride Meter round field keeps the last value until pedalling again. Values are kept per stream
  until a new one arrives (`GaugeViewSession`). Possible fix: show 0 when no new power (and cadence) value came for
  3 s. The user wants to test first (Ride Meter power and power 3s next to the Karoo's own fields, stop pedalling).
- Not planned (user decision): a gear graphic like the Karoo's own gear field (Steven, 2026-12-04); per-profile
  settings (Johnny, 2026-12-07; 1.5.3's fallback was chosen instead; `ActiveRideProfile` in karoo-ext would allow it).
- Idea from Marc Pontif (2026-12-02): set the min/max range of the small dials in Settings. Not decided.

## Releases

### 1.5.5 (versionCode 15, built 2026-12-29)
- **Gear number** (Jack Morris, forum, 2026-12-28): new choice "Gear number (2 - 8)" for the top spots and round fields,
  next to the teeth (still the default). From `SHIFTING_FRONT_GEAR` / `SHIFTING_REAR_GEAR`. Text size is fixed on
  "2 - 12" (`sizeAs`) so it does not jump while shifting. A dash instead of "/", which looks like a 1 in sunlight
  (Jack; user chose the dash). Without a front number only the rear one is shown. On Jack's Karoo front 1 is the
  smallest chainring and rear 1 the largest sprocket (12 the smallest); the numbers are passed on unchanged.
  Checked on the user's eTap bike on 2026-12-29 (test build with the same code): "2 - 7" at 25.4 km/h and cadence 61,
  which fits rear 1 = largest sprocket if it has a 50 chainring and an 11-28 cassette. AXS and Di2 via Ki2 not checked.
- APK SHA-256 `7897ea1a2057ed7f8f0f61b51bc31280678fa1544eb7132bbf4c77a1c70b62a2`.

### 1.5.4 (versionCode 14, released 2026-12-12)
- **App name "Ride Meter"** (was "Karoo Ride Meter"; user, 2026-12-12: "Karoo" is not needed on the Karoo).
  `app_name`, the manifest `label` and the docs changed. Package `com.karooridemeter`, extension id
  `karoo-ride-meter` and the APK file name `KarooRideMeter-<version>.apk` stay (user's choice, 2026-12-12), so
  installs update in place and the download script keeps working. The Extensions list on the Karoo probably shows the
  online manifest `label`, not `app_name`: the 1.5.3 build with the new `app_name` still showed "Karoo Ride M..."
  (Graphic Meter, without a manifest, shows its new name at once). Confirmed 2026-12-12: after the 1.5.4 release
  the list still showed the old name until a restart of the Karoo; after the restart it shows "Ride Meter".

### 1.5.3 (versionCode 13, released 2026-12-08)
- **Fallback for the top spots** (Johnny Pugh, 2026-12-07: only one of his bikes has AXS, so the gear spot was blank
  on the others). Settings: under Top left and Top right "If this bike has no gear / shifting battery data, show
  instead" (default: keep "--"). `RideGauge.spotValue`: a GEAR spot without teeth or a SHIFT_BATTERY spot without
  battery shows the fallback. An AXS still asleep at the start shows the fallback until the first shift.
- **eTap label:** an SRAM sensor without "AXS" in its name shows "eTap" (`ShiftingBrand.SRAM_ETAP`); the user's
  older Red eTap pairs as `'Drivetrain SL4'`, manufacturer SRAM. Gear and battery worked on a ride (2026-12-03, both
  batteries full, so rear vs. front was not checked; the code reads the rear derailleur field first).
- Checked on the user's Karoo before release. APK SHA-256 `fa7d570ac2892b5ab7dda781887ea1977ec58917f76a5b2946d5f39e38220a91`.

### 1.5.2 (versionCode 12, released 2026-12-01)
Distance (under the speed, top spots, round field) and distance to finish with two decimals below 100, one from 100
up (Daniel Smith, Facebook). Ridden on 2026-12-01. APK SHA-256 `cd0136ed7908819b05c30708c4ff2ca67238943d23972b1eeef2dd1f1a16d771`.

### 1.5.1 (versionCode 11, released 2026-11-29)
HR, power, power 3s and cadence as top-spot choices (zone coloured, Daniel Smith); red arc up to the needle on the
speed and cadence dials and a thicker needle (pointer hard to see in sunlight: Marc Pontif, Pluxy). APK SHA-256 `81c45c06…f3d0`.

### 1.5.0 (versionCode 10, released 2026-11-20)
From forum tester feedback (2026-11-15):
- Top spots bigger: label beside the value, or under it, or hidden (Settings "Labels of the top spots").
- HR zones in the heart rate dial ring; colour style "Karoo zones" (grey, blue, green, yellow, orange, red, purple).
  karoo-ext only gives zone min/max, not the Karoo's zone colours (`UserProfile.Zone`), so these are copied by hand.
- "HR %MAX" as round field (small dial 50–100 %) and top spot, zone coloured.
- Grade in the top spots on a block in its slope colour.
- Choice "Round fields in a triangle" (fields ×1.15, dial ~16 % smaller on 478×721); bigger numbers in all round fields.

### 1.4.x (2026-11-12 / 14)
- 1.4.0: manifest URL meta-data (update check); bigger distance / average in the bottom of the dial; power dials with
  a thick ring in the power-zone colours up to the needle; "Distance" as top-spot choice; round fields as small dials
  (Settings "Round fields"); colour style "Classic" (stored as `color_style`, old `dark_bright_colors` still read).
- 1.4.1: "Done" button at the top and bottom of Settings; Android "transfer failed" tip in the docs.

### 1.3.0 (versionCode 7, 2026-11-09)
- What the dial shows (`DialValue`): each value is its own data field (speed, power, power 3s, heart rate, cadence),
  all declared in `extension_info.xml` (a test checks they match). Scales (`RideGauge.scale`): speed from Settings
  (mph 20/30/40/60), power 0 to 2×FTP rounded up to 100 W (300–1000, 400 without FTP), heart rate 60–200 (higher if
  max HR > 200), cadence 0–140. Under the value: average power / HR / cadence. In non-speed fields round field 1 shows speed.
- Units from `UserProfile.preferredUnit` (distance, elevation, temperature each on their own).
- Shifting brand from the Karoo's saved sensors (`ShiftingBrand`, see below).
- Dial ticks `tickSteps(range)`: 5/1 below 60, 10/2, 10/5 from 90, 20/5 from 120, 50/10 from 300, 100/20 from 600.
- Power unit shown as "watt" above the value.

### 1.2.0 (2026-11-08)
AXS FULL instead of the SDK name NEW; light/dark mode (`RideTheme`, reads `UiModeManager.nightMode` every frame);
dark-mode colour choice; choosable spots above the dial (`StatusValue`); about 30 % bigger top-spot text.

### 1.1.x and 1.0.x (2026-11-07)
- 1.0.0: split off from the developer's earlier Karoo Graphic Meter project (its Ride Meter field, 0.8.1) into its own
  app with its own extension id, settings (`RideSettings`, prefs `ride_meter_settings`) and settings screen.
- 1.0.1: `ShiftBatteryTracker`: once Ki2 reported a Di2 %, keep "Di2" and the last % while shifting data keeps coming;
  forget it after 2 minutes without any battery data (fixed "AXS GOOD" on the Di2 bike).
- 1.1.0: status row above the dial (battery left, gear right); under the speed: distance or average speed.
- 1.1.1: first release build, signed with the release key. 1.1.2: on full-page fields the status row starts right
  under the Karoo's ride bar (6.3 % of the height).

## Technical notes

- **Shifting battery.** The Karoo sends a level, not a percentage (`SHIFTING_BATTERY`; SDK `BatteryStatus` ordinal):
  NEW (shown as FULL) > 95 %, GOOD 81–95, OK 46–80, LOW 16–45, CRITICAL ≤ 15; grey "--" when unknown. Ride Meter reads
  `SHIFTING_BATTERY_STATUS_REAR_DERAILLEUR` first, then the generic `SHIFTING_BATTERY_STATUS`; the front derailleur is
  not used.
- **Brand label** (`ShiftingBrand`): the stream has no brand, so the name comes from the Karoo's saved sensors
  (`SavedDevices`): the sensor matching the data point's `sourceId`, else the only shifting brand among the enabled
  sensors. SRAM with "AXS" in the name → "AXS", SRAM otherwise → "eTap", Campagnolo → "Campa" (confirmed by a tester),
  Shimano → "Di2", unknown → "Batt". On the developer's Karoo: `23065-34-5 'AXS System 2065'` and
  `37417-34-5 'Drivetrain SL4'` (both manufacturer SRAM), `ki2::39000-1-5 'Di2 39000'` (no manufacturer).
- **Shimano Di2** via the Ki2 extension (`com.valterc.ki2`, id `ki2`): Ki2's `DATATYPE_SHIFTING_BATTERY_PERCENTAGE`
  (0–100 %) is read as `TYPE_EXT::ki2::DATATYPE_SHIFTING_BATTERY_PERCENTAGE`; Di2 wins when both report. Gear only
  when the Di2 is added as a Karoo sensor (Sensors → + → Extensions → Ki2); Ki2 then publishes the built-in
  `SHIFTING_FRONT_GEAR` / `SHIFTING_REAR_GEAR` (TEETH) and `SHIFTING_BATTERY`.
- **Units seen on the device:** grade %, elevation m, distance to destination in metres, W/kg confirmed. NP's first
  value is `Double.MIN_VALUE` (the Karoo's "no value yet", shown as 0); calories are fractional kcal.
- **Light/dark:** the Karoo sets the system night mode when the rider switches (dark = "Night mode: yes").
- **Memory:** on 2026-11-07 the Karoo's own ride app once crashed with `OutOfMemoryError` while pages were being
  edited; not shown to be caused by Ride Meter and not seen again. If it happens again, suspects are the frame size
  and rate (≈ 400 KB RGB_565 frames, up to 2 per second) and the many stream subscriptions.
- `GaugeViewSession` logs the first raw value of every stream (`first <type> = {...}`), not live values.
