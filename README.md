# Call and SMS stats

[![GitHub release](https://img.shields.io/github/v/release/necik/CallAndSMSStats)](https://github.com/necik/CallAndSMSStats/releases)
[![Downloads](https://img.shields.io/github/downloads/necik/CallAndSMSStats/total)](https://github.com/necik/CallAndSMSStats/releases)

Android app (Java) giving an overview of your calls and SMS by day, week, month,
or year.

## Features

### Main screen
A list of time periods, sorted from the current one back into the past. A row of
chips at the top switches the aggregation period — **Day / Week / Month / Year**
(the choice is remembered across restarts). Each item shows, for that period:

- total time and count of incoming calls (HH:MM:SS · count),
- total time and count of outgoing calls (HH:MM:SS · count),
- number of missed calls,
- number of rejected calls,
- number of incoming SMS,
- number of outgoing SMS,
- number of incoming and outgoing MMS/RCS messages,
- total mobile data used (received + sent; see [Permissions](#permissions)).

On dual-SIM phones a second chip row above the period chips lets you filter by
**SIM** (All / individual SIMs); the choice also carries into the detail. It
applies to calls, SMS and MMS/RCS (SMS/MMS exactly via `sub_id`, calls best-effort
via the phone account). Mobile data can't be attributed to a single SIM, so it
shows "—" while a specific SIM is selected.

Periods with no activity are still shown (with zeros), so the list is continuous
from the current period back to the oldest data. Period labels follow the device
locale (e.g. day with weekday, week as a date range, "June 2026", "2026").

> Note: Some manufacturer Android skins store rejected calls inconsistently
> (they are sometimes recorded as missed), so the split between missed and
> rejected depends on how the specific device classifies them.
>
> "MMS/RCS" is a single combined count: delivery reports and notifications are
> excluded, but RCS messages that a device stores in the MMS database can't be
> reliably told apart from real MMS, so they are counted together.

### Period detail
Tapping a period opens a chronological list (newest first) of the individual
calls and SMS the summary was built from — handy for verifying the numbers on
the card. Each record shows the type, contact/number, date and time, and for
completed calls also the duration.

- **Quick filtering** by event type (chips): All, Incoming/Outgoing calls,
  Missed, Rejected, Incoming/Outgoing SMS, Incoming/Outgoing MMS/RCS. The last
  selected filter is remembered (even after a restart). The SIM filter selected
  on the main screen also applies here.
- **Mobile data** chip: shows the period's mobile-data usage **broken down by
  app** (device-wide, per UID, largest first, each with its app icon) instead of
  the event list. Requires
  "Usage access" (tap the hint to enable it). Not shown under "All".
- **Names for SMS**: if the sender is a phone number stored in contacts, the
  name is shown; an alphanumeric sender ID (e.g. "Vodafone") and numbers not in
  the address book are kept as-is. For calls the name comes from the call log
  (`CACHED_NAME`).

### Data export
The **Export** action in the top bar exports all data (summaries and details for
all periods of the selected granularity) into a single file and opens the system
**share sheet** — the file can be saved to Google Drive, sent by e-mail, saved to
Files, etc.

- Choice of format: **CSV** (two sections `# SUMMARY` and `# DETAILS`, opens in
  Sheets/Excel) or **JSON** (hierarchical per period, for machine processing).
- Summaries include the mobile-data total (`MobileDataBytes` column / field, in
  raw bytes; empty/`null` when usage access is not granted).
- Date/time in the export uses the stable, locale-independent form
  `yyyy-MM-dd HH:mm:ss` so the file is portable.
- **Requires no extra permission for exporting** — the file is written to the app
  cache and shared via `FileProvider`.

### Gestures
Both screens support:

- **Pull to refresh** — swipe down to reload the data.
- **Swipe left/right** — a horizontal swipe moves to the next/previous chip
  (the aggregation period on the main screen, the type filter in the detail).

## Permissions

| Permission | Purpose | Required |
|---|---|---|
| `READ_CALL_LOG` | call durations and types | yes |
| `READ_SMS` | SMS counts | yes |
| `READ_CONTACTS` | names for SMS from the address book | no (number is shown without it) |
| `READ_PHONE_STATE` | list SIM cards for the per-SIM filter | no (SIM row is hidden without it) |
| `PACKAGE_USAGE_STATS` ("Usage access") | mobile data usage per period | no (data shows "—" without it) |
| `QUERY_ALL_PACKAGES` | resolve app names and icons in the per-app data breakdown | install-time (no prompt) |

The app requests the runtime permissions on launch. `PACKAGE_USAGE_STATS` is a
special access that cannot be granted by a normal dialog — it must be enabled
manually in **Settings → Apps → Special app access → Usage access**. The app
offers to open that screen (once), and while it is off, the mobile-data value is
a tappable "—" that opens the same screen; once enabled, the list refreshes
automatically.

Note: Google Play heavily restricts `READ_CALL_LOG`, `READ_SMS` and
`QUERY_ALL_PACKAGES` — publishing on Play would require special approval. There
is no such restriction for private (sideload) installation.

## Privacy

**The app has no internet access, so it cannot leak or misuse your sensitive
data.** It does not declare the `INTERNET` permission, which means the operating
system blocks any network connection — the app is technically incapable of
sending call and SMS data anywhere.

- All processing happens **locally on the device**; nothing is uploaded to any
  server and there is no analytics or tracking.
- Data leaves the device **only when you explicitly export it** and choose a
  destination yourself in the system share sheet (see [Data export](#data-export)).
- The optional "Usage access" permission is broader than the rest (it can expose
  app-usage statistics), and `QUERY_ALL_PACKAGES` lets the app see the list of
  installed apps (used only to show app names and icons in the per-app data
  breakdown). Since the app
  has no internet, nothing read through them can leave the device either.

## Technical details

- Package / applicationId: `cz.jirnec.callandsmsstats`
- Language: Java 17
- minSdk 29 (Android 10), targetSdk / compileSdk 35
- Android Gradle Plugin 8.6.0, Gradle 8.9 via the included Gradle wrapper
- Edge-to-edge (Android 15+) handled via window insets
- Default language **English**; Czech is shown on devices with a Czech locale
  (`values/` = EN, `values-cs/` = CS). Month names and formats follow the device
  language.
- Modern look with sharp corners (Material 3, shape appearance 0 dp, outlined
  cards)
- Mobile data read via `NetworkStatsManager` (device totals). It is loaded lazily
  only for the periods currently on screen, so switching the period stays fast.
  Historical network stats have limited retention, so older periods may show 0.

## Building without Android Studio (CLI / VSCode)

You only need JDK 17 + Android SDK command-line tools; Gradle itself is
downloaded by the included wrapper (`gradlew` / `gradlew.bat`). Before building,
`java` (JDK 17) must be available and the Android SDK path must be set — either
via the `ANDROID_HOME` environment variable or a `local.properties` file in the
project root:

```
sdk.dir=C:/Users/<name>/AppData/Local/Android/Sdk
```

Required SDK packages:

```
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
```

Debug build and install onto a connected phone (USB debugging enabled):

```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### VSCode

The project includes `.vscode/tasks.json` with tasks (Ctrl+Shift+P → **Run Task**):

- **Android: Build (assembleDebug)** — also on Ctrl+Shift+B
- **Android: Build Release (assembleRelease)**
- **Android: Install APK**
- **Android: Launch app**
- **Android: Build + Install + Launch**
- **Android: Devices (adb)**

Running on a **physical phone** is recommended (an emulator has no real calls or SMS).

## Release build and signing

The release APK is signed with your own key. The credentials are read from a
`keystore.properties` file in the project root (**not committed to git**):

```
storeFile=release.jks
storePassword=…
keyAlias=callandsmsstats
keyPassword=…
```

Generate the key (once) and build:

```
keytool -genkeypair -v -keystore release.jks -alias callandsmsstats \
  -keyalg RSA -keysize 2048 -validity 10000

./gradlew assembleRelease
```

Signed APK: `app/build/outputs/apk/release/app-release.apk`.

> ⚠️ Back up `release.jks` and its password carefully. Every future update must
> be signed with the **same key**, otherwise devices will refuse to install it
> over the existing version. Neither the key nor `keystore.properties` are
> committed to git (they are in `.gitignore`).

## Distribution

Releases are published on **GitHub Releases** of the `necik/CallAndSMSStats`
repository. The APK is downloaded and installed manually (requires allowing
installation from unknown sources).

## License

This project is licensed under the **GNU General Public License v3.0** — see the
[LICENSE](LICENSE) file.

Copyright (C) 2026 Jiří Nečas

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU GPL v3 as published by the Free Software Foundation. This
program is distributed WITHOUT ANY WARRANTY. See the license text for details.
