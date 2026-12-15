# Orbit — Spatial Contextual: product identity over Artefact Foundation

The Artefact-default appearance shipped in 57.1 was rejected by the owner. The source of interaction and optics remains the official immutable NOUS Maven library, not Organic Spatial. The Orbit-specific art direction is Spatial Contextual: a contextual OS extension. Folio is a reference for composition-local integration only. No imported Folio UI or domain.

## Recovered identity

Reference: Orbit 662d11be, DS 7e2c3b9 / 0.1.0-dev.48.1 (NousGeneratedTokens, NousColors, NousTheme). Historical theme used system sans serif body and system serif headlines; the separate opt-in editorial font pack was not used. Historical radii: compact 10, control 12, menu 16, card 18, panel 28 dp. Spacing 4/8/12/16/24/32/48 dp. Light canvas #F4F1E9, surface #FBF9F4, ink #252922, accent #58664C; dark canvas #20231E, surface #292D26, ink #F0EBDD, accent #B8C99F. The shared palette was already used by Orbit before migration; it is not copied from Folio. Identity values are data, no old engine/source dependency.

## Implementation

OrbitColorTokens defines semantic roles, OrbitTypography defines type roles, OrbitTheme owns shapes, materials and overrides LocalClearColors, LocalPdfColors, LocalOverlayMaterial and MaterialTheme. OrbitComponents composes real shared GlassPill, GlassTabs, GlassSheet, GlassDialog, GlassTextField, GlassToggle and press behavior. Ordinary panels are opaque themed surfaces, not a stack of optical cards. Text actions are unboxed; selected navigation uses the original olive-soft role. The native Dock uses the same tokens in RemoteViews. Link Sheet retains transparent Activity and opaque legible surface over a browser (no cross-window pixel capture).

## Shared component appearance (.14)

The official main published paired .14 coordinates at 0c1c64a (run 49615477744); catalogue validation run 49615477864 passed. Orbit supplies `LocalGlassComponentAppearance` above the stage: historical body/title/label typography, 12dp field and dialog-action geometry, theme scrim and two-line contextual rows. Existing consumers retain their own pins. No renderer was copied.

## Native browser system bars

The Dock and Custom Tabs bottom color request share the same opaque Orbit surface for light/dark, including the navigation divider. No transparent color or hardcoded extra inset is requested. The browser owns the navigation region: Chrome's partial Custom Tabs documentation explicitly states that navigationBarColor/navigationBarDividerColor are ignored in partial mode and inherit the host. Android edge-to-edge/ROM behavior may also override the request. Do not claim the partial gap fixed without physical evidence; do not paint over the gesture area, retain the trampoline, request overlay permissions or silently switch presentation modes. The upper toolbar stays browser-owned; the public API can set toolbar color, close icon/position, title visibility, share state, menu items and a supported custom action, not arbitrary layout, security/provider indicators or live refraction.

## Native toolbar and menu refinement

Owner approved unified top/bottom Orbit surfaces, Lucide-style close glyph, title/domain and native browser branding retention. Request 16dp radius (AndroidX maximum, not 28dp), start close position, preserve title and scroll preferences. Suppress native top share only while Orbit actions/Dock are requested; respect existing share setting when Dock is off. Remove only duplicate Orbit Actions from custom overflow; keep copy, rule, open with and explicit full-browser handoff. Native overflow and provider branding remain untouched. AndroidX Browser 1.9.0 OPEN_IN_BROWSER_STATE_OFF requests hiding the toolbar button when Dock is enabled; it does not guarantee hiding the browser-controlled overflow item. No private extras or changes to default browser role. Existing explicit-package full-browser action stays available. Do not reinterpret arbitrary ACTION_VIEW intents as handoff without reliable origin/action evidence; the native item might still relaunch a Custom Tab. Verify actual provider behavior physically.

## Adaptive content gesture

