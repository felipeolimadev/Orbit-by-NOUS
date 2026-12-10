# Orbit Link Intelligence and Ecosystem

## Implemented candidate
- Explicit native-app and full-browser routing; existing adaptive and full-screen Custom Tabs retained. Revalidate target immediately before launch. Native targets require explicit per-site selection; fallback to configured compatible browser only when allowed, otherwise chooser. Browser package visibility limits results.
- Link tools via launcher UI and ACTION_SEND text/plain, no automatic dispatch. Current link remains in memory, offline QR with pinned ZXing Core 3.5.3, inspect/copy/share/choose/personalize.
- Folio explicit package ACTION_SEND integration using confirmed app ID and declared share filter. User completes saving in Folio. Existing menu gets a Folio item only if available.
- Versioned bounded JSON settings backup, system document picker, validate entire payload, atomic restore after explicit confirmation, recover unreadable rule payload without clearing unrelated preferences.
- Guided setup card for unconfigured users, diagnostics with optional feature status honestly unknown, manual sample link and local dispatch timing. Existing home/navigation remains.
- Brazilian Portuguese resources, README refresh, new APK identity markers and tests. No extra manifest permissions.

## Required verification / next tasks
1. Run full CI, confirm exact source + DS lock, unified certificate and release evidence. Instrumentation APK compilation is not instrumentation execution.
2. Execute device tests on API 31/33/current and Poco; test browsers with and without optional features, native verified/unverified App Links, package uninstall/update, chooser cancellation, rapid links, role reset, process death and rotation.
3. Security review: exported SEND entry validates bounded HTTP(S), no auto dispatch; explicit package validation, self-loop prevention, malformed/duplicate backup and rule tests; verify merged manifest and no URL logs/history. Test source app and browser behavior for link routing.
4. Measure cold/warm dispatch median/p95 and RAM after repeated launches, document methodology and device/browser versions. Diagnostics exposes one in-memory timing, not benchmark results or page-load time. Optimize only after measurements.
5. Accessibility/visual review: TalkBack, 200% font, RTL, keyboard/insets, light/dark, screenshots. Add visual regression workflow after owner approves baselines.
6. Evaluate APK size breakdown and R8/shrinking separately; preserve signing/metadata checks and test new features before changing build settings. Investigate newer AndroidX Browser with official changelog and actual provider compatibility, not blindly upgrade.
7. Validate Folio handoff and backup round-trip on physical device. Further localization beyond EN/PT-BR based on demand.
8. Expand toolbar only after design approval; see BOTTOM-TOOLBAR.md. Stable release remains explicit owner approval.

Do not claim any device, independent security, performance or visual tests passed without results. Do not change shared signing or public release policy. No stable release in this candidate.

The separate Orbit device validation workflow executes instrumentation on API 31 and 35 using hosted runners; manual dispatch or `[device]` marker on a main push only. It does not publish a release, and its results are independent from the FULL build. Third-party emulator action is pinned by commit; signing/package credentials are cleared before emulator execution. The AndroidX Browser official release notes list 1.10.0 as a newer stable version; retain 1.8.0 in this candidate to isolate the routing changes and evaluate the upgrade separately against the device matrix. https://developer.android.com/jetpack/androidx/releases/browser

## Build 30 follow-up

Build 30 compiled but lint rejected `LocalContext.current.resources.configuration` in BrowserDiagnostics. Use observable `LocalConfiguration.current` rather than suppressing the Compose lint. Both device jobs compiled test APKs but stopped at the KVM accessibility check on ubuntu-26.04 (ubuntu-latest). Pin device-only jobs to ubuntu-24.04, load KVM modules if necessary, wait for udev and check access; if unavailable try software emulation with a bounded boot timeout. Neither previous job reached instrumentation. Do not mark device validation successful without actual test execution and passing results. Normal APK build and signing infrastructure unchanged.
