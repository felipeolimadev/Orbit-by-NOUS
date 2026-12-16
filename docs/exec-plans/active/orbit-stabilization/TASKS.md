> **Registro histórico — não executar como plano vigente.** Consulte o TODO oficial no GitHub Project e AGENTS.md. Preserve decisões e contratos válidos; propostas não aprovadas continuam sem autorização.

# Task Register

| ID | Owner | Status | Depends on |
|---|---|---|---|
| DISC-001 | Orchestrator | IN_PROGRESS | — |
| ARC-INV-001 | Architecture agent | IN_PROGRESS | DISC-001 |
| SEC-INV-001 | Security agent | IN_PROGRESS | DISC-001 |
| PERF-INV-001 | Performance agent | IN_PROGRESS | DISC-001 |
| TEST-INV-001 | Orchestrator | READY | DISC-001 |
| BUILD-BASE-001 | Orchestrator | READY | DISC-001 |
| CONTRACT-001 | Orchestrator + Architecture | PENDING | audits |
| FIX-* | Specialist owners | PENDING | contracts |
| REVIEW-001 | Independent reviewer | PENDING | integration |

## Candidate progress — 2026-12-09
| Task | Current status |
|---|---|
| DISC-001 | PARTIAL — remote tree and sources verified; Windows environment not accessible |
| ARC-INV-001 / SEC-INV-001 / PERF-INV-001 | AUDIT COMPLETE per handoff; no performance benchmark |
| TEST-INV-001 | COMPLETE — no previous tests in remote source |
| BUILD-BASE-001 | BLOCKED — Windows wrapper log and SDK unavailable |
| CONTRACT-001 | DEFINED — see CONTRACTS.md |
| FIX-persistence / FIX-providers / FIX-URL / FIX-dispatch / FIX-state | IMPLEMENTED, Android verification pending |
| FIX-UI | IMPLEMENTED candidate, visual approval pending |
| Regression coverage | 39 pure JVM assertions passed in candidate; Gradle/JUnit/DataStore tests pending |
| REVIEW-001 | PENDING — no independent reviewer |
