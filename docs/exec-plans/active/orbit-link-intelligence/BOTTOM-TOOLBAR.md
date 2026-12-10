# Orbit Dock — Custom Tabs secondary toolbar proposal

Status: concept only; owner requested planning before selecting functions. Keep the approved app UI and existing copy-only opt-in toolbar untouched for now.

## Technical boundary

Use AndroidX Browser 1.8.0 CustomTabsIntent.Builder.setSecondaryToolbarViews(RemoteViews, int[], PendingIntent). It is a browser-owned secondary toolbar, not an app WebView, overlay or arbitrary Compose surface. It can be ignored, constrained, moved or hidden by the provider; no guarantee of matching the app's floating navigation or Liquid Glass. Do not add overlay permission, AccessibilityService or a WebView. Browser navigation/back/forward/reload cannot be implemented as arbitrary web controls via this API. Do not promise them.

## Candidate layout

Solid NOUS material, compact native RemoteViews row, minimum 48dp touch targets, icons plus short accessible labels where supported. Prefer four actions with an overflow only if needed:
- Copy clean link
- Share clean link
- Read later in Folio (conditional if installed)
- More: open with, personalize site, link tools / QR

Alternate configuration: Copy / Read later / Open with / More. Owner selects final action order, labels and icon assets before implementation. For narrow screens and large fonts use fewer visible actions and the existing browser custom menu as fallback. Dark/light palette derived from approved NOUS resources; avoid glass or custom blur. Browser controls height and placement.

## Action security

RemoteViews click IDs are a closed allowlist. One explicit mutable PendingIntent with unique identifier targets the private OrbitActionActivity; browser fill-in supplies the current URL and clicked view ID (EXTRA_REMOTEVIEWS_CLICKED_ID). Reject unknown IDs, stale/missing URL, unexpected action, disabled settings or invalid HTTP(S); no arbitrary extras or component forwarding. Use fresh explicit intents only. No URLs in the token or logs. Never silently use the initial page URL when the current one is missing. Folio stays optional; no unconditional external app launches. Separate the toolbar enable switch from action selection only after owner approval.

## Validation

Test Chrome, Firefox, Edge, Brave, Samsung Internet, narrow/wide windows, full/adaptive, light/dark, rotation, IME, 200% text, TalkBack, menu fallback, URL after in-tab navigation, invalid/expired/duplicate actions. Verify no extra permissions, no network, no new persistent history. Capture actual device screenshots before approving visual implementation. If a browser ignores RemoteViews, retain the browser's own controls and menu actions. The existing toolbar is not expanded in this commit.

Official API: https://developer.android.com/reference/androidx/browser/customtabs/CustomTabsIntent.Builder#setSecondaryToolbarViews(android.widget.RemoteViews,int[],android.app.PendingIntent)

## Experience Refinement — implementation candidate

The four-action native RemoteViews row is now implemented: Copy, Share, Folio (or Open with when unavailable), More. The browser menu also contains Orbit Actions opening the contextual link tools UI. Both menu and dock are requested by one opt-in preference; legacy enabled copy toolbar migrates to the unified switch. Enhanced sessions connect on demand and wait at most 800ms before falling back to a fresh tab; no speculative URL is sent. Closed clicked-ID mapping rejects unknown IDs; validate current HTTP(S) URL and preference before dispatch. No overlay or WebView. Text-based RemoteViews are used initially for native rendering and accessibility; actual visual behavior depends on browser. Physical Brave and Chrome validation remains mandatory; no claim that a particular browser displays the dock. See https://developer.android.com/reference/androidx/browser/customtabs/CustomTabsIntent and https://developer.chrome.com/docs/android/custom-tabs/guide-interactivity.
