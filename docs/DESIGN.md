# NOUS-Orbit UI integration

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
