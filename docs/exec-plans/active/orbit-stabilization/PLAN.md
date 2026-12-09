# Orbit Stabilization Plan

## Objective
Stabilize Orbit through evidence-based audit, targeted fixes, regression coverage, and documented validation.

## Current environment (2026-12-09)
- Workspace: `C:\Users\Felipe CPD\Documents\NOUS\Orbit-by-NOUS`
- Git branch: `main`, initially clean tracked tree; existing untracked `.agents/`, `.codex/`, `.nous-harness/`, `.opencode/`, and AGENTS backup preserved.
- JDK 25 and Python 3.13 available; `adb` at `C:\platform-tools\adb.exe`; no Gradle executable on PATH.
- Local Design System exists at `C:\Users\Felipe CPD\Documents\NOUS\Design-System-NOUS`.
- Current `minSdk=31`, target 35, compile 37; revalidate, do not assume old docs.

## Work waves
1. Discovery and baseline: in progress.
2. Read-only architecture, security, performance, and test audits: in progress.
3. Contract stabilization and specialist implementation: pending evidence.
4. Integration, test/build validation, independent review: pending.
5. Docs and release readiness: pending.

## Constraints
Preserve unrelated/untracked user data. Do not publish or push. No credentials in repo. Use one writer per owned files. Never claim unexecuted checks passed.

## 2026-12-09 — candidate integration
Read-only audits completed per handoff. Production candidate implements process-wide DataStore, immutable preferences, lifecycle-aware state, provider selection, strict URL policy and explicit Custom Tabs dispatch. Settings compile-level API/resource corrections are included. Pure Kotlin policy checks passed (39 assertions); Android build, lint, harness, independent review, device and visual validation remain pending. Owner explicitly authorized committing to main; no release or publication authorized. The Windows/VM baseline remains unverified. See reports/chatgpt-candidate-20261209.md.
