# Integrated intelligent links candidate

Implemented together for one final main commit:

- P0: preserved prior provider discovery, strict WebUrlPolicy, immutable preference snapshot, existing keys/defaults, explicit package launch and permissionless manifest.
- P1: one bounded, process-scoped provider/session; warmup opt-in, no mayLaunchUrl, cached session reused for browser-owned minimized-tab continuity, package-change/death/timeout cleanup. Full tabs do not wait on cold binding; partial tabs can asynchronously wait at most 400 ms for session connection. Capability UI distinguishes discovered service and connection state; optional browser behavior remains unknown.
- P2: ordered exact-host/subdomain and raw path-boundary rules, conservative ambiguous-path handling, normalized IDN rule input, versioned DataStore rules and atomic updates, duplicate ID/matcher rejection, explicit missing-provider fallback only to a validated configured global target; otherwise in-memory private chooser. Single token expires in 60 seconds; newest redirect invalidates prior token. No URL on disk or in chooser extras.
- P3: full/bottom/side/ask, partial sizing based on available window dimensions, opt-in standard 220ms transition honoring animator setting, browser-owned minimization only. No claim of forcing minimize.
- P4: opt-in copy/share clean current link, open with chooser, confirm/create host rule; explicit private mutable PendingIntent only to receive browser-provided current URL, unique identifier, validated HTTP(S), no forwarded extras/grants, no stale original fallback. Sensitive clipboard preview on API33+. Optional native RemoteViews copy toolbar. No Compose or Haze in browser chrome.
- P5: Home/Rules/Settings use shared NousScaffold, NousNavigationBar floating layer, solid large-font NousTabBar fallback, NousCard, NousButton, NousTextField, NousDialog, NousSettingsGroup/Switch and NousIcons; labels in resources. Existing components suffice; no central DS component addition.

## Evidence

The exact RoutingPolicy.kt and DispatchPolicy.kt Git blobs were reconstructed locally and SHA-1 checked (9eddb7cf8771235b32a6332da8ed006721efd8a5 and e9241612c26d4229cfb4b17e05b4d1c2a887d08e). The RoutingPolicyTest.kt Git blob 901b9f6c345b98febf3bc3b33be7b9d2657e4a17 was run using the standalone Kotlin compiler with equivalent assertion functions in place of JUnit imports/annotations. All 21 assertions passed. This is isolated JVM evidence, not a full Gradle/JUnit or Android build.

Added device tests for Android org.json rule roundtrip, legacy default, duplicate matchers/IDs and invalid data. They have not been executed. Android compilation, lint, signing, CI publication, instrumentation, timing, browser capability verification, accessibility and owner visual approval remain unverified for this integrated candidate. The native secondary toolbar and minimized/partial behavior need real-device testing. No new app permissions or external analytics. No stable release.

## Device checklist

1. Verify default-role discovery and explicit provider routing on the Poco with at least two installed Custom Tabs browsers.
2. Test exact host, include-subdomains, path boundaries, precedence, edit/disable/delete, missing target, ask and rapid links; rotate chooser and cancel.
3. Test warmup enabled/disabled, cold vs warm, disconnect and package update, full/bottom/side requests and browser-owned minimization. Measure timings without raw URLs.
4. Test all four menu actions and secondary copy toolbar, current URL after navigation, missing/invalid data, revoked settings, multiple tabs, process death and back stack.
5. Test light/dark, 200% font, TalkBack, RTL, keyboard, reduced animations and glass fallback. Verify merged manifest and no URL logs/persistence. Record provider version and feature evidence separately.
