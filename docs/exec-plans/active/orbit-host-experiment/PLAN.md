> **Registro histórico — não executar como plano vigente.** Consulte o TODO oficial no GitHub Project e AGENTS.md. Preserve decisões e contratos válidos; propostas não aprovadas continuam sem autorização.

> **Retired by owner.** Host activity, UI, dispatch, and Lab workflow removed from main. Orbit Link Engine retained. Stored HOST values migrate to direct ADAPTIVE. Below is the historical experiment record, not an active implementation plan.

# Orbit Link Engine / Host experiment

Branch: experiment/orbit-link-engine-host. Separate app ID com.nous.customtabs.lab and launcher label Orbit Lab; no production release/update. Existing NOUS signer and exact published Design System verification retained. Lab artifacts delivered through Actions only to prevent the NOUS updater from mixing lab and production releases.

## Architecture
1. RedirectActivity validates ACTION_VIEW and snapshots preferences; OrbitLinkEngine uses injectable LinkTargets for platform discovery.
2. Engine stages: bounded HTTP(S) validation, local download classification, privacy cleaning (never modify likely downloads), ordered domain rules, native target validation/fallback, browser selection, download handoff or chooser. No network, no history.
3. TabLauncher remains the dispatcher; HOST is an opt-in presentation (global/site/chooser), not a WebView. Private OrbitHostActivity receives a single-use in-memory token, holds its initial request in an Activity ViewModel, launches the partial browser once after first composition. No automatic relaunch after closing. Process death loses request by design. Browser owns tab, placement, size, navigation and current URL.
4. Hosted tabs request background interaction, 58% height / 60% width, with shared NOUS controls at top/start. Browser menu remains available if enabled; RemoteViews dock omitted for host to test independent controls. Host explicitly labels initial link; copy/share/options/Folio/full-browser handoff operate only on that link. Manual reopen/direct full-screen fallback. Android may dim/cover/restrict input; cannot guarantee placement or coexistence. No overlay/root/accessibility/INTERNET.
5. Compare modes card: editable URL, same selected browser, full, adaptive, host and ask; bypass site rules only for these explicit tests, keep download policy; does not alter saved settings.

## Validation
Unit tests cover each presentation, download auto/ask/off, signed raw URL, native rules and fallback, malformed/self routes and host site rule. Android tests cover single-use token and settings roundtrip. CI uses API 31 and 35, actual instrumentation after signed full APK checks. No actual browser capability inferred from unit/instrumentation success.

## Physical comparison matrix
On Brave and Chrome, use the same normal URL with downloads off or a normal web URL:
- Direct full: open, close, return to original app; test Dock when enabled.
- Direct adaptive: size, expand/collapse, close.
- Host: visible top/side controls, whether background is interactive, copy initial link, share, Folio, open browser, rotate, minimize, close and reopen; browser may expand and hide host. Check that closing the tab does not auto-reopen it. If host inaccessible, close tab and use direct full fallback.
- Ask: choose each mode; verify no change to global mode.
- Download: use a real direct release asset with auto/ask/off, verify original query and actual completion in full browser. Native rule takes precedence. In-tab download cannot be intercepted.
- Test large font, landscape, split screen and screen reader. Compare latency, memory, visual rendering on real device. Test app installed alongside production; default-browser role must be explicitly switched to Lab for external links and restored to Orbit after testing. Do not merge until physical evidence/owner approval.

Reference: https://developer.android.com/jetpack/androidx/releases/browser ; https://developer.chrome.com/docs/android/custom-tabs/guide-partial-custom-tabs

## CI follow-up

Run 48646217061 failed at compileDebugKotlin on both API matrix jobs because TestButton.kt imported resource classes ambiguously via wildcard imports from the app and Design System. Replace both imports with explicit symbols, including com.nous.customtabs.R. Dependency pin and signing preparation succeeded; emulator tests did not start. Retry the full branch workflow without disabling checks.
