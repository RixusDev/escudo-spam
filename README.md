# Escudo Spam

**🇺🇸 English** | [🇧🇷 Português (BR)](README.pt-BR.md) | [🇪🇸 Español](README.es.md)

[![Latest Release](https://img.shields.io/github/v/release/RixusDev/escudo-spam?style=flat-square&color=2563EB)](https://github.com/RixusDev/escudo-spam/releases/latest)
[![CI Build & Tests](https://img.shields.io/github/actions/workflow/status/RixusDev/escudo-spam/ci.yml?branch=main&style=flat-square&label=CI)](https://github.com/RixusDev/escudo-spam/actions)
[![Android 10+](https://img.shields.io/badge/Android-10%2B%20(API%2029%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/RixusDev/escudo-spam/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=flat-square)](LICENSE)

A lightweight (~110 KB), privacy-first, open-source call spam blocker for Android (API 29+), built on Android's official `CallScreeningService` API with **zero external dependencies**, **no contacts access**, and **100% offline call screening**.

---

## Screenshots (v1.6)

| Shield, Pause & 7-Day Charts | Rules, Wildcards & Simulator |
| :---: | :---: |
| <img src="docs/preview-en-1.png" alt="Escudo Spam v1.6 — Shield tab" width="260" /> | <img src="docs/preview-en-2.png" alt="Escudo Spam v1.6 — Rules tab" width="260" /> |

| Searchable Lists & Blocked Numbers | Settings, Weekdays & GitHub Updater |
| :---: | :---: |
| <img src="docs/preview-en-3.png" alt="Escudo Spam v1.6 — Lists tab" width="260" /> | <img src="docs/preview-en-4.png" alt="Escudo Spam v1.6 — Settings tab" width="260" /> |

---

## Transparency & Development Note

This project was created with **AI assistance** to solve a real personal annoyance (daily telemarketing calls without wanting to grant contacts access to closed-source caller ID apps).

Because of that, the codebase is intentionally kept **minimal and easy to audit**:
- Only **8 pure Java source files** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`, `UpdateChecker`, `ApkUpdateProvider`)
- **No third-party libraries**, no Gradle/AndroidX bloat, no analytics, and no trackers
- **Only 2 permissions** in `AndroidManifest.xml` (`INTERNET` and `REQUEST_INSTALL_PACKAGES`), used **strictly** to check and install official GitHub Releases with **SHA-256 integrity verification** — never `READ_CONTACTS`, storage, or location

Code reviews, bug reports, and pull requests are very welcome.

## Download (Prebuilt APK)

Download the signed APK directly from [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Download `escudo-spam.apk` from the latest release (both `escudo-spam.apk` and `escudo-spam.apk.sha256` are attached).
2. Install it on your Android device (Android 10+ / API 29+).
3. Open **Escudo Spam** and tap **Set as Default Call Blocker**.

> **Languages & Regions:** Built-in **English**, **Portuguese (BR)**, and **Spanish** UI (follows Android or can be switched in 1 tap inside **Settings** with flags). Works internationally — supports global prefixes/country codes (`0303`, `1800`, `+44`, `900`, `800`), `*` wildcards (`11999*`, `*4004*`), 3-digit US/Canada area codes (`+1 NXX...`), and 2-digit Brazilian DDDs (`+55`, carrier codes `0XX`).

### Updating

- **Built-in GitHub Updater (v1.6+):** Automatically checks `api.github.com/repos/RixusDev/escudo-spam/releases/latest` at most once every 24h using `ETag` (`304 Not Modified`). When a new release is out, a banner lets you view the changelog and download/install directly inside the app after **automatic SHA-256 verification** (with a browser fallback). You can disable auto-checks anytime in **Settings → About**.
- **Or via Obtainium:**

[![Get it on Obtainium](https://img.shields.io/badge/Get_it_on-Obtainium-6A1B9A?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam)

### Uninstall Safely

Use **Settings → Data & Cleanup → Uninstall & wipe all data** inside the app to wipe all local rules, lists, history, temp files, and cache before opening Android's App Info screen to finish uninstalling — or uninstall normally from Android Settings (`adb uninstall com.rixus.spamblocker`).

## Tested Compatibility

| Device | Android / OS | App Version | Status | Date |
| :--- | :--- | :---: | :---: | :---: |
| Samsung Galaxy S23 FE | Android 16 / One UI | v1.6 | Verified | 2026-12-28 |

Have a Xiaomi, Motorola, Pixel, or older Android 10–14 device? Share your result in [**Issue #14**](https://github.com/RixusDev/escudo-spam/issues/14) or open a [Compatibility Report](.github/ISSUE_TEMPLATE/compatibility.md).

## Privacy & Security

- **100% offline call screening:** incoming phone numbers, rules, lists, and history never leave your phone (`SharedPreferences`, `MODE_PRIVATE`).
- **No contacts, storage, or location permissions:** JSON backup export/import uses Android's native Storage Access Framework (0 permissions).
- **Auditable update channel:** `INTERNET` + `REQUEST_INSTALL_PACKAGES` are used solely for HTTPS requests to `RixusDev/escudo-spam` Releases with SHA-256 verification and automatic cache cleanup.
- **Hardened manifest:** `android:allowBackup="false"`, `android:debuggable="false"`, and `SpamCallScreeningService` requires `android.permission.BIND_SCREENING_SERVICE`.

## How Android Call Screening Works (Important Notes)

- **Default Call Screening app required:** open the app and tap **Set as Default Call Blocker** so Android routes incoming calls to `SpamCallScreeningService`.
- **Built-in / OEM blocking runs first:** if a number is already blocked by your Phone app's native blocklist or manufacturer spam filter (e.g., Samsung Smart Call), Android rejects it *before* invoking Escudo Spam.
- **Saved contacts are never screened:** by modern Android privacy design, calls from saved contacts are not routed to third-party `CallScreeningService` apps.
- **Battery optimization:** on devices with aggressive background limits (Samsung *Deep Sleep*, Xiaomi, etc.), set **Settings → Apps → Escudo Spam → Battery → Unrestricted**.

## Features

- **Modern 4-tab interface with vector icons & header status pill:**
  - **Shield:** status pill (`Active`/`Paused`/`Off`), **Temporary pause** (`30 min` / `1 hour` with auto-resume), **Today / 7 days / Total** counters, interactive **7-day bar chart** (tap any bar for daily count), **Top block reasons** horizontal bars, and expandable recent history.
  - **Rules:** recommended regional prefixes (`BR`, `US`, `UK`, `ES`, `MX`), **`*` wildcard support** (`11999*`, `*4004*`), area codes/DDDs, **Silence only** vs. reject immediately, **Rule Simulator** with normalized number display, and quick **Export/Import (JSON)**.
  - **Lists:** live **real-time search**, wildcard **Blacklist**, **Whitelist** (top priority), and **Blocked Numbers** with 1-tap **Allow**, **Block**, and **Copy**.
  - **Settings:** **Behavior** (block non-contacts, repeat caller 3 min, private/hidden, **Work hours exception** with **Mon–Sun weekday chips** + **24h timeline bar**), **Data & Cleanup** (JSON backup, 3 cleanup buttons for temp/cache/both, clear history, reset defaults, **Uninstall & wipe all data**), **Appearance & Language** (System/Dark/Light theme + flag selector `PT` / `EN` / `ES`), and **About & Updates** (GitHub auto-check toggle, manual check, Obtainium).

## FAQ

### 1. How do I test my blocking rules safely?
Open **Rules → Rule Simulator**, enter any number (e.g. `+55 015 11 4004-1234`) or tap a quick sample, and press **Test now** to see both the verdict and how the number was normalized.

### 2. What happens if a number is in both the Whitelist and Blacklist?
**The Whitelist always wins**, even against Blacklist wildcards, area codes, or non-contact blocking.

### 3. How do I back up my rules before switching phones?
Go to **Rules** (or **Settings → Data & Cleanup**) and tap **Export rules & lists (JSON)**. On the new phone, tap **Import rules & lists (JSON)**.

## Building from Source

Compiles directly with OpenJDK 17 and Android SDK (`platforms;android-35`, `build-tools;35.0.0`), without Gradle:

```bash
KEYSTORE_PASS="choose-a-password" JAVA_HOME=/path/to/jdk17 ANDROID_SDK_ROOT=/path/to/android-sdk ./build.sh
```

Run the pure-Java unit tests (**76 tests**, no Android SDK needed):

```bash
javac --release 11 -d build/test-classes src/com/rixus/spamblocker/SpamRulesEngine.java tests/SpamRulesEngineTest.java
java -cp build/test-classes com.rixus.spamblocker.SpamRulesEngineTest
```

See [CHANGELOG.md](CHANGELOG.md) for full release history.

## License

Distributed under the [MIT License](LICENSE).
