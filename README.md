# NOUS-Orbit

[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android-green.svg)](https://www.android.com/)
[![Language](https://img.shields.io/badge/language-Kotlin-7F52FF.svg)](https://kotlinlang.org/)

> **Note:** this repository is currently private while the app is under development.

---

# Orbit by NOUS

**Explore the web without leaving your flow.**

Orbit is an Android application designed to make web navigation seamless and unobtrusive. It intercepts incoming web links and opens them in Custom Tabs using the user's preferred compatible browser, providing a lightweight and integrated browsing experience without unnecessarily switching between applications.

Rather than disrupting your current activity, Orbit keeps the web within reach, allowing you to explore content while maintaining the context of what you were doing.

## Behind the name

The name **Orbit** is inspired by the way celestial bodies move around a central point while remaining connected to it. Similarly, Orbit keeps web content revolving around your current activity, rather than pulling you away from it.

The name embodies continuity, fluidity, freedom of movement, and the idea that technology should adapt to your workflow, not interrupt it.

## Part of the NOUS ecosystem

Derived from the ancient Greek word *νοῦς*, meaning mind, intellect, and understanding, NOUS is an ecosystem of thoughtfully designed applications that extend human capabilities through intuitive technology.

Within this ecosystem, Orbit represents **exploration** — the freedom to discover, navigate, and interact with information without losing your sense of context.

**Orbit — Stay in your flow.**

*NOUS — Extensions of the mind.*

---

## Features

- **Default-browser proxy via Custom Tabs** — Orbit registers itself as the system browser. When another app opens an `http://`/`https://` link, Orbit intercepts it and hands the URL to a Chrome Custom Tab in your chosen browser, instead of launching the full browser app.
- **Browser picker with Custom Tabs support badges** — choose which installed browser Orbit should use; browsers that implement the Custom Tabs service are clearly marked.
- **Custom Tab preferences** — fine-tune how links open:
  - color scheme (light / dark / browser default)
  - page title display
  - URL-bar auto-hide
  - share button
  - tracking-parameter stripping
- **Test Custom Tab** — a built-in action that opens a sample link in a Custom Tab so you can verify your configuration instantly.
- **Material You / Dynamic Color** — a Material 3 interface that follows your wallpaper-derived theme on Android 12+.
- **Zero-permission privacy design** — Orbit requests no runtime permissions and does not hold the `INTERNET` permission; it only delegates intents on your behalf.

## How it works

Orbit sits between apps and your browser as a transparent trampoline:

```mermaid
flowchart LR
    A[Other app] -- ACTION_VIEW http/https --> B[RedirectActivity<br/>invisible trampoline]
    B --> C[CustomTabsIntent.launchUrl]
    C --> D[Chosen browser<br/>Custom Tab]
```

1. Another app fires a standard `ACTION_VIEW` intent with a web link.
2. `RedirectActivity` receives it, immediately finishes itself (no UI, no state), and forwards the URL.
3. The URL is opened through `CustomTabsIntent` in the browser the user selected in Orbit's settings — never as a full browser launch.

## Requirements & build

- **Android 8.0 (API 26) or newer** — the app targets Android 15+ (API 35).
- **JDK 17+** and the **Android SDK** (installed via Android Studio or `sdkmanager`).

### Command line

```bash
# Linux / macOS
./gradlew assembleDebug

# Windows
gradlew assembleDebug
```

The debug APK is produced under `app/build/outputs/apk/debug/`.

### Android Studio

1. Clone the repository and open the project folder in Android Studio.
2. Let Gradle sync finish (first sync downloads dependencies).
3. Select a device or emulator and press **Run** (or build with **Build → Build APK(s)**).

## Privacy

- **No `INTERNET` permission** — Orbit never makes network requests; the OS delivers links to it and it delegates them onward.
- **No data collection** — no analytics, no tracking, no accounts, no telemetry.
- **Links are never read server-side** — there is no backend. Tracking parameters, when stripping is enabled, are removed **locally on your device** before the URL is passed to the browser; with the feature disabled, the link is forwarded untouched.

## License

Licensed under the [Apache License 2.0](LICENSE).
