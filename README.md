> **Orbit Lab — experimental branch.** Installs alongside Orbit as `com.nous.customtabs.lab` with independent settings. This branch does not publish production releases. Use the Compare modes card to test full, adaptive, hosted and chooser flows against the same link. Host requests a partial Custom Tab over its own Activity, not true embedding. The host only knows the initial processed link. See [experiment plan and manual validation](docs/exec-plans/active/orbit-host-experiment/PLAN.md).

# Orbit by NOUS

[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-12%2B-green.svg)](https://www.android.com/)
[![Build](https://github.com/felipeolimadev/Orbit-by-NOUS/actions/workflows/android-apk.yml/badge.svg)](https://github.com/felipeolimadev/Orbit-by-NOUS/actions/workflows/android-apk.yml)

**Explore the web without leaving your flow.**

Orbit is a lightweight Android link manager. Make it your default browser to route HTTP and HTTPS links to a compatible browser's Custom Tabs, open selected sites in native apps, or choose a destination each time. Orbit does not implement a WebView or a browser engine.

## Download

Get a signed development APK from [GitHub Releases](https://github.com/felipeolimadev/Orbit-by-NOUS/releases). CI prereleases are not stable releases. Check the build profile and provenance before installing. A previous APK signed with a different certificate cannot be updated in place; export your settings before migrating when possible.

## Features

- Default-browser proxy with explicit package routing and browser selection.
- Full-screen Custom Tabs or Adaptive window (bottom on narrow screens, side on supported wide screens). Browser support varies; the browser may ignore optional requests.
- My sites: paste a link, choose a browser/presentation, or opt into a specific native app; advanced scope, priority and conflict controls.
- Ask every time: choose a compatible destination and presentation before opening.
- Local tracking-parameter cleaning, preserving sensitive and ambiguous URLs.
- Optional browser warmup and bounded Custom Tabs sessions; no speculative URL transmission.
- Orbit Actions and Dock: one opt-in switch requests a custom menu and bottom toolbar (Copy, Share, Folio or Browser, More). Browser support varies; share the current page to Orbit as a fallback.
- Contextual link options (Dock More or Android sharing, not a separate Home shortcut): inspect a pasted/shared HTTP(S) URL, copy/share cleaned URL, choose a destination, personalize the site, send to Folio or generate a QR code offline.
- Guided setup and simple browser selection. Optional-feature diagnostics are deferred.
- Eleven popular-site presets with known domain aliases and installed native-app discovery. No rules activated without saving.
- Versioned JSON backup and restore through Android's system file picker, with validation and explicit replacement confirmation.
- NOUS Design System, English and Brazilian Portuguese interface, build identity and dependency provenance.

Native apps appear only when Android exposes a site-specific HTTP(S) handler. Availability may vary by domain, path, app link verification and package visibility. Orbit never automatically chooses an unrelated native app. Legacy full-browser preferences migrate to full-screen Custom Tabs. Smart Download Handoff detects likely direct downloads locally (auto/ask/off), preserving the original URL and opening the selected full browser only for this exception. Manual Open in browser is available in Link options. No download monitoring inside Custom Tabs. LinkSheet is excluded to avoid known link-router loops.

## Getting started

1. Install the APK.
2. Set Orbit as your default browser using its system role prompt.
3. Select a compatible browser and your preferred presentation.
4. Test a sample link.
5. Optionally personalize sites or enable Orbit Actions.

Other apps that handle links internally or through verified Android App Links may bypass Orbit. Custom Tabs and minimized tabs belong to the browser; Orbit cannot force a particular layout or browser-specific feature.

## Build and requirements

- Android 12+ (API 31), target API 35, compile SDK 37.
- JDK 21 and the Android SDK.
- Gradle wrapper; Kotlin and Compose, shared published NOUS Design System.
- The exact dependency version and source commit are in `gradle/nous-design-system.lock.json`. Authenticated GitHub Packages access is required for local builds. Follow [CI documentation](docs/CI.md); do not use a local composite or stale dependency.

```bash
python3 tools/sync_design_system.py --write
# Review and commit the synchronized dependency lock before compiling.
bash gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --refresh-dependencies
```

GitHub Actions uses the shared NOUS build infrastructure, an authenticated package and signing workflow, and immutable APK verification. The full profile compiles instrumentation tests but does not execute them. Physical browser/device testing remains separate.

## Privacy

Orbit has no INTERNET permission, runtime permissions, analytics, account or server. It does not maintain a browsing history. URLs are processed locally and sent to a selected browser/app only to perform the requested action. The exported settings file contains site rules and configuration (which may reveal sites you use); keep it private. QR codes encode the link locally. Folio is optional and receives the selected link via explicit Android sharing. The QR encoder is [ZXing Core](https://github.com/zxing/zxing), Apache-2.0.

## Roadmap

See [Link Intelligence and ecosystem plan](docs/exec-plans/active/orbit-link-intelligence/PLAN.md) and [Custom Tabs bottom toolbar design](docs/exec-plans/active/orbit-link-intelligence/BOTTOM-TOOLBAR.md). Device compatibility, performance, accessibility, release readiness and visual review remain separate validation gates.

## License

[Apache License 2.0](LICENSE).
