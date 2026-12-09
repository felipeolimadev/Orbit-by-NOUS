# NOUS-Orbit — Design Specification (DS-001)

Single-screen Material 3 settings interface. Package `com.nous.customtabs`, launcher label **"Orbit"**, screen title **"NOUS - Orbit"**.
Register: **product** (settings UI — design serves the task; familiarity over surprise).
Stack constraints: Kotlin, Jetpack Compose, Material 3, Dynamic Color (Android 12+), `enableEdgeToEdge()`, Haze frosted glass, dark mode, WCAG AA, zero network permission.

---

## 1. Design Tokens

### 1.1 Color — dynamic-color strategy

| API level | Strategy |
|---|---|
| 31+ (Android 12+) | `dynamicLightColorScheme(context)` / `dynamicDarkColorScheme(context)` from wallpaper. **All composables reference `MaterialTheme.colorScheme` roles only — never hardcoded hex.** |
| 26–30 | Static fallback scheme below, generated from brand seed `oklch(0.550 0.095 180)` (oxidized teal). Applied by `isSystemInDarkTheme()`. |
| Dark mode (all) | Always follows system; **no in-app theme toggle** (not in spec). The "Color Scheme" segmented control in §3.3 configures the *Custom Tab's* color scheme, not the app theme. |

**Static fallback — light** (contrast vs `surface` verified ≥ 4.5:1 for all text pairs):

| Role | Hex | Role | Hex |
|---|---|---|---|
| primary | `#007A6B` | onPrimary | `#FFFFFF` (5.26:1) |
| primaryContainer | `#BFE8DF` | onPrimaryContainer | `#00211B` (12.83:1) |
| secondaryContainer | `#CEE4DD` | onSecondaryContainer | `#112621` (11.92:1) |
| surface | `#FFFFFF` | onSurface | `#080F0D` (19.36:1) |
| surfaceContainerLow | `#F3F8F7` | surfaceContainer | `#EBF2F0` |
| surfaceContainerHigh | `#E1EAE8` | onSurfaceVariant | `#4F5B58` (7.07:1) |
| outline | `#697572` (4.79:1) | outlineVariant | `#CED6D4` |
| error | `#B3261E` | onError | `#FFFFFF` |
| errorContainer | `#F9DEDC` | onErrorContainer | `#410E0B` (12.77:1) |

**Static fallback — dark**:

| Role | Hex | Role | Hex |
|---|---|---|---|
| primary | `#96DECF` | onPrimary | `#001C17` (11.58:1) |
| primaryContainer | `#07453C` | onPrimaryContainer | `#C3E7DF` (8.21:1) |
| secondaryContainer | `#223832` | onSecondaryContainer | `#C4DED6` (8.79:1) |
| surface | `#0A1110` | onSurface | `#E2EAE8` (15.60:1) |
| surfaceContainerLow | `#111A18` | surfaceContainer | `#1C2724` |
| surfaceContainerHigh | `#273331` | onSurfaceVariant | `#A3ADAB` (8.29:1) |
| outline | `#697572` (3.99:1, non-text) | outlineVariant | `#323D3B` |
| error | `#FFB4AB` | onError | `#690005` |
| errorContainer | `#93000A` | onErrorContainer | `#FFDAD6` (7.24:1) |

Error roles reuse the M3 baseline (standard, no derivation needed). Status semantics never rely on hue alone — every state carries a text label (§5).

### 1.2 Typography

System sans (Roboto) only — **no custom fonts, no display type** (product register). M3 baseline scale, fixed sp (no fluid sizing). Only the styles below are used:

| Style | Size / line | Weight / tracking | Usage |
|---|---|---|---|
| titleLarge | 22sp / 28sp | 400 / 0 | TopAppBar screen title "NOUS - Orbit" |
| titleMedium | 16sp / 24sp | 500 / 0.15sp | Card section titles |
| titleSmall | 14sp / 20sp | 500 / 0.1sp | Browser app name, preference row labels |
| bodyMedium | 14sp / 20sp | 400 / 0.25sp | Status text, empty-state messages |
| bodySmall | 12sp / 16sp | 400 / 0.4sp | Package name (onSurfaceVariant) |
| labelLarge | 14sp / 20sp | 500 / 0.1sp | Button labels, segmented-button labels |
| labelMedium | 12sp / 16sp | 500 / 0.5sp | Badges ("Custom Tabs", status badge) |

