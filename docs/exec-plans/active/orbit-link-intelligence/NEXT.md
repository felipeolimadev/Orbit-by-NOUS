> **Registro histórico — não executar como plano vigente.** Consulte o TODO oficial no GitHub Project e AGENTS.md. Preserve decisões e contratos válidos; propostas não aprovadas continuam sem autorização.

# Orbit Link Engine: next iteration

Owner prioritized P1 Link Sheet before P0. See LINK-SHEET.md for the implemented scope and pending validation. Other proposals remain unapproved.

Product identity: lightweight local link router, not a browser. No automatic access to in-tab traffic or authenticated browser state. No compatibility dashboard, host, WebView, overlay, or new permissions by default.

## P0 — consistency and reliable routing
- One typed link analysis pipeline shared by redirect, link options, chooser, actions and test entry point. Preserve original URI separately from optional cleaned URI. Never modify probable downloads, signed or ambiguous URLs. Show explicit original/clean variants before copy/share; avoid inconsistent implicit cleaning.
- Model routing reasons (matched rule, native target, direct download, fallback, ask) and expose them only on demand in an ephemeral preview. No URL logs/history; no fake download success or compatibility claims.
- Require explicit choice when selected browser disappears instead of silently selecting alphabetical provider. Preserve site rule priority and native fallback opt-in. Centralize dispatch and single-use request validation. Add tests and real browser validation.
- Distinguish exact file extension/known release asset from weak download query marker; weak signal asks rather than silently opening full browser. Allow site-level override of inherited download behavior. No HTTP probes.

## P1 — useful actions and visual simplification
- Compact link options sheet using published NOUS components: host, intended destination, copy original/clean, share, open with, full browser, Folio, QR and create site rule. Advanced inspection collapsible, never display sensitive query by default.
- Simplify home to setup status, selected browser, selected presentation, single test action; move mode comparison into an explicit test surface. Settings organized by behavior, privacy and actions, not implementation details.
- Site rules quick editor and per-site download/cleaning overrides; keep conflict handling. Optional local URL transformations only for narrow verified patterns, explicitly enabled and reversible.

## P2 — ecosystem and performance
- Folio explicit share, Android share text containing exactly one HTTP(S) URL, optional clipboard paste only after user action. No clipboard polling or implicit account data sharing.
- Measure cold/warm dispatch and provider lookup latency on real devices; avoid duplicate provider discovery when possible, revalidate at launch. Validate accessible touch targets, dark/light, landscape, screen readers and signed update compatibility.
- Investigate verified platform features (Custom Tabs callbacks/menu, per-browser partial support) only if useful; unsupported features degrade gracefully.

Acceptance: existing settings migrate, no Host class/resources in APK, correct signer/package, unit/lint/instrumentation checks pass, real-device direct mode/Dock/download tests on Brave and Chrome. Further features require owner approval.
