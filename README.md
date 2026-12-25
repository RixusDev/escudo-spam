# Escudo Spam

**English** | [Português (BR)](README.pt-BR.md)

A lightweight (~53 KB), 100% offline, open-source call spam blocker for Android (API 29+), built on Android's official `CallScreeningService` API with zero external dependencies and zero requested permissions.

<p align="center">
  <img src="docs/preview-en-1.png" alt="Escudo Spam v1.4 — Shield tab" width="260" />
  &nbsp;&nbsp;
  <img src="docs/preview-en-2.png" alt="Escudo Spam v1.4 — Rules tab" width="260" />
</p>
<p align="center">
  <img src="docs/preview-en-3.png" alt="Escudo Spam v1.4 — Lists tab" width="260" />
  &nbsp;&nbsp;
  <img src="docs/preview-en-4.png" alt="Escudo Spam v1.4 — Test simulator tab" width="260" />
</p>

## Transparency & Development Note

This project was created with **AI assistance** to solve a real personal annoyance (daily telemarketing calls without wanting to grant contacts or internet access to closed-source caller ID apps).

Because of that, the codebase is intentionally kept **minimal and easy to audit**:
- Only **6 pure Java source files** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`)
- **No third-party libraries**, no Gradle wrapper bloat, no analytics, and no trackers
- **0 permissions** in `AndroidManifest.xml` — the Android OS itself enforces that the app cannot access the network or your contacts

Code reviews, bug reports, and pull requests are very welcome.

## Download (Prebuilt APK)

<p align="center">
  <a href="https://apps.obtainium.imranr.dev/redirect.html?r=obtainium://add/https://github.com/RixusDev/escudo-spam">
    <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="48" />
  </a>
</p>

**Recommended for automatic updates:** install [Obtainium](https://github.com/ImranR98/Obtainium), tap the badge above on your phone (or choose **Add App** in Obtainium and paste `https://github.com/RixusDev/escudo-spam`). Obtainium tracks this repository's releases and offers each new signed APK as an update, so Escudo Spam itself stays 100% offline with 0 permissions.

Or download manually:

