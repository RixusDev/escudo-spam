# Escudo Spam

**English** | [Português (BR)](README.pt-BR.md)

A lightweight (~25 KB), 100% offline, open-source call spam blocker for Android (API 29+), built on Android's official `CallScreeningService` API with zero external dependencies and zero requested permissions.

<p align="center">
  <img src="docs/preview.png" alt="Escudo Spam v1.2 UI preview" width="320" />
</p>

## Transparency & Development Note

This project was created with **AI assistance** to solve a real personal annoyance (daily telemarketing calls without wanting to grant contacts or internet access to closed-source caller ID apps).

Because of that, the codebase is intentionally kept **minimal and easy to audit**:
- Only **4 pure Java source files** (`MainActivity`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamPrefs`)
- **No third-party libraries**, no Gradle wrapper bloat, no analytics, and no trackers
- **0 permissions** in `AndroidManifest.xml` — the Android OS itself enforces that the app cannot access the network or your contacts

Code reviews, bug reports, and pull requests are very welcome.

## Download (Prebuilt APK)

Download the signed APK directly from [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Download `escudo-spam.apk` from the latest release (SHA-256 checksum is included in the release notes).
2. Install it on your Android device (Android 10+ / API 29+).
3. Open **Escudo Spam** and tap **Ativar como Bloqueador Padrão** to set it as the default Call Screening app.

## Privacy & Security

- **Zero permissions requested:** does not declare `INTERNET`, `READ_CONTACTS`, or location permissions.
- **100% offline:** all rules and blocked-call history stay locally in `SharedPreferences` (`MODE_PRIVATE`).
- **Hardened manifest:** `android:allowBackup="false"` and `android:debuggable="false"`.
- **Protected service:** `SpamCallScreeningService` requires `android.permission.BIND_SCREENING_SERVICE` (only the Android Telecom system service can bind to it).

## Features

- **Protection Summary:** daily blocked-call counter (resets automatically at midnight), all-time total, and timestamp of the last screened incoming call.
- **Configurable spam prefixes:** ships with a safe default (`0303`, Brazil's Anatel telemarketing prefix) and lets you add call-center blocks (e.g. `114000`, `113000`) with automatic Brazilian number normalization (`+55`, carrier codes `0XX`, etc.).
- **Blocked area codes (DDDs):** optional area-code blocking.
- **Private / hidden callers:** optional toggle to reject calls without caller ID.
- **Blacklist & Whitelist:** whitelist always takes priority.
- **Silent blocking:** rejects calls without ringing or missed-call notifications (with an option to hide them from the system call log).
- **Built-in rule tester:** simulate any phone number directly in the app to verify your rules.

## Building from Source

The app compiles directly with OpenJDK 17 and the Android SDK (`platforms;android-35` and `build-tools;35.0.0`), without Gradle:

```bash
JAVA_HOME=/path/to/jdk17 ANDROID_SDK_ROOT=/path/to/android-sdk ./build.sh
```

The script outputs a signed APK at `build/escudo-spam.apk` (generating a local `escudo-spam.keystore` ignored by Git).

### Install via ADB

```bash
adb install -r build/escudo-spam.apk
```

## License

Distributed under the [MIT License](LICENSE).
