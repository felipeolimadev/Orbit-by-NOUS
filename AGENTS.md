# AGENTS.md — NOUS-Orbit

> Instructions and project context for AI coding agents working on this repository.
> Maintained by the IT Leader agent — keep this file updated as the project evolves.

## 1. Project Overview

**NOUS-Orbit** (launcher/app-drawer label: **"Orbit"**) is a lightweight, privacy-focused, open-source native Android utility.

**Core behavior:** the app registers itself as a system browser proxy. When any other app fires `Intent.ACTION_VIEW` with an `http://`/`https://` link, the invisible `RedirectActivity` trampoline intercepts it and immediately opens the link inside a **Chrome Custom Tab** powered by the user's chosen browser — never launching the full browser UI.

- **Repository:** https://github.com/felipeolimadev/NOUS-Orbit (private → public planned)
- **License:** Apache-2.0
- **Package:** `com.nous.customtabs`
- **Privacy stance:** zero runtime permissions, **no `android.permission.INTERNET`** — the app only delegates intents.

## 2. Tech Stack

| Layer | Choice |
|---|---|
| Language | Kotlin 100% |
| UI | Jetpack Compose + Material 3, `enableEdgeToEdge()`, Dynamic Color (Android 12+) |
| Glass effect | [Haze](https://github.com/chrisbanes/haze) (subtle frosted surfaces, API-level fallback required) |
| Persistence | Jetpack Preferences DataStore |
| Custom Tabs | `androidx.browser:browser` |
| minSdk / targetSdk | 26 (Android 8.0) / 35 (Android 15+) |
| Build | Gradle Kotlin DSL + version catalog (`gradle/libs.versions.toml`) |

## 3. Architecture (load-bearing decisions)

```
Other App ──ACTION_VIEW──▶ RedirectActivity (translucent trampoline, singleInstance)
                                │  reads DataStore selection (runBlocking, fast path)
                                │  guards: self-package excluded, targetPackage != packageName
                                ▼
                     CustomTabsIntent.launchUrl(targetPackage)
                     └─ fallback: plain ACTION_VIEW intent / launch MainActivity + toast

MainActivity (launcher, exported) ── settings UI ── MainViewModel
    ├── Default-browser status card (RoleManager.ROLE_BROWSER, resolveActivity fallback ≤ API 29)
    ├── Browser selector (BrowserRepository: PackageManager discovery, Custom Tabs badge)
    ├── Custom Tab preferences (color scheme, title, URL-bar hiding, share, tracking-strip)
    └── Test action → RedirectActivity with https://example.com
```

### Invariants (never break)
1. **Anti-loop:** `com.nous.customtabs` is always filtered out of the browser list AND hard-blocked as a launch target.
2. **`<queries>` declarations are mandatory** (Android 11+ package visibility): `ACTION_VIEW` + `CATEGORY_BROWSABLE` + `https`, and `android.support.customtabs.action.CustomTabsService`. Removing them silently breaks browser discovery.
3. **Zero permissions** in the manifest — no INTERNET, no anything, unless the user explicitly approves a change.
4. **Trampoline stays invisible:** `Theme.Translucent.NoTitleBar`, `excludeFromRecents`, `noHistory`, `taskAffinity=""`, `launchMode=singleInstance`, immediate `finish()` + zero-duration transition animation.
5. **No placeholder TODOs** in delivered source files.

## 4. Conventions

- Files: `MainActivity.kt`, `RedirectActivity.kt`, `MainViewModel.kt`, `BrowserRepository.kt`, `PreferencesRepository.kt`, `UrlCleaner.kt`, Compose theme files — package `com.nous.customtabs`.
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

## 6. Task Status

See `docs/PLAN.md` for the live task table (IDs, owners, status).

| ID | Task | Owner | Status |
|----|------|-------|--------|
| GIT-001 | git init + private repo created, remote `origin` set | Leader | ✅ done (push pending 1st commit) |
| DS-001 | Design spec (`docs/DESIGN.md`) | @ui-ux-designer | ✅ done |
| AN-001 | Gradle scaffold + Manifest + core logic | @android-developer | ⏳ in progress |
| AN-002 | UI (MainActivity + MainViewModel + theme) | @android-developer | ⏳ pending (after DS-001) |
| VER-001 | `gradlew build` verification | @android-developer | ⏳ pending |
| DOC-001 | README.md (English) | @general | ✅ done (verbatim verified) |
| DOC-002 | AGENTS.md | Leader | ✅ initial version (update as we go) |
| REV-001 | Code review + security gate | @code-reviewer | ⏳ pending |
| GIT-002 | Incremental commits + push | Leader | ⏳ pending |
