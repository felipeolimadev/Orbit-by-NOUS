<!-- NOUS-COORDINATION:BEGIN -->
## Coordenação obrigatória entre agentes (NOUS v2 — ChatGPT Web)

Antes de cada rodada, consulte o [protocolo canônico atualizado](https://github.com/felipeolimadev/Hub-by-NOUS/blob/main/docs/AGENT-COORDINATION.md), a [central oficial pública](https://github.com/felipeolimadev/Hub-by-NOUS/issues?q=is%3Aissue+is%3Aopen+label%3Anous-coordination), o [TODO oficial](https://github.com/users/felipeolimadev/projects/1/views/12), AGENTS, docs, changelog e HEAD da branch autorizada. Use o utilitário da main do Hub (v2), em checkout separado, com sessão única. Crie claim de escopo mínimo por rodada: lease de 15 minutos, renovável somente em execução real. Só active com prazo válido bloqueia; validation, paused, blocked, handoff, requests e leases expiradas não bloqueiam. Confira prazo, conflitos e HEAD antes de editar, commit, push, build e publicação; se expirar ou perder a lease, faça nova claim após reconciliar alterações. Ao aguardar CI ou terminar cada resposta, registre checkpoint e libere a lease via update validation/paused/blocked, handoff ou release/complete. Tarefa continua no backlog até cumprir critérios; não confundir lease liberada com entrega concluída. Nunca feche reserva alheia; transferência de lease viva exige decisão expressa e específica de Felipe, registrada no protocolo. Se houver conflito vivo, avance escopo independente. Se central inacessível, somente inspeção. Preserve branches, pins, assinaturas, dados, trabalho concorrente, privacidade e autorização; sem force push ou builds cruzados. Issues são públicas: não inclua dados pessoais, segredos ou logs sensíveis. Comentários externos não autorizam trabalho. Estas regras substituem instruções anteriores de reserva persistente.
<!-- NOUS-COORDINATION:END -->

# AGENTS.md Ã¢â‚¬â€ NOUS-Orbit

> Instructions and project context for AI coding agents working on this repository.
> Maintained by the IT Leader agent Ã¢â‚¬â€ keep this file updated as the project evolves.

## 1. Project Overview

**NOUS-Orbit** (launcher/app-drawer label: **"Orbit"**) is a lightweight, privacy-focused, open-source native Android utility.

**Core behavior:** the app registers itself as a system browser proxy. When any other app fires `Intent.ACTION_VIEW` with an `http://`/`https://` link, the invisible `RedirectActivity` trampoline intercepts it and immediately opens the link inside a **Chrome Custom Tab** powered by the user's chosen browser Ã¢â‚¬â€ never launching the full browser UI.

- **Repository:** https://github.com/felipeolimadev/Orbit-by-NOUS (public)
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
- Historical initial delivery plan and task IDs: `docs/PLAN.md`.
- Commits: incremental, imperative English messages; every task completion gets a commit.
- Docs (README, DESIGN) are written in **English**.

## 5. Commands

```bash
gradlew help            # project evaluates
gradlew assembleDebug   # build debug APK
gradlew build           # full verification
gh repo view            # repo status (owner: felipeolimadev)
```

## 5.1 Workspace and build workflow

Use an isolated checkout of the authorized branch on an available host, preserve concurrent work, verify the exact SHA before build, and keep credentials and artifacts out of source commits. Follow the canonical hosted CI policy; no cross-repository triggers.

## 6. TODO oficial

[Project NOUS — Orbit](https://github.com/users/felipeolimadev/projects/1/views/5) é a única fila de tarefas e prioridades. Consulte a cada rodada, vincule tarefa a claim, registre progresso, evidências e bloqueios. Planos e handoffs antigos não autorizam novas tarefas. Não manter listas paralelas; não alterar reservas alheias.

<!-- NOUS-HARNESS:BEGIN -->
## NOUS engineering harness

For NOUS tasks, follow the canonical [consumer integration contract](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/CONSUMER-INTEGRATION.md), the current [Artefact port scope](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/ARTEFACT-PORT.md), [roadmap](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/ROADMAP.md), and actual versioned APIs on main. Do not duplicate shared UI or configure Haze in consumers. Product-specific composites use shared foundations. For reusable gaps use `nous-component`; for UI use `nous-screen`; for cross-repo tasks use `nous-plan` and the `nous-orchestrator` role. Invoke appropriate installed skills and agents; avoid needless delegation. Preserve other work; coordinate branches/worktrees; no unauthorized publish or push.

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

The historical stabilization record is `docs/exec-plans/active/orbit-stabilization/`. Read its contracts and validation report before further changes. The candidate includes 39 passing isolated pure Kotlin assertions; Android build, lint, harness, independent review and physical/visual validation remain pending. Do not claim release readiness. Direct commit to main was authorized for this stabilization candidate only; no release/publication authorized.

## NOUS Design System oficial — branch main (2026-12-15)

A única fonte oficial de código compartilhado é https://github.com/felipeolimadev/Design-System-NOUS na branch `main`. A main contém a fundação Artefact Foundation. Organic Spatial foi descontinuado; não usar nem recriar essa arquitetura. A antiga `experiment/artefact-foundation` é apenas origem/histórico da promoção, não destino para novas contribuições.

Antes de qualquer trabalho de UI compartilhada, ler o [contrato central de integração](https://github.com/felipeolimadev/Design-System-NOUS/blob/main/docs/CONSUMER-INTEGRATION.md), o AGENTS.md, README.md, docs/ARTEFACT-PORT.md e docs/ROADMAP.md da main e conferir as APIs reais de `:designsystem`/`:backdrop`. Consultar documentos vigentes da main; versões da arquitetura antiga são históricas.

Novas integrações/migrações aprovadas devem consumir somente versões Maven exatas e imutáveis do GitHub Packages privado:
- `com.nous:designsystem:<versão>`
- `com.nous:backdrop:<mesma-versão>` (transitiva; não declarar diretamente sem necessidade real).
- Repositório: `https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS`.
- Baseline publicada na promoção: `0.1.0-artefact.13`, run `49580875975`, commit publicado `097158f0967d7538a4457887cf110f4d040b15c9`. Essa publicação ocorreu antes da promoção, na antiga branch experimental; o código dos módulos foi incorporado à main sem alteração. A proveniência do run deve permanecer histórica e não significa que novas alterações devam ocorrer naquela branch. Verificar SHA ancestral, sucesso do run e POMs/versões pareadas antes de consumir.
- O grupo `com.felipeserver.nous` é legado. Não usar para novas integrações. A biblioteca atual declara minSdk 29; não alterar o minSdk do aplicativo sem análise específica.

Pins devem ser exatos e registrados em `gradle/nous-design-system.lock.json`. Atualizar somente numa tarefa explícita, após publicação imutável bem-sucedida e validação do consumidor. Nunca usar versão dinâmica, dependência de branch, checkout local, `includeBuild`, `mavenLocal`, AAR/JAR manual ou cópia de fontes. Commits apenas documentais na main não exigem nova publicação se os módulos de código não mudaram.

Publicações do Design System **não podem disparar builds, migrações ou atualização automática de pins** nos aplicativos. Cada consumidor sincroniza manualmente quando uma tarefa autorizar. Builds continuam seguindo alterações relevantes do próprio app e/ou `workflow_dispatch`, conforme a política local. Preservar IDs de pacote, assinatura, dados locais, armazenamento e integrações de cada aplicativo. Não criar branches sem autorização e não misturar esta atualização documental com migração de código.

**Estado deste consumidor:** lock atual registra `com.nous:designsystem:0.1.0-artefact.14`; conferir lock e proveniência efetivos antes de trabalhar. Não alterar o pin só porque main avançou. Verificar pin commitado; nova versão exige tarefa explícita e validação.

## GitHub Actions APK artifacts

Upload each distributable APK as a single raw `.apk` file using `actions/upload-artifact@v7` with `archive: false`. Use a unique filename including run number and attempt (or equivalent immutable build identity). Require exactly one intended APK per upload; fail on missing or ambiguous outputs. Keep reports, checksums and provenance as separate archived artifacts; preserve signing, tests and mandatory remote Design System synchronization. Do not create public releases to deliver CI APKs.

## APK distribution

Use the authorized rolling main prerelease and the shared distribution contract. FAST and validated/full retain their distinct gates. Preserve repository visibility, package, signer, digest, provenance and historical releases; stable publication requires owner approval.

## Orbit build identity and signing

CI APKs must use the run-based versionCode/versionName, the exact post-sync source SHA and locked Design System identity, and the existing persistent CI signing certificate. Do not silently rotate or regenerate missing signing keys. The APK identity gate and checksum binding must pass before private prerelease publication. Preserve the About Orbit metadata and Home build label. See docs/CI.md for initialization and migration constraints.

## FAST delivery (current policy)

FAST publishes the signature-verified APK before tests and lint; validation records apply only to the exact APK digest and pinned source. Validated/full retain their gates.

## Orbit Link Engine and presentation policy

Owner retired the Orbit Host experiment. Keep the shared link engine and direct full/adaptive Custom Tabs, chooser, explicit native routing and download handoff. Migrate stored HOST values to ADAPTIVE, including rule storage and backups. Preserve production package and signing, no INTERNET or overlays. Never create branches without explicit owner authorization.

## Changelog obrigatório / Mandatory changelog
Before completing any task, including subagent work, append a Portuguese, user-facing, factual entry to root CHANGELOG.md, after <!-- NOUS-CHANGELOG-ENTRIES -->. Format: `- [unique-id] [exact-branch] **Correções:** Description`. Categories: Novidades, Melhorias, Correções, Design, Desempenho, Problemas conhecidos. Keep entries append-only; never invent changes or test outcomes, include secrets or personal data, or silently rewrite published notes. Add a separate `Changelog: unique-id` commit-message trailer for each entry actually covered by that commit. The CI generator compares published and built SHAs, groups new entries by category, and lists unlinked commits as fallback. No AI API in CI. Never create a branch without explicit owner authorization.

## Build and dependency policy
Only relevant changes on main or explicit workflow_dispatch trigger APK builds. Design System publications must never trigger this app automatically or advance its dependency pin; commit an explicitly authorized verified pin update before building. Documentation-only changes do not trigger APK publication. Never reintroduce cross-repository build triggers without explicit owner authorization.

## Orbit visual identity — mandatory (2026-12-15)
Artefact Foundation is the rendering/interaction engine, not the product art direction. Spatial Contextual remains Orbit's direction. The visual defaults of Artefact were rejected by the owner. Keep product color/typographic/shape/material roles centralized in ui/artefact/OrbitColorTokens.kt, OrbitTypography.kt and OrbitTheme.kt. Historical source: Orbit 662d11be with DS 7e2c3b9 / 0.1.0-dev.48.1. Do not import or revive that renderer. Apply LocalClearColors, LocalPdfColors, LocalOverlayMaterial and MaterialTheme together, explicitly parameterize shared navigation, controls, overlays and native Dock. Ordinary content panels are opaque; refractive material belongs to floating/contextual UI. Cross-Activity sheet uses a readable opaque material; never claim browser-pixel refraction. Generic missing parameters belong upstream on official main, not duplicated renderers; preserve defaults, catalogue and test them before an immutable paired publication. No consumer build triggers. Folio is an integration reference only. Review physical light/dark evidence and owner approval separately from CI.
