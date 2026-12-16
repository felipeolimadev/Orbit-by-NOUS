> **Registro histórico — não executar como plano vigente.** Consulte o TODO oficial no GitHub Project e AGENTS.md. Preserve decisões e contratos válidos; propostas não aprovadas continuam sem autorização.

# NOUS-Orbit — Delivery Plan (IT Leader)

Scope estimate: 1 screen, 0 endpoints, 3 data models, 1 integration (Custom Tabs service) → **M (Medium)**.
Strategy: 2 parallel initial delegations (design spec + scaffold/core), then UI, build, docs, review.

| ID | Task | Owner | Status |
|----|------|-------|--------|
| GIT-001 | git init + private repo `NOUS-Orbit` (felipeolimadev) | Leader | ⏳ in_progress |
| DS-001 | Minimal design spec (M3 tokens + Haze + layout) from user spec | @ui-ux-designer | ✅ done (`docs/DESIGN.md`) |
| AN-001 | Gradle scaffold + AndroidManifest + core logic (BrowserRepository, PreferencesRepository, UrlCleaner, RedirectActivity) | @android-developer | ⏳ pending |
| AN-002 | UI: MainActivity + MainViewModel + M3/Haze theme (after DS-001) | @android-developer | ⏳ pending |
| VER-001 | `gradlew build` verification | @android-developer | ⏳ pending |
| DOC-001 | README.md (English) | @general | ⏳ pending |
| DOC-002 | AGENTS.md (filled progressively) | Leader | ⏳ pending |
| REV-001 | Code review + security gate (no INTERNET perm, no redirect loop) | @code-reviewer | ⏳ pending |
| GIT-002 | Incremental commits + final push | Leader | ⏳ pending |

## Decisions (user-confirmed)
- License: **Apache-2.0**
- Repo: **private**, name **NOUS-Orbit**, account felipeolimadev, branch `main`
- App label in launcher: **"Orbit"** (project display name NOUS - Orbit)
- Package: `com.nous.customtabs` | minSdk 26 | targetSdk 35 | no INTERNET permission
- Spec: full English prompt recovered (RedirectActivity trampoline, `<queries>`, loop prevention, settings UI)
