# Escudo Spam

**🇺🇸 English** | [🇧🇷 Português (BR)](README.pt-BR.md) | [🇪🇸 Español](README.es.md)

A lightweight (~77 KB), 100% offline, open-source call spam blocker for Android (API 29+), built on Android's official `CallScreeningService` API with zero external dependencies and **zero requested permissions**.

---

## Screenshots (v1.5)

| Shield & 7-Day Summary | Rules, Simulator & Backup |
| :---: | :---: |
| <img src="docs/preview-en-1.png" alt="Escudo Spam v1.5 — Shield tab" width="260" /> | <img src="docs/preview-en-2.png" alt="Escudo Spam v1.5 — Rules tab" width="260" /> |

| Lists & Blocked Numbers | Settings, Theme & Languages |
| :---: | :---: |
| <img src="docs/preview-en-3.png" alt="Escudo Spam v1.5 — Lists tab" width="260" /> | <img src="docs/preview-en-4.png" alt="Escudo Spam v1.5 — Settings tab" width="260" /> |

---

## Transparency & Development Note

This project was created with **AI assistance** to solve a real personal annoyance (daily telemarketing calls without wanting to grant contacts or internet access to closed-source caller ID apps).

Because of that, the codebase is intentionally kept **minimal and easy to audit**:
- Only **6 pure Java source files** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`)
- **No third-party libraries**, no Gradle wrapper bloat, no analytics, and no trackers
- **0 permissions** in `AndroidManifest.xml` — the Android OS itself enforces that the app cannot access the network or your contacts

Code reviews, bug reports, and pull requests are very welcome.

## Download (Prebuilt APK)

Download the signed APK directly from [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Download `escudo-spam.apk` from the latest release (SHA-256 checksum is included in the release notes).
2. Install it on your Android device (Android 10+ / API 29+).
3. Open **Escudo Spam** and tap **Set as Default Call Blocker** to set it as the default Call Screening app.

> **Tested on:** Samsung Galaxy S23 FE (Android 16 / One UI). Should work on any Android 10+ (API 29+) device, though OEM spam filters and battery policies vary. Have another device? Share your result in [Issue #14](https://github.com/RixusDev/escudo-spam/issues/14).
>
> **Languages & Regions:** Built-in **English**, **Portuguese (BR)**, and **Spanish** UI (follows Android or can be switched directly inside **Settings** with 1 tap). Works internationally — supports global prefixes/country codes (e.g. `1800`, `44`, `351`), 3-digit US/Canada area codes (`+1 NXX...`), 2-digit Brazilian area codes (DDDs, `+55`, carrier codes `0XX`), and suffix-based blacklist/whitelist matching. On Brazilian devices (`BR`), `0303` is pre-filled as a safe default; in other regions the prefix field starts empty.

### Updating

Because **Escudo Spam** is 100% offline, it does not check for updates on its own. To update without losing your saved rules, lists, or counters, download the new `escudo-spam.apk` from [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest) and install it **over the existing app without uninstalling** (you can also export a JSON backup first).

#### Automatic updates via Obtainium (keeps 0 permissions)

[![Get it on Obtainium](https://img.shields.io/badge/Get_it_on-Obtainium-6A1B9A?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam)

1. Install [Obtainium](https://github.com/ImranR98/Obtainium).
2. Tap the badge above (or tap **Add App** and paste `https://github.com/RixusDev/escudo-spam`).
3. Obtainium will notify you whenever a new Release is published and update the APK in 1 tap while keeping **Escudo Spam** 100% offline.

### Uninstall

Use **Settings → Data & Cleanup → Uninstall & wipe all data** inside the app to securely wipe all local rules, lists, history, cache, and temp files before opening Android's App Info screen to finish uninstalling (requires 0 extra permissions) — or uninstall normally from Android Settings (`adb uninstall com.rixus.spamblocker`).

## Privacy & Security

- **Zero permissions requested:** does not declare `INTERNET`, `READ_CONTACTS`, storage, or location permissions.
- **100% offline:** all rules, lists, and blocked-call history stay locally in `SharedPreferences` (`MODE_PRIVATE`). JSON backup export/import uses Android's native Storage Access Framework (0 permissions).
- **Hardened manifest:** `android:allowBackup="false"` and `android:debuggable="false"`.
- **Protected service:** `SpamCallScreeningService` requires `android.permission.BIND_SCREENING_SERVICE` (only the Android Telecom system service can bind to it).

