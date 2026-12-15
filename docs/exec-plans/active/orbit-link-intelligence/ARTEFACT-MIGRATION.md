# Orbit Artefact main migration — 2026-12-15

Source baseline: Orbit 662d11b, tested on Poco in Brave fullscreen and adaptive. Official DS version 0.1.0-artefact.13, source 065d848e, original publication 097158f and run 49580875975. Library and Gradle root trees are identical at promotion and at main 4c201a9. No new branch. Preserve all behavior and signing.

- [x] Candidate: migrate app UI to published theme/stage/components, Dock palette and Maven provenance checker.
- [x] VM: 22 Python infrastructure tests passed and NOUS Guard passed at f99e2a9; authenticated paired Maven sync passed in run 49608270601.
- [ ] Full Android build, unit/lint and APK signature verification for current candidate.
- [ ] Instrumentation and physical visual regression (light/dark, Chrome/Brave, QR, Back, task isolation, rule editor/chooser, accessibility).
- [ ] Follow-up: assess component gaps/disabled states and performance before visual approval. No unsupported cross-window refraction.

## Identity recovery candidate

Owner rejected default Artefact appearance on 57.1. Recovered actual palette/type/shape roles from historical pinned source; product-local overrides of all three theme color layers, explicit control/overlay colors, solid content panels, Dock tokens. Shared optical engine and immutable .13 retained. New JVM contrast assertions for text/selection. Pending CI, real light/dark screenshots, device regression and owner review. Shared .13 parameter gaps (internal type and some shapes) recorded in docs/DESIGN.md.

- 58.1 (8f6eff8): full build, JVM tests/lint, signature and publication passed (49615087578); installed on Poco and dark home captured, original browser preference retained. Instrumentation API31/35 each 7/9 passed; 2 LinkSheetDeviceTest cases could not observe the Compose sheet semantics (49615085910). Do not claim device suite success.
- DS .14 published and catalogue built successfully; manual pin and consumer appearance provider added. Final Orbit full CI, light/dark and contextual validation pending.

- System bars: candidate requests secondary toolbar/navigation/divider matching the Dock in both schemes; full and partial Brave/Chrome physical validation pending. Official partial-tab limitations mean a remaining transparent strip is provider-owned, not an established fix. No new permissions or presentation changes.

- Native chrome refinement: approved toolbar palette, 16dp corner request, close icon, conditional share suppression, four custom menu entries, Browser 1.9.0 native toolbar handoff suppression request. No change to default role, routing, storage or signing. Provider overflow visibility, system navigation gap and physical preview remain to validate. Existing full-browser handoff targets the selected package explicitly.

## Physical feedback — 2026-12-15

Build 62.1 (0ef776c, APK run 49621973983 successful; instrumentation run 49621972499 failed) was confirmed installed on Poco X8 Pro. Owner screenshot shows themed upper toolbar and Dock, but content from the underlying app remains visible below the Dock in Brave partial Custom Tabs. The request for opaque navigation color did not resolve this case. Chromium explicitly positions the partial bottom sheet above the navigation region: https://developer.chrome.com/docs/android/custom-tabs/guide-partial-custom-tabs . Keep adaptive presentation unchanged; full mode is an alternative to validate, not a confirmed fix. No overlay permission, extra padding, host revival or default-mode change authorized. Track as provider limitation until a supported solution is verified.

- Owner approved adaptive content-scroll expansion. Candidate persists opt-out, carries it through backup/restore, sends Chromium boolean extra only for adaptive launches and adds intent/DataStore/backup tests. Build and physical behavior pending; not a fix for the provider-owned system navigation gap.

- Run 49676439653: 25/26 JVM tests passed; new test failed at RuleStorage.encode because Android JSONObject.put is not mocked (verified XML report). Runs 49676438422 API31/35 each 11/13 passed; two pre-existing LinkSheetDeviceTest failures. Separate persistence JVM test from actual restore instrumentation with isolated DataStore, full backup round trip and both toggle values. No production behavior change, no test suppression. Retry full build and instrumentation; physical expansion still pending.
