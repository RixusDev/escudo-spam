# Changelog

All notable changes to **Escudo Spam** are documented here.

## [v1.6] - 2026-12-28
- **In-app GitHub Updater:** optional automatic check every 24h via `ETag` (`304 Not Modified`), changelog dialog, in-app APK download with **automatic SHA-256 integrity verification** (`UpdateChecker` + zero-dependency `ApkUpdateProvider`), unknown-sources permission guide, browser fallback, and automatic stale APK cleanup. *(Adds `INTERNET` and `REQUEST_INSTALL_PACKAGES` strictly for GitHub Releases; call screening remains 100% offline.)*
- **Visual upgrade:** vector icons in the bottom navigation bar, header status pill (`Active`/`Paused`/`Off`), interactive **7-day bar chart** (tap any bar for daily count), **Top block reasons** horizontal bars, and item counters in card titles.
- **Temporary pause:** 1-tap `Pause 30 min` / `Pause 1 hour` with automatic resume on the Shield tab.
- **Work hours weekdays & timeline:** Mon–Sun selectable chips (default Mon–Fri) plus a visual 24-hour timeline bar.
- **Silence-only mode:** option to silence spam calls without rejecting immediately.
- **Wildcard (`*`) rules:** supported in spam prefixes, Blacklist, and Whitelist (e.g., `11999*`, `*4004*`).
- **UX improvements:** real-time search in Lists and Full History, **Allow / Block / Copy** buttons on blocked numbers, normalized number display in the Rule Simulator, and regional prefix suggestions (`BR`, `US`, `UK`, `ES`, `MX`).
- **Tests:** expanded `SpamRulesEngineTest` to **76 passing tests**.

## [v1.5] - 2026-12-25
- Added full **Spanish (ES)** localization (`res/values-es/strings.xml`, `README.es.md`, Fastlane `es-ES`).
- Added **7-day blocked counter** (`Today` / `7 days` / `Total`).
- Reorganized tabs: moved **Rule Simulator** and **Export/Import (JSON)** to Rules, added **Blocked Numbers** card to Lists, and created the new **Settings** tab (Behavior + Work hours exception, Data & Cleanup with JSON backup / 3 cleanup buttons / safe Uninstall & wipe, System/Dark/Light themes, and flag language selector).

## [v1.4.1] - 2026-12-24
- Fixed Samsung dark-theme switch tint (`setThumbTintList(null)` / `setTrackTintList(null)`).
- Added Fastlane metadata for Obtainium/F-Droid compatibility and automatic pruning of expired repeat-caller entries on app open.

## [v1.4] - 2026-12-24
- Rebuilt UI into 4 organized tabs with interactive chips, high-contrast theme, adaptive launcher icon, Block all non-contacts (0 permissions), and 3-minute repeat caller exception.

## [v1.31] - 2026-12-24
- Added international phone normalization (US/Canada 3-digit area codes, global prefixes, suffix matching) and English UI localization.

## [v1.2] - 2026-12-24
- Added GitHub Actions CI (`SpamRulesEngineTest` + APK build), separated pure-Java `SpamRulesEngine`, and required `KEYSTORE_PASS` via environment variable.