## How Android Call Screening Works (Important Notes)

- **Default Call Screening app required:** after installing, open the app and tap **Set as Default Call Blocker** so Android routes incoming calls to `SpamCallScreeningService`.
- **Built-in / OEM blocking runs first:** if a number is already blocked by your Phone app's native blocklist or manufacturer spam filter (such as Samsung Smart Call / Auto Reject), Android rejects the call *before* invoking Escudo Spam — so it won't show up in Escudo Spam's counter or history.
- **Saved contacts are never screened:** by modern Android privacy design, incoming calls from numbers saved in your contacts are not passed to third-party `CallScreeningService` apps. Only numbers outside your contacts are screened.
- **Battery optimization:** on devices with aggressive background restrictions (e.g., Samsung One UI *Deep Sleep*, Xiaomi, etc.), set **Settings → Apps → Escudo Spam → Battery → Unrestricted** so the service always responds within Android's 5-second screening window.

## Features

- **Organized 4-tab interface:**
  - **Shield:** system status, master toggle, **Today / 7 days / Total** blocked counters, and compact recent history that expands to full history on tap.
  - **Rules:** interactive toggleable chips for recommended prefixes & area codes, silent/call-log options, built-in **Rule Simulator**, and quick **Export/Import (JSON)** backup buttons.
  - **Lists:** chip-based **Blacklist** & **Whitelist** plus a dedicated **Blocked Numbers** list with 1-tap **Allow** (whitelist) and **Clear** actions.
  - **Settings:** **Behavior** (block non-contacts, repeat caller 3 min, private/hidden callers, **Work hours exception**), **Data & Cleanup** (JSON export/import, separate buttons to clear temp files, cache, or both, clear history, reset defaults, and **Uninstall & wipe all data**), **Appearance & Language** (System/Dark/Light theme + 1-tap flag selector for `PT` / `EN` / `ES`), and **About** (version, GitHub, Obtainium, MIT license, AI disclosure).
- **Configurable spam prefixes & area codes:** blocks any prefix or country code worldwide (`0303`, `1800`, `44`, `114000`), 3-digit US/Canada area codes (`+1 NXX...`), and 2-digit Brazilian DDDs (`+55`, carrier codes `0XX`).
- **Block all non-contacts (optional, 0 permissions):** blocks unknown callers without `READ_CONTACTS`, with optional **3-minute repeat caller exception** and **Work hours exception** (pauses non-contact blocking during your chosen schedule while keeping Blacklist active).

## FAQ

### 1. How do I test my blocking rules safely?
Open the **Rules** tab and use the **Rule Simulator** card. Enter any phone number (e.g., `03031234567`) or tap a 1-tap sample chip and press **Test now** to see whether it would be blocked or allowed without making real calls.

### 2. What happens if a number is in both the whitelist and blacklist?
**The whitelist always takes priority.** If a number is in your whitelist, Escudo Spam will always permit the call, even if it matches blacklist rules, blocked area codes, or spam prefixes.

### 3. How do I back up my rules before switching phones?
Go to **Rules** (or **Settings → Data & Cleanup**) and tap **Export rules & lists (JSON)** to save a backup file anywhere on your phone or cloud drive via Android's native file picker (0 permissions). On the new phone, tap **Import rules & lists (JSON)**.

## Building from Source

The app compiles directly with OpenJDK 17 and the Android SDK (`platforms;android-35` and `build-tools;35.0.0`), without Gradle:

```bash
KEYSTORE_PASS="choose-a-password" JAVA_HOME=/path/to/jdk17 ANDROID_SDK_ROOT=/path/to/android-sdk ./build.sh
```

To run the pure-Java unit tests without needing the Android SDK:

```bash
javac --release 11 -d build/test-classes src/com/rixus/spamblocker/SpamRulesEngine.java tests/SpamRulesEngineTest.java
java -cp build/test-classes com.rixus.spamblocker.SpamRulesEngineTest
```

The script outputs a signed APK at `build/escudo-spam.apk` (generating a local `escudo-spam.keystore` ignored by Git).

> **Signing key note:** If you build from source using your own generated keystore, Android will not allow installing that APK over the official Release APK because the signing keys differ. You will need to export your rules, uninstall the Release build first, install your build, and import your rules back.

### Install via ADB

```bash
adb install -r build/escudo-spam.apk
```

## License

Distributed under the [MIT License](LICENSE).
