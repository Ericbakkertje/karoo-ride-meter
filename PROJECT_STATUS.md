# Karoo Ride Meter — Project Status

_Last updated: 2026-11-09 — 1.3.0: power / power 3s / heart rate / cadence on the dial (own fields), imperial units (release built, not yet installed). 1.2.0 verified on the device and on rides._

## Version

| | |
|---|---|
| App version | **1.3.0** (`versionCode 7`) |
| Application ID | `com.karooridemeter` |
| Extension ID | `karoo-ride-meter` (field typeIds `ride-meter`, `ride-meter-power`, `ride-meter-power-3s`, `ride-meter-heart-rate`, `ride-meter-cadence`) |
| Hammerhead SDK | `io.hammerhead:karoo-ext:1.1.9` |
| Toolchain | Kotlin 2.0.0, Android Gradle Plugin 8.5.2, Gradle 8.8 (wrapper), JDK 17 |
| Android | compileSdk/targetSdk 34, minSdk 23 (Karoo 3 runs Android 12L, API 32; Karoo 2 confirmed working by a tester) |

## 1.3.0 (2026-11-09, approved from previews)
- `DialValue`: what the dial shows; each value is its own data field (typeId per value, all declared in
  `extension_info.xml`; a test checks they match). Scales (`RideGauge.scale`): speed from Settings (or the matching mph
  scale 20/30/40/60), power 0 to 2×FTP rounded up to 100 W (300–1000, 400 when FTP unknown), heart rate 60–200 (higher if
  max HR > 200), cadence 0–140 (0 kept for coasting). Under the value: average power / HR / cadence
  (`AVERAGE_POWER`, `AVERAGE_HR`, `AVERAGE_CADENCE`). In non-speed fields, round field 1 shows speed and the other two
  show the user's choices without the dial's own value.
- `Units` from `UserProfile.preferredUnit`: distance (speed mph, distance / to finish mi), elevation (altitude / climb ft),
  temperature (°F), each on its own. Settings names are now unit-neutral.
