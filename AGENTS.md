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
| UI | Jetpack Compose + Material 3, `enableEdgeToEdge()`, Dynamic Color (Android 12+) |
| Glass effect | [Haze](https://github.com/chrisbanes/haze) (subtle frosted surfaces, API-level fallback required) |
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

For NOUS tasks, follow the canonical [NOUS Design System](https://github.com/felipeolimadev/NOUS-DesignSystem) docs (DESIGN, COMPONENTS, INTEGRATION, COMPONENT-CONTRIBUTION, CONSUMER-AGENTS, VALIDATION) and actual versioned APIs. Do not duplicate shared UI or configure Haze in consumers. Product-specific composites use shared foundations. For reusable gaps use `nous-component`; for UI use `nous-screen`; for cross-repo tasks use `nous-plan` and the `nous-orchestrator` role. Invoke appropriate installed skills and agents; avoid needless delegation. Preserve other work; coordinate branches/worktrees; no unauthorized publish or push.

Run the local harness from the project root: `python .nous-harness/nous_check.py --build` (Windows: `py -3 .nous-harness/nous_check.py --build`). Check WARN and SKIP, and record visual/device evidence separately. For workspace-only tasks run without `--build` or target an Android repository. Never claim unexecuted checks passed. Approval remains with the owner.
<!-- NOUS-HARNESS:END -->

## NOUS Brand Assets — Mandatory Icon Policy

- All official application branding assets originate from the centralized [NOUS Design System](https://github.com/felipeolimadev/NOUS-DesignSystem), maintained locally at `C:\Users\Felipe CPD\Documents\NOUS\Design-System-NOUS\icons`.
- Launcher icons must be synchronized from the official icon pack.
- Agents must never independently redesign or regenerate application icons without explicit owner approval.
- Changes to official icon geometry, colors, or branding must originate in the Design System.
- Android resource copies are deployment artifacts, not independent sources of design.
- Whenever official brand assets are updated, the corresponding application resources must be synchronized and validated.
- Preserve compatibility with adaptive icons, themed icons, and applicable Android resource formats.

## Stabilization validation status (2026-12-09)

The active execution plan is `docs/exec-plans/active/orbit-stabilization/`. Read its contracts and validation report before further changes. The candidate includes 39 passing isolated pure Kotlin assertions; Android build, lint, harness, independent review and physical/visual validation remain pending. Do not claim release readiness. Direct commit to main was authorized for this stabilization candidate only; no release/publication authorized.
