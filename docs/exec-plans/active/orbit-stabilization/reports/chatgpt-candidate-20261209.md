# Orbit stabilization candidate — 2026-12-09

Integrated on main with explicit owner authorization. Parent commit 7d82a7f62b1a5d41f349613922dd81448e02d28f contains the execution plan; production file hashes matched the audited baseline. The existing plan and unrelated files are retained.

## Implementation and evidence

Process-wide coroutine Preferences DataStore, immutable snapshots, factory-injected ViewModel, StateFlow and lifecycle-aware settings, deterministic Custom Tabs provider discovery, conservative raw URL cleaning, typed dispatch and explicit-package launch replace the previous mixed Rx/blocking implementation. No manifest, launcher icon, branding asset, WebView, analytics, URL logging or history changes. No new permission requested. Merged manifest is not verified.

The previous isolated candidate passed 39 pure Kotlin regression assertions using Kotlin/JVM 1.9.0 and JDK 21 (15 cleaning, 5 valid URL, 14 invalid URL, 5 provider selection). The committed policy source matches that candidate; test diagnostics were simplified to report case indices. Gradle/JUnit and DataStore tests have not run. No performance benchmark or independent review performed.

## Boundaries and decisions

Strict Java URI host validation rejects raw Unicode hosts and userinfo; punycode accepted. Signed URL detection is heuristic, not a guarantee; cleaning defaults off. Provider package is validated for actual URL and Custom Tabs support, but third-party behavior and package races cannot be eliminated. Launch failure fails closed. Latest in-flight redirect wins, no pending URL persistence, and no automatic resend after settings. UI corrections retain four settings sections and shared NOUS foundations, with visual approval pending. No VM edits, release or publication.

## Local validation

Inspect the original TEMP orbit-gradle-help.log and run wrapper help with plain console and stacktrace. Use the local sibling Design-System-NOUS checkout and -PnousLocal=true for testDebugUnitTest, lintDebug and assembleDebug; verify JDK/SDK/dependency compatibility and merged manifest. Run py -3 .nous-harness/nous_check.py --build and record warnings/skips. Follow AGENTS VM workflow for remote build, without editing source on VM. Add/run Android instrumented tests for incoming intent isolation, provider removal/role changes, launch failure and cancellation. Verify DataStore migration and I/O recovery, API 31 and 33+ behavior, accessibility and visual regressions, and independently review the diff. The project remains a stabilization candidate until these gates pass.