### 1.3 Spacing & rhythm (4dp grid)

| Token | Value | Usage |
|---|---|---|
| space-1 | 4dp | Gap between preference rows |
| space-2 | 8dp | Icon↔text gap, badge insets |
| space-3 | 12dp | Card internal vertical gap (title→content, content→button) |
| space-4 | 16dp | Screen horizontal padding, card content padding, section gap between cards |
| space-6 | 24dp | Top/bottom screen padding (plus insets) |

Heights: TopAppBar 64dp · browser row ≥56dp · preference row ≥48dp · buttons 48dp · app icon 40dp · leading card icon 24dp.

### 1.4 Shapes (M3 scale)

| Element | Shape |
|---|---|
| Cards | medium — **12dp** |
| Filled / Outlined buttons | pill (full corner) |
| Badge, status pill | pill |
| Segmented button | `SegmentedButtonDefaults.itemShape(index, count)` |
| Switch | M3 default (pill) |
| Browser rows | no background — selection shown by RadioButton only (avoids nested-card look) |

No shadows/elevation on cards — tonal separation via `surfaceContainer` only.

---

## 2. Layout Structure (single screen)

`enableEdgeToEdge()` + `Scaffold(containerColor = colorScheme.surface)`. One scrollable `Column` (browsers are few — **no nested LazyColumn**).

```
Scaffold
├─ R1 TopAppBar (pinned, transparent container)          ← HAZE CHILD (frosted)
│    title = "NOUS - Orbit" (titleLarge), inset: statusBars
└─ R2 content: Column(verticalScroll)
     .hazeSource(hazeState)                              ← HAZE SOURCE
     .navigationBarsPadding().padding(h = 16dp)
     ├─ R3 Default Browser Status Card                   gap 16dp
     ├─ R4 Target Browser Selector Card                  gap 16dp
     ├─ R5 Custom Tab Preferences Card                   gap 16dp
     └─ R6 "Test Custom Tab" OutlinedButton
```

- **R1 header**: `TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)` so content blurs beneath; `TopAppBarDefaults.windowInsets` (status bar) applies automatically.
- **R3 status card** (`Card`, surfaceContainer): `Row { Icon(Public, 24dp) · Column(titleMedium "Default Browser" · status Badge) }` → 12dp gap → `FilledButton` "Set as Default Browser" (`fillMaxWidth`, 48dp).
- **R4 browser card**: `titleMedium` "Target Browser" (16dp padding) → rows.
- **R5 preferences card**: `titleMedium` "Custom Tab Preferences" → segmented row → 4 switch rows.
- **R6 test action**: full-width below the cards, 16dp top gap.

---

## 3. Component Inventory (spec → Compose/M3)

### 3.1 §1 Default Browser Status Card
| Aspect | Component |
|---|---|
| Container | `Card` (12dp, surfaceContainer) |
| Status badge | M3 `Badge` — **Active** → `primaryContainer`/`onPrimaryContainer`, text "Active Default Browser"; **Inactive** → `errorContainer`/`onErrorContainer`, text "Not Set as Default"; **Loading** → `surfaceContainerHigh`/`onSurfaceVariant`, text "Checking…" |
| Primary action | `FilledButton` (48dp, fillMaxWidth, labelLarge) "Set as Default Browser" → `roleManager.createRequestRoleIntent(ROLE_BROWSER)` via `rememberLauncherForActivityResult`; fallback `Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS` |
| Recheck | ViewModel re-evaluates role on `ON_RESUME`; UI never polls. |

