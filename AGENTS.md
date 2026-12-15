# AGENTS.md Ã¢â‚¬â€ NOUS-Orbit

> Instructions and project context for AI coding agents working on this repository.
> Maintained by the IT Leader agent Ã¢â‚¬â€ keep this file updated as the project evolves.

## 1. Project Overview

**NOUS-Orbit** (launcher/app-drawer label: **"Orbit"**) is a lightweight, privacy-focused, open-source native Android utility.

**Core behavior:** the app registers itself as a system browser proxy. When any other app fires `Intent.ACTION_VIEW` with an `http://`/`https://` link, the invisible `RedirectActivity` trampoline intercepts it and immediately opens the link inside a **Chrome Custom Tab** powered by the user's chosen browser Ã¢â‚¬â€ never launching the full browser UI.

- **Repository:** https://github.com/felipeolimadev/NOUS-Orbit (private Ã¢â€ â€™ public planned)
- **License:** Apache-2.0
- **Package:** `com.nous.customtabs`
- **Privacy stance:** zero runtime permissions, **no `android.permission.INTERNET`** Ã¢â‚¬â€ the app only delegates intents.

## 2. Tech Stack

| Layer | Choice |
|---|---|
| Language | Kotlin 100% |
| UI | Jetpack Compose + NOUS Artefact Foundation, `enableEdgeToEdge()` |
| Glass effect | Published NOUS Backdrop; no direct Haze |
| Persistence | Jetpack Preferences DataStore |
| Custom Tabs | `androidx.browser:browser` |
| minSdk / targetSdk | 31 (Android 12) / 35 (Android 15+); compileSdk 37 |
| Build | Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`) |

## 3. Architecture (load-bearing decisions)

NousApplication owns AppContainer (one application-context Preferences DataStore and BrowserRepository). MainActivity uses a factory-injected MainViewModel with StateFlow<OrbitUiState>. RedirectActivity validates ACTION_VIEW HTTP(S) URLs, reads one immutable preference snapshot asynchronously, validates a non-Orbit Custom Tabs provider and launches a fresh explicit-package intent. No unrestricted or plain-browser fallback; on no provider, settings opens without the URL. Latest in-flight link wins; no persisted pending URL. Android/device validation is pending.

### Invariants (never break)
1. **Anti-loop:** `com.nous.customtabs` is always filtered out of the browser list AND hard-blocked as a launch target.
2. **`<queries>` declarations are mandatory** (Android 11+ package visibility): `ACTION_VIEW` + `CATEGORY_BROWSABLE` + `https`, and `android.support.customtabs.action.CustomTabsService`. Removing them silently breaks browser discovery.
3. **Zero permissions** in the manifest Ã¢â‚¬â€ no INTERNET, no anything, unless the user explicitly approves a change.
4. **Trampoline stays invisible:** `Theme.Translucent.NoTitleBar`, `excludeFromRecents`, `noHistory`, `taskAffinity=""`, `launchMode=singleInstance`, immediate `finish()` + zero-duration transition animation.
5. **No placeholder TODOs** in delivered source files.

## 4. Conventions

- Files: `MainActivity.kt`, `RedirectActivity.kt`, `MainViewModel.kt`, `BrowserRepository.kt`, `PreferencesRepository.kt`, `UrlCleaner.kt`, Compose theme files Ã¢â‚¬â€ package `com.nous.customtabs`.
- UI strings live in `res/values/strings.xml`; screen title is "NOUS - Orbit", launcher label is "Orbit".
- Design tokens and layout rules: `docs/DESIGN.md`.
- Delivery plan + task IDs (GIT/DS/AN/VER/DOC/REV): `docs/PLAN.md`.
- Commits: incremental, imperative English messages; every task completion gets a commit.
- Docs (README, DESIGN) are written in **English**.

## 5. Commands

```bash
gradlew help            # project evaluates
gradlew assembleDebug   # build debug APK
gradlew build           # full verification
gh repo view            # repo status (owner: felipeolimadev)
```

## 5.1 Workspace and VM build workflow

- Make all source and documentation edits in this workspace: `C:\Users\Felipe CPD\Documents\NOUS\Orbit-by-NOUS`.
- Do not edit the project directly in the Ubuntu VM. Sync the committed workspace to the VM through the project's GitHub repository, then build there.
- Keep VM build outputs (including APKs) out of source commits unless explicitly requested; return the APK to this workspace and report its path.
- Never include credentials, signing keys, or local machine configuration in commits.

## 6. Task Status

See `docs/PLAN.md` for the live task table (IDs, owners, status).

| ID | Task | Owner | Status |
|----|------|-------|--------|
| GIT-001 | git init + private repo created, remote `origin` set | Leader | Ã¢Å“â€¦ done (push pending 1st commit) |
| DS-001 | Design spec (`docs/DESIGN.md`) | @ui-ux-designer | Ã¢Å“â€¦ done |
| AN-001 | Gradle scaffold + Manifest + core logic | @android-developer | âœ… done |
| AN-002 | UI (MainActivity + MainViewModel + theme) | @android-developer | âœ… done |
| VER-001 | `gradlew build` verification | @android-developer | â³ pending |
| DOC-001 | README.md (English) | @general | Ã¢Å“â€¦ done (verbatim verified) |
| DOC-002 | AGENTS.md | Leader | Ã¢Å“â€¦ initial version (update as we go) |
| REV-001 | Code review + security gate | @code-reviewer | â³ pending |
| GIT-002 | Incremental commits + push | Leader | âœ… done |

<!-- NOUS-HARNESS:BEGIN -->
## NOUS engineering harness

For NOUS tasks, follow the canonical [NOUS Design System](https://github.com/felipeolimadev/Design-System-NOUS) docs (DESIGN, COMPONENTS, INTEGRATION, COMPONENT-CONTRIBUTION, CONSUMER-AGENTS, VALIDATION) and actual versioned APIs. Do not duplicate shared UI or configure Haze in consumers. Product-specific composites use shared foundations. For reusable gaps use `nous-component`; for UI use `nous-screen`; for cross-repo tasks use `nous-plan` and the `nous-orchestrator` role. Invoke appropriate installed skills and agents; avoid needless delegation. Preserve other work; coordinate branches/worktrees; no unauthorized publish or push.

Run the local harness from the project root: `python .nous-harness/nous_check.py --build` (Windows: `py -3 .nous-harness/nous_check.py --build`). Check WARN and SKIP, and record visual/device evidence separately. For workspace-only tasks run without `--build` or target an Android repository. Never claim unexecuted checks passed. Approval remains with the owner.
<!-- NOUS-HARNESS:END -->

## NOUS Brand Assets — Mandatory Icon Policy

- All official application branding assets originate from the centralized [NOUS Design System](https://github.com/felipeolimadev/Design-System-NOUS), with assets obtained from its canonical GitHub repository.
- Launcher icons must be synchronized from the official icon pack.
- Agents must never independently redesign or regenerate application icons without explicit owner approval.
- Changes to official icon geometry, colors, or branding must originate in the Design System.
- Android resource copies are deployment artifacts, not independent sources of design.
- Whenever official brand assets are updated, the corresponding application resources must be synchronized and validated.
- Preserve compatibility with adaptive icons, themed icons, and applicable Android resource formats.

## Stabilization validation status (2026-12-09)

The active execution plan is `docs/exec-plans/active/orbit-stabilization/`. Read its contracts and validation report before further changes. The candidate includes 39 passing isolated pure Kotlin assertions; Android build, lint, harness, independent review and physical/visual validation remain pending. Do not claim release readiness. Direct commit to main was authorized for this stabilization candidate only; no release/publication authorized.

## Official NOUS Design System — Artefact Foundation (2026-12-15)

The official main is Artefact Foundation; Organic Spatial is archived. Read AGENTS.md, docs/ARTEFACT-PORT.md and docs/ROADMAP.md in the canonical Design System repository. Legacy design-system references elsewhere are historical. Consume only immutable com.nous:designsystem (and its paired transitive com.nous:backdrop) from the private GitHub Packages registry. No copied source, local builds, Haze or old shared library. Keep application-specific layouts, route state, signing and identifiers local. Use GlassStage, GlassTabs, GlassSheet and shared controls; native browser RemoteViews remain native. Contextual cross-Activity sheets use readable opaque material, not fake browser capture.

The committed lock records the official main source and successful publication SHA/run/attempt. Verify equality of the library and Gradle trees, ancestry on main and authenticated Maven metadata/POM for both artifacts. Reuse the verified immutable publication if a documentation/Pages-only change advances main. Use tools/sync_design_system.py --verify-pinned for normal builds, --write only for manual synchronization; never trigger consumers from DS publication. Run tools/nous_check.py . --consumer and validate APK signature, tests and real previews. Preserve all existing settings and Dock task isolation.

## GitHub Actions APK artifacts

Upload each distributable APK as a single raw `.apk` file using `actions/upload-artifact@v7` with `archive: false`. Use a unique filename including run number and attempt (or equivalent immutable build identity). Require exactly one intended APK per upload; fail on missing or ambiguous outputs. Keep reports, checksums and provenance as separate archived artifacts; preserve signing, tests and mandatory remote Design System synchronization. Do not create public releases to deliver CI APKs.

## Automated private APK prereleases

After successful main CI compilation, unit tests and lint, publish the verified signed debug APK in a unique `ci-<run>-<attempt>` GitHub prerelease attached to the exact built commit, with SHA256SUMS.txt, signing.txt and build-info.json. Keep the repository private, use the scoped workflow GITHUB_TOKEN, preserve the raw Actions artifact, and never overwrite existing releases, change signing keys, or mark a CI prerelease as stable/latest. Stable releases remain explicitly owner-approved. This policy supersedes only the earlier prohibition on using Releases for CI APK delivery; public releases remain prohibited.

## Orbit build identity and signing

CI APKs must use the run-based versionCode/versionName, the exact post-sync source SHA and locked Design System identity, and the existing persistent CI signing certificate. Do not silently rotate or regenerate missing signing keys. The APK identity gate and checksum binding must pass before private prerelease publication. Preserve the About Orbit metadata and Home build label. See docs/CI.md for initialization and migration constraints.

## FAST delivery (current policy)

FAST publishes the signature-verified APK before tests and lint; validation records apply only to the exact APK digest and pinned source. Validated/full retain their gates.

## Orbit Link Engine and presentation policy

Owner retired the Orbit Host experiment. Keep the shared link engine and direct full/adaptive Custom Tabs, chooser, explicit native routing and download handoff. Migrate stored HOST values to ADAPTIVE, including rule storage and backups. Preserve production package and signing, no INTERNET or overlays. Never create branches without explicit owner authorization.

## Changelog obrigatório / Mandatory changelog
Before completing any task, including subagent work, append a Portuguese, user-facing, factual entry to root CHANGELOG.md, after <!-- NOUS-CHANGELOG-ENTRIES -->. Format: `- [unique-id] [exact-branch] **Correções:** Description`. Categories: Novidades, Melhorias, Correções, Design, Desempenho, Problemas conhecidos. Keep entries append-only; never invent changes or test outcomes, include secrets or personal data, or silently rewrite published notes. Add a separate `Changelog: unique-id` commit-message trailer for each entry actually covered by that commit. The CI generator compares published and built SHAs, groups new entries by category, and lists unlinked commits as fallback. No AI API in CI. Never create a branch without explicit owner authorization.

## Build and dependency policy
Only relevant changes on main or explicit workflow_dispatch trigger APK builds. Design System publications must never trigger this app automatically or advance its dependency pin; request sync=true manually in the app's workflow when appropriate. Documentation-only changes do not trigger APK publication. Never reintroduce cross-repository build triggers without explicit owner authorization.
