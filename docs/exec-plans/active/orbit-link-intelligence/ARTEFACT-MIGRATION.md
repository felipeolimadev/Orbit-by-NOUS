# Orbit Artefact main migration — 2026-12-15

Source baseline: Orbit 662d11b, tested on Poco in Brave fullscreen and adaptive. Official DS version 0.1.0-artefact.13, source 065d848e, original publication 097158f and run 49580875975. Library and Gradle root trees are identical at promotion and at main 4c201a9. No new branch. Preserve all behavior and signing.

- [x] Candidate: migrate app UI to published theme/stage/components, Dock palette and Maven provenance checker.
- [x] VM: 22 Python infrastructure tests passed and NOUS Guard passed at f99e2a9; authenticated paired Maven sync passed in run 49608270601.
- [ ] Full Android build, unit/lint and APK signature verification for current candidate.
- [ ] Instrumentation and physical visual regression (light/dark, Chrome/Brave, QR, Back, task isolation, rule editor/chooser, accessibility).
- [ ] Follow-up: assess component gaps/disabled states and performance before visual approval. No unsupported cross-window refraction.