- Shifting battery brand (`ShiftingBrand`): the SHIFTING_BATTERY stream has no brand, so the name comes from the Karoo's
  saved sensors (`SavedDevices`): the sensor matching the data point's `sourceId`, else the only shifting brand among the
  enabled sensors. SRAM → "AXS", Campagnolo → "Campa" (a tester's Campagnolo Record 13 showed "AXS" before), Shimano → "Di2",
  unknown → "Batt". Seen on the device (2026-11-09): `23065-34-5 'AXS System 2065'` and `37417-34-5 'Drivetrain 37417'`
  with manufacturer `SRAM` (→ AXS), `ki2::39000-1-5 'Di2 39000'` without manufacturer (name → Di2, disabled).
  Campagnolo confirmed by the tester (2026-11-21): the battery shows "Campa".
- Dial ticks: `tickSteps(range)` 5/1 below 60, 10/2, 10/5 from 90, 20/5 from 120, 50/10 from 300, 100/20 from 600.
- Release APK `dist/KarooRideMeter-1.3.0.apk`, SHA-256 `e92b1fb3f92e7303d436284f399b529046670b8b4ed30299147fb8aabf37466a`,
  same release key. Tests: 33 (RideMeterTest 25, SettingsActivityTest 6, ZonesTest 2).
- Power unit shown as "watt" above the value (was "W"; changed after the test ride on 2026-11-10).
- Verified on the device 2026-11-09/10: the four new fields appear in the page editor (Ride Meter → ...), profile arrives
  (FTP 199, max HR 182), imperial units work, SRAM sensors named AXS. Test ride 2026-11-10 (ended 12:29, battery 98 → 70 %):
  no render errors, no crashes.

## 1.2.0 on the device (2026-11-08 / 09)
- Installed via the companion app (shared the 1.2.0 release link from the phone) over 1.1.2: settings kept.
- Verified: light/dark switching, choosable spots above the dial (log: TEMPERATURE 23 °C, PRESSURE_ELEVATION ≈ 0.5 m).
- Ride 2026-11-09 (09:47–12:18, 3–13 °C): no Ride Meter errors, no crashes or out-of-memory; battery 96 → 72 %.
  Distance to finish matched the Karoo on a route home (so DISTANCE_TO_DESTINATION is in metres).

## 1.2.0 (2026-11-08, approved from previews)

- **AXS FULL:** the top battery level reads FULL instead of the SDK name NEW (`DrivetrainBattery.label`).
- **Light/dark mode:** `RideTheme` (Palette.kt). The data field reads `UiModeManager.nightMode` every frame
  (Karoo sets it: dark = "Night mode: yes", light = "no"; checked on the device 2026-11-08), so the field follows a
  switch within a second. Light: light-grey card, dark text and ticks, always the bright ring colours.
- **Dark-mode colours:** Settings choice normal (neon, default) or bright (`RideTheme.BRIGHT_ZONES`).
- **Spots above the dial** (`StatusValue`, Settings "Above the dial"): shifting battery (default left), gear
  (default right), temperature, grade, altitude (`PRESSURE_ELEVATION_CORRECTION`), elevation gain, distance to finish
  (`DISTANCE_TO_DESTINATION`, assumed metres, unverified), or nothing. Both nothing: no status row, the dial moves up.
- **Bigger status text:** about 30 % larger (row height 2.35 → 2.85 icon heights); the battery text shrinks to fit
  next to the dial ("AXS CRITICAL" on a half page).
- Release APK `dist/KarooRideMeter-1.2.0.apk`, SHA-256 `e44fb67507b6cf764be994ad4ba5ca49c6451b8a85b3ceac3d03860b30ff3244`,
  same release key as 1.1.x. Tests: 27 (RideMeterTest 19, SettingsActivityTest 6, ZonesTest 2).
- To check on the device: light/dark switch while the field is on screen; distance to finish on a route; the update
  via the companion app (sharing the 1.2.0 link) keeps settings and fields.

## Origin

Split from `~/Downloads/karoo-graphic-meter` on 2026-11-07 at the user's request. The code is the Ride Meter
from Graphic Meter 0.8.1 (branch `feature/ride-dial`, commit history there), with its own:
- extension `RideMeterExtension` (id `karoo-ride-meter`, log tag `KarooRideMeter`),
- settings `RideSettings` (prefs `ride_meter_settings`: dial scale 30/45/60/90, default 60, and the three fields) and
  a settings screen "Ride Meter Settings" (dial scale + three dropdowns). Settings are **not** carried over from the
  Graphic Meter: they start at the defaults (0–60, Slope % / Time of day / Cadence).
- copies of the shared pieces: `GaugePalette` (`Palette.kt`), power and HR zones (`Zones.kt`), `GaugeViewSession`.

Because the extension id changed, a Ride Meter field placed on a page with the Graphic Meter must be
**re-added** from the "Ride Meter" extension in the Karoo field picker.

## 1.1.0 layout changes (approved from previews on 2026-11-07)

- **Status row** above the dial: battery block on the left (icon + `Di2 70%` / `AXS GOOD`, centred on each other,
  starting at the dial's left edge) and gear block on the right (`52 / 14` with `GEAR` centred under it, ending at
  the dial's right edge). On full-page fields (h ≥ 600) the row starts below the top 6 %, where the Karoo's
  ride bar (time / paused) covers the field; the dial and circles move down to make room.
- The gear line inside the dial is gone. **Under the speed** (Settings, "Under the speed"): **Distance** (default,
  `142.7 km`) or **Average speed** (small grey `AVG` label above `26.08` — two decimals since 1.1.1; km/h is already shown above the speed;
  the round field "Average speed" keeps one decimal).
  A larger distance in the bottom gap of the dial was tried and rejected by the user (kept the small size).

## The Ride Meter field (`ride-meter`) — `RideMeterDataType`, `RideGauge`, `RideRenderer`
- **0.8.0 design (approved from a preview on 2026-11-07):** 270° **dial face** instead of the colour band —
  thin grey ring, major ticks with numbers every 10 km/h and minor ticks every 2 (0–90: 10/5; 0–30 and 0–45: 5/1),
  ticks up to the current speed lit white, the rest grey; numbers up to the speed white. **Red tapered pointer**
  across the ticks with a dark outline; above the scale it pins to the end.
- Centre: `km/h`, big speed, `Gear 40 / 15` (AXS front/rear teeth), **distance only** (`61.2 km`, ride time removed
  at the user's request; ride time is still a field choice).
- **Three round data fields** (circles with a coloured ring), chosen in Settings (`SettingsActivity` / `RideSettings`, dropdown per field, default
  Slope % / Time of day / Cadence). Choices: slope, time of day, cadence, HR, power, power 3s, W/kg, avg power, NP,
  avg/max speed, distance, ride time, climb (m), gear, temperature, calories. Power/HR use the profile zone colours.
  Tall fields: three circles in a row under the dial (dial + row centred together). Wide fields: three circles
  stacked on the right if each is ≥ 90 px, otherwise circle / one-line `LABEL: value` / circle.
  Small fields (h < 150 or w < 200): dial and text only.
- **Shifting battery** top-left instead of the Karoo battery (`ShiftBattery`), for SRAM AXS and (0.8.1) Shimano Di2:
  - **Shimano Di2** via the **Ki2** extension (`com.valterc.ki2`, id `ki2`, v16.0 on the device; Hammerhead does
    not support Di2 itself). Ki2 exposes a numeric field `DATATYPE_SHIFTING_BATTERY_PERCENTAGE` (0–100 %), read as
    `TYPE_EXT::ki2::DATATYPE_SHIFTING_BATTERY_PERCENTAGE`. Shown as `Di2 87%`, icon filled to the %, colour by the
    same level thresholds. Di2 wins when both report.
  - **Di2 gear:** Ki2's own gear fields are view-only, but when the Di2 is **added as a Karoo sensor**
    (Sensors → + → Extensions → Ki2 connection, gearing set in Ki2 and in the Karoo sensor), Ki2 publishes the
    built-in `SHIFTING_FRONT_GEAR` / `SHIFTING_REAR_GEAR` (index, max, TEETH) and `SHIFTING_BATTERY`
    (`SHIFTING_BATTERY_STATUS` = BatteryStatus ordinal) — source: valterc/ki2 `karoo/device/ShiftingDevice.kt`.
    **Verified 2026-11-07 13:45–13:48** after the user added the sensor: log `FRONT_GEAR = {..., TEETH=52.0}`,
    `REAR_GEAR = {GEAR=8, MAX=12, TEETH=15.0}`, `SHIFTING_BATTERY = {FIELD_SHIFTING_BATTERY_STATUS_ID=1.0}` (GOOD);
    the Ride Meter showed `Gear 52 / 14` live. This also confirms the BatteryStatus-ordinal assumption for the stream
    (seen via Ki2; AXS itself still unseen). The status arrives in the generic `SHIFTING_BATTERY_STATUS` field,
    which the Ride Meter reads as fallback. **Verified on the device 2026-11-07 13:44** (S-Works profile):
    log `first TYPE_EXT::ki2::DATATYPE_SHIFTING_BATTERY_PERCENTAGE = {FIELD_SINGLE_ID=70.0}`, field showed `Di2 70%`
    in yellow, matching Ki2's own "Shifting Battery %" field (70).
  - **SRAM AXS**: icon filled to the level + `AXS <LEVEL>`; unknown = grey outline + `SHIFT --`.
  The Karoo sends a level, not a percentage (`SHIFTING_BATTERY`, rear derailleur field; SDK `BatteryStatus`):
  NEW > 95 % (full, turquoise), GOOD 81–95 (turquoise), OK 46–80 (yellow), LOW 16–45 (pink), CRITICAL ≤ 15 (red);
  grey outline + `AXS --` when unknown. The raw value is **assumed** to be the BatteryStatus ordinal (0–4, 5 = invalid);
  values > 5 are read as a percentage. **Unverified** — check `first TYPE_SHIFTING_BATTERY... = {...}` in the log.
  On 2026-11-07 13:21 the AXS sent nothing (asleep), so the field showed `AXS --`.
- Ring colours (slope/cadence): slope blue (< −2 %), turquoise (flat), yellow (2–5), pink (5–8), rose red (≥ 8);
  cadence yellow (< 70), turquoise (70–99), purple (100+), grey when 0 / no data.
- Streams: SPEED, DISTANCE, RIDE_TIME, ELEVATION_GRADE, CADENCE, SHIFTING_BATTERY, Ki2 battery %,
  SHIFTING_FRONT_GEAR / SHIFTING_REAR_GEAR (TEETH fields), plus every stream a field can show (all subscribed).
  Clock from the Karoo's own time. BATTERY_PERCENT (Karoo battery) is no longer used.
- **Units:** grade % and elevation m confirmed from the 2026-11-07 ride file. Still **unverified**: ride time
  (ms assumed), W/kg, AXS gear teeth and battery (Di2 via Ki2 verified). `GaugeViewSession` logs the
  first raw values of every stream (`first <type> = {...}`).
- User's bike (from the 2026-11-06 ride file): SRAM AXS 1×12, 40T chainring, cassette 11…32+ (gears 1–2 unseen),
  mostly on the 15/13/17.


## Release APK (1.1.2)

`dist/KarooRideMeter-1.1.2.apk` · 2,925,633 bytes · SHA-256 `ba5bae9be36d07d54f4969212e1dc8a8a0785152fdc2a7cfd6a012a22e2b2199`
(release key, same certificate as 1.1.1). **Installed on the developer's Karoo 2026-11-07 15:49:16** over 1.1.1
(`adb install -r`, settings kept), connected, no crash. 1.1.2 change: on full-page fields the status row starts right
below the Karoo's ride bar (6.3 %) and the dial follows straight under it (spare height at the bottom), about 37 px
higher than 1.1.1 — the user found the screen sat too low during the test ride.

### 1.1.1 (first release)

```
~/Downloads/karoo-ride-meter/dist/KarooRideMeter-1.1.1.apk   (+ dist/INSTALL.md, install notes in Dutch; was TESTERS.md until 2026-11-21)
```
Release build (`./gradlew assembleRelease`, not debuggable, no minify), 2,925,508 bytes ·
SHA-256 `881bd270c744faa552d8cca89cadcdf3d3e239cfe3ca97dc7d5dc2add8aa9082`.
Signed (v1 + v2) with the **release key** `~/Downloads/karoo-signing/karoo-release.jks` (alias `karoo`,
certificate SHA-256 `5a8c8cbe…415ae4`). Passwords are in `keystore.properties` (project root, git-ignored) and a
backup copy in `~/Downloads/karoo-signing/`. **Back up that folder**: every future release must be signed with this
key, or testers cannot update over their installed version.
**Installed on the developer's Karoo 2026-11-07 15:29:21** (debug build uninstalled first; on-device APK SHA-256
matches `dist/`, not debuggable, extension connected, no crash). Settings were reset by the uninstall; before it
they were: scale 0–90, fields Cadence / HR / Power 3s, under the speed = distance (default).
From now on install release builds there (`adb install -r dist/...apk`); a debug build no longer installs over it.
Seen on screen 15:31 (478×721, release build): field re-added via the picker (preview 478×642 at 15:30:54),
live speed 1.7 km/h, scale 0–60, under the speed = AVG (`--`, no ride recording), fields Cadence / HR / Power 3s,
`SHIFT --` and `-- / --` (shifting asleep). No errors.

## Latest APK

```
~/Downloads/karoo-ride-meter/app/build/outputs/apk/debug/app-debug.apk
```
Built 2026-11-07 (1.1.1) · 3,701,093 bytes ·
SHA-256 `6e860cada18f2e4f731187b664405a277d7c4fbba1c67e7122e7d2cdb683e8c4`

Build and test:
```bash
cd ~/Downloads/karoo-ride-meter
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew testDebugUnitTest assembleDebug
```
Requires a GitHub token with `read:packages` in `~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`).

## Tests (Mac)

**22 / 22 passing** (`./gradlew testDebugUnitTest`):

| Test class | Tests | Covers |
|---|---|---|
| `RideMeterTest` | 16 | Texts/colours, Di2 memory when Ki2's % pauses (and forgetting it after 2 min of silence), every field choice, AXS level mapping, AXS/Di2 battery choice and Ki2 id, tick steps, previews at 7 sizes + every battery level (PNGs in `app/build/gauge-previews/`), dial and circles inside the field, lit/dim ticks, red pointer, ring colours |
| `SettingsActivityTest` | 4 | Default scale 60 + labels, saving a scale, under-the-speed choice, default fields and saving a choice |
| `ZonesTest` | 2 | Power zones from FTP / profile, HR zones from max HR / profile |

Rendering tests use Robolectric native graphics (real `android.graphics` on the Mac).

## Installation & testing status on the Karoo 3

- Installed: **1.1.1 release** (signed with the release key), 2026-11-07 15:29:21. Before: 1.1.1 debug 15:17:10, 1.1.0 debug 15:09:30 (extension connected, no crash). Seen on screen 15:11 (478×721, scale 0–90): status row with
  `SHIFT --` left and `-- / --` GEAR right (shifting asleep), `-- km` under the speed, round fields; layout as in the previews.
  Before: 1.0.1, 2026-11-07 14:47:22 (after the short ride was saved; extension reconnected, no crash).
  Earlier: 1.0.0 at 13:58:27, together with Karoo Graphic Meter 0.9.0 (which no longer has the
  Ride Meter). Extension connected (`KarooRideMeter: Karoo system connected: true`), no crash of this app.
- **Seen on the device 2026-11-07 14:04** (S-Works profile, field re-added, 478×721 page): dial, pointer,
  `Di2 70%`, `Gear 52 / 14`, round fields Cadence / HR / Power 3s (chosen by the user in Ride Meter Settings).
  Log: Ki2 battery `70.0`, `SHIFTING_BATTERY_STATUS = 1.0`, front 52 T (2/2), rear 14 T (9/12).
- **Watch:** at 14:02:02, while the user was editing pages, the Karoo's own ride app (`io.hammerhead.rideapp`)
  crashed with `OutOfMemoryError` (128 MB heap limit) while reading an incoming Binder parcel (`Parcel.readStringList`
  in a timeseries data model). It restarted by itself (14:04:21). Not shown to be caused by this app: our processes
  kept running, and it was the only OOM in the crash log since 10:04 (that included a 2 h ride with Graphic Meter 0.7.0).
  If it happens again, suspects are the size/rate of the graphical frames (Ride Meter frame ≈ 364×549 RGB_565
  ≈ 400 KB, up to 2/s) and the many stream subscriptions; options: lower MAX_PIXELS or the frame rate.
- Verified as part of Graphic Meter 0.8.0/0.8.1 on 2026-11-07: dial and round fields render (478×721 page);
  Di2 battery (`Di2 70%`) and gear (`Gear 52 / 14`) via Ki2 on the S-Works profile.

## Short ride 2026-11-07 (14:38–14:45, S-Works / Di2, no HR strap; saved 14:45, FIT `0b190b95…`)

- No crash of either app, and no new crash of the Karoo ride app (only the 14:02 OOM in the crash log).
- First values seen: power 51 W (3s/10s/30s 51), avg power 74, max 74, W/kg 0.689 (= 51 W / 74 kg, so **W/kg confirmed**),
  NP first value `4.9E-324` (Double.MIN_VALUE, the Karoo's "no value yet"; shown as 0), cadence first value 0
  (the FIT file has cadence: avg 46, max 55 rpm, so it did stream later), max speed 3.70 m/s (13.3 km/h), calories 0.16 (fractional kcal), ride time 0 at start.
- Screen at 14:43 (paused, 0:00:53, 0.2 km): dial scale **0–90** (chosen by the user), `Gear 52 / 19`, round fields `--`.
- **Bug:** the battery read **`AXS GOOD` on the Di2 bike**. Ki2's % stream was not streaming at that moment, so the
  Ride Meter fell back to the generic `SHIFTING_BATTERY` stream, which Ki2 also feeds (Di2 added as a Karoo sensor)
  and which the code always labels "AXS". **Fixed in 1.0.1** (`ShiftBatteryTracker`): once Ki2 reported a %, the field
  keeps "Di2" and the last known % while any shifting battery data keeps coming; it forgets Di2 only after 2 minutes
  with no battery data at all while the field is on screen (e.g. after switching to the AXS bike).
- The battery **icon** was hidden under the Karoo's yellow paused/recording bar at the top of the screen; only the
  text line below it was visible.
- Only first values are logged, so live values during the ride cannot be checked afterwards.
- FIT: 53 s moving, 0.21 km, avg 13.9 km/h, grade −1.1 … +0.6 %, altitude 0.0–0.2 m.

## Test ride with the release build 2026-11-07 (15:35:51–15:38, S-Works / Di2, FIT `5dccf2f4…`)

- No crash at all in the crash log (our apps, Ki2 and the Karoo ride app).
- Ride Meter (release 1.1.1) and Graphic Meter both received live data; first values: Ki2 battery 70 %,
  `SHIFTING_BATTERY_STATUS` 1 (GOOD), gear 52 T front (2/2), 17 T rear (6/12), HR avg/max 83 (HR strap on this time).
- FIT: 1 min moving, 0.24 km, avg 13.2 km/h, cadence avg 39 / max 53 rpm, grade −0.9 … +1.8 %, altitude 0.2–0.8 m.
- On-screen values during the ride were not checked (only first values are logged; the screen was not captured).

## User reports 2026-11-08

- **50 km ride with 1.1.2 (release) on the developer's Karoo 3: no problems** (reported by the user; logs not checked).
- **Karoo 2: confirmed working** by a tester (reported to the user; not seen by us, details unknown).
- Karoo 1 cannot run karoo-ext extensions, so it is not supported.
- GitHub release v1.1.2: 22 APK downloads on 2026-11-08 (`python3 tools/downloads.py`; 1 was our own test download).

## License

GPL-3.0 (`LICENSE`), added 2026-11-11.

## Release files

Since 1.4.0 the app has `io.hammerhead.karooext.MANIFEST_URL` meta-data pointing to the release `manifest.json` (found in Ki2/Headwind/myWindsock); that is what lets the Karoo offer updates.


Every GitHub release gets three assets: the APK, `manifest.json` (update check on the Karoo, same format as Ki2: bump `latestVersion`, `latestVersionCode`, the APK name in `latestApkUrl` and `releaseNotes`) and `icon.png`. Copies are in `dist/` (git-ignored). Added to 1.3.0 on 2026-11-11.
`developer` in manifest.json is "Eric Bakker" (shown on the Karoo; was "Ericbakkertje" until 2026-11-21).
Extension Library: manifest URL added in the Hammerhead developer dashboard on 2026-11-21 (status Pending, approval by SRAM via hammerhead.integrations@sram.com plus SDK licence agreement). The user's Karoo then showed the Ride Meter in Extensions and updated to 1.5.0.

## Next steps

1. Bigger distance (and average) in the middle of the dial: large number with a small grey unit ("61.2 km"), lower, between the bottom ends of the scale; "AVG" label moves down with it. Built and checked in all preview sizes 2026-11-11 (in 1.4.0).
2. Power dials (Power and Power 3s): thick ring in the power-zone colours (from the Karoo profile) from 0 up to the needle; the rest stays the thin grey ring. Speed, HR and cadence unchanged. Built and unit-tested 2026-11-11 (in 1.4.0). Zones come from the Karoo settings item **Training metrics** (FTP and power zones); named in README/TESTERS.
3. "Distance" added as a choice for the two spots above the dial (user request: distance left, distance to finish right, average speed under the speed). Built and unit-tested 2026-11-12, in 1.4.0.
3c. Settings screen: "Done" button top and bottom (user feedback, forum 2026-11-13: could not find how to leave the screen). README/TESTERS: Android "transfer failed" tip and where Ride Meter Settings is. In 1.4.1.
3b. Round fields as small dials (Settings "Round fields": number in a coloured circle (default) or small dial with needle; speed/avg/max speed, power/3s/avg/NP, HR, cadence and slope -10..+20 %; others stay a number). Colour choice "Classic" (blue, green, lime, yellow, orange, real red, purple; deeper set in light mode), stored as `color_style` (old `dark_bright_colors` still read). Both in 1.4.0 (2026-11-12).
4. Larger, non-bold small text (user request, "old eyes"): previews first, maybe as a Settings option.
6. ~~Campagnolo tester to confirm the battery now says "Campa".~~ Confirmed 2026-11-21.
9. ~~Done in 1.5.1 (2026-11-29).~~ Plain heart rate, power, power 3s and cadence as choices for the two spots above the dial (user Daniel Smith, Facebook 2026-11-23: wants current HR and power or cadence on either side; today only "Heart rate, % of max" exists in `StatusValue`). Small change, candidate for 1.5.1; previews first.
10. Leave room for a radar sidebar (user Michael Andrews, Facebook 2026-11-26: the Karoo's radar bar from a Magene radar, set on the right side in Australia, covers the top-right spot above the dial). Idea: Settings option "Leave room for radar: none / left / right" that insets the layout on that side. Workaround for now: set that top spot to Nothing. Check first how wide the Karoo radar bar is and whether karoo-ext tells an extension that radar is active.
11. ~~Done in 1.5.1 (2026-11-29): red arc up to the needle on speed/cadence (and power without zones), needle wider (half 0.05 r, base 0.72 r).~~ Pointer hard to see in bright sunlight (forum, Marc Pontif 2026-11-29; Facebook, Pluxy: "red pointer may be bigger"). Ideas: on the speed and cadence dials fill the arc up to the needle in red (or a colour per style), like the small dials and the power/HR zone ring; and a thicker/longer pointer. Previews first, check in light and dark mode.
12. ~~Done in 1.5.2 (2026-12-01).~~ Distance with two decimals (user Daniel Smith, Facebook, reported 2026-12-01). Agreed design: below 100 two decimals ("4.93 km"), from 100 up one decimal ("123.4 km"), same for miles. Proposed: for everyone, no setting; round at the switch so "100.00" never shows. The last digit changes more often (about every 1.2 s at 30 km/h), so more redraws. Previews first (full, half and small field, with 4.93, 99.99 and 123.4).

## 1.5.3 (versionCode 13, built 2026-12-08)

- **Fallback for the top spots** (user Johnny Pugh, 2026-12-07: Ride Meter on several profiles, only one bike has AXS, so the gear spot is blank on the others; per-profile settings considered, the simpler fallback chosen for now). Settings: under Top left and Top right "If this bike has no gear / shifting battery data, show instead" (default: keep "--"). `RideGauge.spotValue`: a GEAR spot without teeth or a SHIFT_BATTERY spot without battery shows the fallback. An AXS still asleep at the start shows the fallback until the first shift. Per-profile settings stay possible later: karoo-ext 1.1.9 has `ActiveRideProfile`.
- **eTap label:** SRAM sensor without "AXS" in its name shows "eTap" (`ShiftingBrand.SRAM_ETAP`); the user's older Red eTap pairs as `'Drivetrain SL4'`, manufacturer SRAM. Gear and battery worked on a ride (2026-12-03, both batteries full, so rear vs. front not checked; the code takes the rear derailleur field first).
- Both checked on the user's Karoo before release. All 53 unit tests pass. APK SHA-256 `fa7d570ac2892b5ab7dda781887ea1977ec58917f76a5b2946d5f39e38220a91`, same signing key.

## 1.5.2 (versionCode 12, built 2026-12-01)

Item 12: distance (under the speed, top spots, round field) and distance to finish with two decimals below 100, one from 100 up. All 51 unit tests pass, previews checked in all seven field sizes, installed on the user's Karoo and ridden on 2026-12-01. The needle stays as in 1.5.1 (user: "naald is goed zo"). APK SHA-256 `cd0136ed7908819b05c30708c4ff2ca67238943d23972b1eeef2dd1f1a16d771`, same signing key.

## 1.5.1 (versionCode 11, built 2026-11-29)

Items 9 and 11 of the next steps: HR, power, power 3s and cadence as top-spot choices (zone coloured); red arc up to the needle on the speed and cadence dials and a thicker needle. Previews approved 2026-11-29. APK SHA-256 `81c45c06…f3d0`, same signing key as 1.5.0.

## 1.5.0 (tester feedback, forum 2026-11-15; versionCode 10, released 2026-11-20)

Agreed with the user: 2, 3, 4 and 5 go into the next test build (previews first); 1 needs a closer look.

- [x] **Top spots bigger (2):** (built 2026-11-20, Settings "Labels of the top spots": beside (default) / under / none) label beside the value (left spot: label left of the value; right spot: label right of it) and a Settings option to hide the labels so the value can grow.
- [x] **Zone colours (3):** (built 2026-11-20: HR ring on the HR dial; colour style "Karoo zones" = grey, blue, green, yellow, orange, red, purple; HR 5 zones grey, blue, green, orange, red; not checked against the Karoo screen yet) HR zones in the main-dial ring like power already has. Karoo-ext 1.1.9 only gives zone min/max, NOT the Karoo's zone colours (checked `UserProfile.Zone`), so add a colour style "Karoo" that copies Hammerhead's default zone colours.
- [x] **% of max HR (4):** (built 2026-11-20: round field "HR %MAX" (small dial 50-100 %) and top spot, zone coloured) new choice for the round fields (and maybe the dial), from `UserProfile.maxHr`.
- [x] **Grade at the top in colour (5):** (built 2026-11-20, always on for Grade) coloured block behind the grade value in the top spots, using `slopeColor`.
- [x] **Bigger bottom circles (1):** (built 2026-11-20 as a choice "Round fields in a triangle": fields x1.15, dial shrinks ~16 % on 478x721; default stays the row. Numbers in all round fields bigger (0.38 d / mini 0.32 d). Waiting for the user's preview verdict.) Original idea: middle circle down to the bottom edge, outer two up beside the open bottom of the dial, so all three can be ~20-25% bigger; also a bigger number in the small dials (now d*0.27). Previews before building.