The owner approved an optional Expand on swipe setting, enabled by default for existing/new installs and old v1 backups. Persist it independently of presentation: site rules and the chooser can use adaptive mode even if the global default is fullscreen. New adaptive launches send the Chromium boolean extension `androidx.browser.customtabs.extra.ACTIVITY_SCROLL_CONTENT_RESIZE` with the preference value; fullscreen/native launches do not request it. The browser implements the gesture if supported. Keep ordinary page scrolling, native drag handle, session, initial height, Dock and provider unchanged. No new permissions or simulated gestures. Reference: https://chromium.googlesource.com/chromium/src/+/180fa05bfc1bb421077f1b77c980c6835be19461/chrome/android/java/src/org/chromium/chrome/browser/customtabs/CustomTabIntentDataProvider.java . This extension is not a stable AndroidX contract; validate with Brave and Chrome, including on/off and scroll after expansion.

## Acceptance and remaining shared gaps

Full Android compilation, lint, JVM contrast tests, device tests and actual light/dark previews are mandatory; visual approval remains pending. The .14 API resolves contextual typography and geometry gaps identified in .13; the floating tab geometry and shared motion/material internals intentionally remain the library's implementation. Do not fork optics or copy the library. No arbitrary new palette, no screenshots presented as final before actual capture.

## Historical documentation

# Orbit — Spatial contextual (Artefact Foundation)

Official shared source: NOUS Design System main, Artefact Foundation. This supersedes the historical Material/Haze specification. Use the remote published components, ClearType and ClearColors. The three existing destinations and all routing/settings behavior remain intact. GlassStage supplies app-owned backdrop, GlassTabs floats above scroll content, panels keep content legible. Product-specific field, action, and selection composition delegates to shared controls; gaps use themed Compose primitives without duplicating optical rendering.

LinkToolsActivity remains a transparent contextual Android activity isolated from the main task. Use GlassSheet with a legible clean/solid fallback over another app's Custom Tab; Backdrop cannot capture a different activity's browser pixels. Preserve all existing actions and validation, including Back and QR. Orbit Dock remains browser-owned RemoteViews (native XML), with the published palette, not Compose or a WebView. Do not resurrect Orbit Host.

Acceptance: authenticated paired Maven provenance, full CI, existing routing tests, Android instrumented task-isolation test, real light/dark screenshots, large text and keyboard, Brave/Chrome fullscreen and adaptive Dock, Back, disabled controls, selectors, rule editing and backup. Do not claim visual approval until evidence exists.

## Historical specification (superseded)

﻿# NOUS-Orbit UI integration

Orbit consumes the shared NOUS Design System as the source of visual identity. Theme, palette, typography, shapes, spacing, elevation, motion and glass behavior are owned by `NousTheme`, shared tokens and shared components. Product code owns browser discovery, preference persistence, Android role requests and intent dispatch.

## Integration

- Root Compose content is wrapped with `NousTheme`.
- Use `NousColors`, `MaterialTheme.typography`, `NousSpacing`, `NousShapes`, `NousElevation` and shared components for all visual decisions.
- Glass is rendered only through `NousScaffold` / `NousGlassHost` and `NousGlassSurface`; consumers must not import Haze or tune optical parameters.
- The shared library currently requires minSdk 31. Orbit therefore declares minSdk 31 while using the library.
- During local development, enable the sibling composite build with `-PnousLocal=true`. Production uses the pinned `com.felipeserver.nous:designsystem:0.1.0` coordinate after the artifact is available to the build.

## Orbit screen composition

The settings screen remains product-specific composition built from shared foundations and Material 3 controls under `NousTheme`. Browser selection, default-browser status, Custom Tabs preferences and the test action remain Orbit behavior. Ordinary settings cards stay solid; reserve glass for floating navigation or controls with a real backdrop.

The app does not currently contain the separate adjustable “navigation glass” screen shown in earlier design references. If introduced, it must call the shared glass API and map its stored accessibility preference to `NousTheme(reduceTransparency = …)`; optical profiles remain centrally owned by the Design System.

## Accessibility and validation

Preserve minimum 48dp interaction targets, localized labels, semantic state and scrolling at large font sizes. Reduced transparency uses the shared opaque fallback. Validate the local integration with `py -3 .nous-harness/nous_check.py --build --local`; optical rendering requires a hardware device on API 33+.