### 3.2 §2 Target Browser Selector
| Aspect | Component |
|---|---|
| Row | `ListItem` wrapped in `Modifier.selectable(role = Role.RadioButton)`, min 56dp |
| Leading | `Image(bitmap = drawable.toImageBitmap(), 40dp, contentDescription = null)` — real app icon from `PackageManager` |
| Headline | app name — `titleSmall` |
| Supporting | package name — `bodySmall`, onSurfaceVariant |
| Badge | M3 `Badge`, secondaryContainer/onSecondaryContainer, labelMedium, text "Custom Tabs" (subtle, non-interactive) |
| Trailing | `RadioButton` — single choice, **immediate persist to DataStore on click** (optimistic UI update) |

### 3.3 §3 Custom Tab Preferences Card
| Preference | Component | Default |
|---|---|---|
| Color Scheme (System/Light/Dark) | `SingleChoiceSegmentedButtonRow` + 3 × `SegmentedButton` with `SegmentedButtonDefaults.itemShape(i, 3)`; labels labelLarge | System |
| Show Page Title | `Row` (`Modifier.toggleable(role = Role.Switch)`) + `Text(titleSmall)` + `Switch(onCheckedChange = null)` | true |
| Auto-hide URL Bar on Scroll | same pattern | true |
| Show Share Button | same pattern | true |
| Strip Tracking Parameters | same pattern | false |

Whole row is the touch target (≥48dp); `Switch(onCheckedChange = null)` prevents double semantics — state flows row → ViewModel → DataStore.

### 3.4 §4 Quick Test Action
`OutlinedButton` (48dp, `fillMaxWidth`, labelLarge, optional `Icons.Outlined.OpenInNew` 18dp) "Test Custom Tab" → starts `RedirectActivity` with `https://example.com`. Enabled only when a browser is selected.

**Copy lives in `res/values/strings.xml`** (keys: `screen_title`, `status_active`, `status_inactive`, `status_checking`, `set_default`, `section_browser`, `badge_custom_tabs`, `pref_color_scheme`, `pref_show_title`, `pref_auto_hide`, `pref_share`, `pref_strip_tracking`, `test_tab`, `empty_browsers`).

---

## 4. State Matrix

| # | State | Trigger | UI result |
|---|---|---|---|
| 1 | Role check loading | First composition before `isRoleHeld` returns | Badge "Checking…" (neutral), button enabled |
| 2 | Default **active** | `ROLE_BROWSER` held (API 29+: `resolveActivity` fallback 26–29) | Badge "Active Default Browser" (primaryContainer); button stays **enabled** (re-request is idempotent) |
| 3 | Default **inactive** | Role not held | Badge "Not Set as Default" (errorContainer) |
| 4 | Role request denied/cancelled | `ActivityResult` = cancelled | **No UI change** — badge keeps last state; user can retry (no invented snackbar/error UI) |
| 5 | Browser list loading | PackageManager query in flight | 3 skeleton rows (surfaceContainerHigh blocks, 56dp) — no centered spinner |
| 6 | Browser list **empty** | No Custom Tabs-capable browser installed | Row with icon + "No supported browsers found" (bodyMedium) + "Install a browser that supports Custom Tabs." (bodySmall); test button **disabled** |
| 7 | List populated | ≥1 browser | Rows with exactly **one** RadioButton checked |
| 8 | Stale stored selection | Selected package uninstalled | Auto-fall-back to **first** browser in list; silent DataStore correction |
| 9 | Selection changed | Row click | RadioButton flips immediately; DataStore write async (optimistic) |
| 10 | No selection possible | Only in state 6 | All preference/test controls stay visible; test button disabled |

Disabled visual: M3 default disabled colors (onSurface @ 12% container, 38% content) — never a bespoke grey.

---

## 5. Accessibility Notes

- **Touch targets ≥ 48dp**: buttons fixed at 48dp height; preference rows `heightIn(min = 48dp)`; browser rows ≥56dp; `ListItem`/`SegmentedButton` keep Compose's `minimumInteractiveComponentSize` (48dp hit area) intact — never wrap in a smaller fixed size.
- **Semantics**:
  - Status badge: `Modifier.semantics { stateDescription = "Default browser: active" / "not set" }` — announces state once; icon is decorative (`contentDescription = null`).
  - Browser rows: `Modifier.selectable(selected, role = Role.RadioButton)` — TalkBack reads "Chrome, com.android.chrome, Custom Tabs, selected, radio button".
  - Preference rows: `Modifier.toggleable(..., role = Role.Switch)` on the row; `Switch(onCheckedChange = null)` so state is announced exactly once.
  - Segmented buttons: M3 exposes selected state natively; keep `SingleChoiceSegmentedButtonRow` semantics group intact.
  - App icons: `contentDescription = null` (name is adjacent text — no double announcement).
