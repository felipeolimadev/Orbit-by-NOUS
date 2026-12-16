> **Registro histórico — não executar como plano vigente.** Consulte o TODO oficial no GitHub Project e AGENTS.md. Preserve decisões e contratos válidos; propostas não aprovadas continuam sem autorização.

# Handoff — NOUS-Orbit (AN-002 in progress)

## Current State (as of session end)

### Completed Tasks ✅
| Task | Status | Notes |
|------|--------|-------|
| DS-001 Design spec | ✅ Done | docs/DESIGN.md created by @ui-ux-designer |
| DOC-001 README.md | ✅ Done | Verbatim marketing block included |
| AN-001 Gradle + Manifest + Core | ✅ Done | gradlew help passes; build evaluates |
| Folio Phase 1 Audit | ✅ Done | Two inventories in NOUSReadItLater/docs/migration/ |

### In Progress / Pending
| Task | Status | Owner |
|------|--------|-------|
| **AN-002 MainActivity + MainViewModel + UI** | 🔴 **INTERRUPTED** | @android-developer (delegation sent but aborted) |
| VER-001 gradlew build verification | ⏳ Pending | After AN-002 |
| REV-001 Code review + security gate | ⏳ Pending | After VER-001 |
| GIT-002 Incremental commits + push | ⏳ Pending | After each task |

---

## What Was Delegated for AN-002 (Contract)

**Target:** Build the complete settings UI per docs/DESIGN.md using AN-001 core logic.

**Files to create/update:**
1. MainViewModel.kt — StateFlow UI state, default-browser status, browser list, prefs, test action
2. MainActivity.kt — Compose screen (single scrollable Column, 4 sections)
3. ui/theme/Theme.kt — NousOrbitTheme with Haze + Dynamic Color (API 31+)
4. ui/components/*.kt — StatusCard, BrowserSelector, PreferenceRow, TestButton
5. strings.xml — All UI strings from DESIGN.md §3

**Key requirements from DESIGN.md:**
- Haze glass cards: real blur API 31+, translucent scrim fallback API 26-30
- Dynamic Color on API 31+, graceful fallback
- Default-browser card: 3 badge states (Set/Current/Unavailable) + RoleManager launcher
- Browser selector: excludes com.nous.customtabs, Custom Tabs badge, CT-first sort, radio selection
- Preferences: segmented buttons (color scheme), toggles (title, URL bar, share), switch (tracking strip)
- Test button (48dp): launches https://example.com via RedirectActivity
- Edge-to-edge via enableEdgeToEdge()

**Input contracts (already implemented in AN-001):**
- BrowserRepository.getBrowsers(): Flow<List<BrowserInfo>>
- BrowserRepository.getDefaultBrowser(): BrowserInfo?
- PreferencesRepository — all Flow prefs + suspend setters
- UrlCleaner.clean(url: String): String

---

## How to Resume

### Option A: Re-delegate AN-002 to @android-developer
Use the exact same contract (above). The AN-001 scaffold is complete and verified.

### Option B: Continue manually
The project is at C:\Users\Felipe CPD\AndroidStudioProjects\NOUS-Orbit with:
- Working Gradle (gradlew help passes)
- Complete core logic in app/src/main/java/com/nous/customtabs/
- Design spec at docs/DESIGN.md

---

## Key Files Reference

NOUS-Orbit/
├── docs/
│   ├── DESIGN.md           # Complete UI spec (tokens, components, Haze fallback, a11y)
│   └── PLAN.md             # Task tracking (update as you go)
├── app/src/main/
│   ├── AndroidManifest.xml # Exact RedirectActivity + <queries> + zero permissions
│   ├── java/com/nous/customtabs/
│   │   ├── NousApplication.kt
│   │   ├── BrowserRepository.kt      # Anti-loop, CT detection, sorted
│   │   ├── PreferencesRepository.kt  # DataStore Flow + suspend setters
│   │   ├── UrlCleaner.kt             # Tracking param stripper
│   │   └── RedirectActivity.kt       # Invisible trampoline, fallback chain
│   ├── res/values/
│   │   ├── strings.xml     # app_name="Orbit", screen_title="NOUS - Orbit"
│   │   ├── themes.xml      # Material3 transparent bars
│   │   └── colors.xml      # M3 palette
│   └── build.gradle.kts    # Compose, Material3, Haze, DataStore, Browser deps
└── gradle/libs.versions.toml  # Version catalog

---

## Commands
cd C:\Users\Felipe CPD\AndroidStudioProjects\NOUS-Orbit
./gradlew help              # Verify project evaluates
./gradlew assembleDebug     # Build debug APK
./gradlew build             # Full verification (VER-001)

---

## Notes for Next Agent
1. AN-001 is solid — don't touch core logic, manifest, or gradle files
2. DESIGN.md is the source of truth — follow §1 tokens, §3 component mapping, §6 Haze fallback exactly
3. Haze 2.x — use hazeSource + hazeEffect (not deprecated hazeChild); API 31+ real blur, 26-30 scrim
4. Dynamic Color — dynamicLightColorScheme/dynamicDarkColorScheme with MaterialTheme wrapper
5. No TODOs — deliver complete, production-ready code
6. Update PLAN.md — mark AN-002 ✅ when done, then proceed to VER-001