Download the signed APK directly from [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Download `escudo-spam.apk` from the latest release (SHA-256 checksum is included in the release notes).
2. Install it on your Android device (Android 10+ / API 29+).
3. Open **Escudo Spam** and tap **Set as Default Call Blocker** (or **Ativar como Bloqueador Padrão** in Portuguese) to set it as the default Call Screening app.

> **Tested on:** Samsung Galaxy S23 FE (Android 16 / One UI). Should work on any Android 10+ (API 29+) device, though OEM spam filters and battery policies vary.
>
> **Languages & Regions:** Automatic **English** and **Portuguese (BR)** UI based on your Android system language. Works internationally — supports global prefixes/country codes (e.g. `1800`, `44`, `351`), 3-digit US/Canada area codes (`+1 NXX...`), 2-digit Brazilian area codes (DDDs, `+55`, carrier codes `0XX`), and suffix-based blacklist/whitelist matching. On Brazilian devices (`BR`), `0303` is pre-filled as a safe default; in other regions the prefix field starts empty.

### Updating

Because **Escudo Spam** is 100% offline, it does not check for updates on its own. To update without losing your saved rules, lists, or counters, download the new `escudo-spam.apk` from [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest) and install it **over the existing app without uninstalling**. If you added the app through Obtainium (badge above), it will offer the update automatically and install it over the existing app, keeping your rules.

### Uninstall

Uninstall normally from Android Settings (or run `adb uninstall com.rixus.spamblocker`). Android automatically reverts the default Caller ID & Spam role and removes all local app data.

## Privacy & Security

- **Zero permissions requested:** does not declare `INTERNET`, `READ_CONTACTS`, or location permissions.
- **100% offline:** all rules and blocked-call history stay locally in `SharedPreferences` (`MODE_PRIVATE`).
- **Hardened manifest:** `android:allowBackup="false"` and `android:debuggable="false"`.
- **Protected service:** `SpamCallScreeningService` requires `android.permission.BIND_SCREENING_SERVICE` (only the Android Telecom system service can bind to it).

## How Android Call Screening Works (Important Notes)

To make sure **Escudo Spam** works as expected and to avoid confusion with empty counters/history, keep these Android system behaviors in mind:

- **Default Call Screening app required:** after installing, open the app and tap **Ativar como Bloqueador Padrão** so Android routes incoming calls to `SpamCallScreeningService`.
- **Built-in / OEM blocking runs first:** if a number is already blocked by your Phone app's native blocklist or manufacturer spam filter (such as Samsung Smart Call / Auto Reject), Android rejects the call *before* invoking Escudo Spam — so it won't show up in Escudo Spam's counter or history.
- **Saved contacts are never screened:** by modern Android privacy design, incoming calls from numbers saved in your contacts are not passed to third-party `CallScreeningService` apps. Only numbers outside your contacts are screened.
- **Battery optimization:** on devices with aggressive background restrictions (e.g., Samsung One UI *Deep Sleep*, Xiaomi, etc.), set **Settings → Apps → Escudo Spam → Battery → Unrestricted** so the service always responds within Android's 5-second screening window.

## Features

- **Organized 4-tab interface:** dedicated tabs for **Shield** (status, daily/total counters, and compact recent history that expands to full history on tap), **Rules** (interactive toggleable chips for recommended prefixes & area codes plus custom add/remove), **Lists** (chip-based Blacklist & Whitelist), and **Test** (dedicated simulator with 1-tap sample numbers).
- **Protection Summary:** daily blocked-call counter (resets automatically at midnight), all-time total, and timestamp of the last screened incoming call.
- **Configurable spam prefixes:** blocks any prefix or country code worldwide (e.g. `1800`, `44`, `0303`, or call-center ranges like `114000`), automatically normalizing `+1` (US/CA) and `+55` / carrier codes `0XX` (Brazil).
- **Blocked area codes:** supports both **3-digit US/Canada area codes** (e.g. `415`, `800`) and **2-digit Brazilian DDDs** (e.g. `11`, `21`).
- **Block all non-contacts (optional, 0 permissions):** blocks every unknown caller without requesting `READ_CONTACTS` — on modern Android versions, saved contacts are not routed to third-party `CallScreeningService` apps, so saved contacts ring normally.
- **Allow repeat caller (optional, 3 min):** when blocking non-contacts, allows the 2nd call from the same number within 3 minutes so deliveries or urgent calls can get through (explicit Blacklist entries remain blocked).
- **Private / hidden callers:** optional toggle to reject calls without caller ID.
- **Blacklist & Whitelist:** whitelist always takes priority.
- **Silent blocking:** rejects calls without ringing or missed-call notifications (with an option to hide them from the system call log).
- **Built-in rule tester:** simulate any phone number directly in the app to verify your rules.

## FAQ

### 1. How do I test my blocking rules safely?
Use the **Test Number** card directly in the app. Enter any phone number (e.g., `03031234567`) and tap **Test now** to simulate whether it would be blocked or permitted under your current rules without needing to make actual test calls.

### 2. What happens if a number is in both the whitelist and blacklist?
**The whitelist always takes priority.** If a number or prefix is added to your whitelist, Escudo Spam will always permit the call, even if it matches blacklist rules, blocked area codes (DDDs), or spam prefixes.

### 3. How do I change the default Call Screening app back or uninstall Escudo Spam?
- **To change the default app:** Go to Android **Settings > Apps > Default apps > Caller ID & spam app** (or Call screening app) and select another app or Phone.
- **To uninstall:** You can uninstall Escudo Spam normally from your device's home screen or Android **Settings > Apps > Escudo Spam > Uninstall**. Android will automatically restore the default system call screener.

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

> **Signing key note:** If you build from source using your own generated keystore, Android will not allow installing that APK over the official Release APK because the signing keys differ. You will need to uninstall the Release build first (which clears saved rules and history).

### Install via ADB

```bash
adb install -r build/escudo-spam.apk
```

## License

Distributed under the [MIT License](LICENSE).