- **Contrast**: all text pairs verified ≥ 4.5:1 (§1.1); `outline` ≥ 3:1 as non-text boundary. Status is text + color (never color-only).
- **Order**: single-column layout → natural top-to-bottom traversal matches visual order.
- **Font scale 2.0**: everything is in a scrolling Column; badges and labels must wrap (`softWrap = true`), never truncate.
- **Motion**: no bespoke animation; rely on M3 defaults (switch/segmented ~100–200ms), which honor the system animator duration scale (reduced motion).
- **Dynamic color**: never verify state by hue — badges carry text; RadioButton carries shape + semantics.

---

## 6. Haze Usage Guidelines

**Placement (one source, one effect — subtle by construction):**
- `Modifier.hazeSource(hazeState)` → the scrolling content `Column` (the backdrop).
- `Modifier.hazeEffect(hazeState, style = …)` → **TopAppBar only** (R1). Cards stay solid `surfaceContainer` — blurring cards too is glassmorphism-as-default and costs a second blur pass per frame.
- App bar must use `containerColor = Color.Transparent` or nothing shows through.

**Modifier chain (Haze 1.x, artifact `dev.chrisbanes.haze:haze` + `dev.chrisbanes.haze:haze-materials`):**

```kotlin
val hazeState = rememberHazeState()
val hazeStyle = remember(colorScheme.surface) {            // remember: styles compare by identity
  HazeBlurStyle {
    blurRadius(20.dp)                                     // subtle — content readable, not milky
    colorEffects(listOf(HazeColorEffect.tint(colorScheme.surface.copy(alpha = 0.70f))))
    fallbackColorEffect(HazeColorEffect.tint(colorScheme.surface.copy(alpha = 0.85f)))
  }
}
// content Column:  .hazeSource(hazeState)
// TopAppBar:      .hazeEffect(hazeState, style = hazeStyle)   // hazeChild is deprecated → hazeEffect
```
(On Haze 2.x migrate to `Modifier.hazeBlur(input = HazeInput.Backdrop(hazeState), style = …)` — same placement.)

**API-level fallback (minSdk 26):**
- **API 31+**: real blur by default (hardware `RenderEffect`).
- **API 26–30**: blur is **disabled by default** → Haze draws a translucent **scrim** instead. The explicit `fallbackColorEffect` tint above makes that scrim predictable (matches the surface tone in light and dark). Do **not** opt into `blurEnabled(true)` on these levels — the RenderScript path is experimental, slower, and trails content by a frame.
- Visual contract: header must read as "frosted glass" on 31+ and as "tinted translucent bar" on 26–30; text contrast holds in both.

**Performance cautions:**
- Exactly **one** `hazeSource` and **one** `hazeEffect` node per screen; never inside list/row items.
- `remember` the state and style — do not rebuild `HazeBlurStyle` per frame.
- Do not animate blur parameters or attach progressive blur (overkill for a 64dp bar).
- `noiseFactor` stays at style default (subtle grain is intentional; setting 0 is acceptable if it reads as static on low-end devices).
- No blur behind full-screen content; radius ≤ 20dp.

---

## 7. Do Not (implementer guardrails)

- No `INTERNET` permission, no network calls, no new features beyond the 4 spec sections.
- No hardcoded colors in composables — `MaterialTheme.colorScheme` roles only (static values above exist solely for the 26–30 fallback theme).
- No nested scrolling containers, no per-browser cards, no modals/snackbars not in spec.
- No custom fonts, no gradient text, no decorative glass on cards.
- Screen title string = "NOUS - Orbit"; launcher label remains "Orbit".
