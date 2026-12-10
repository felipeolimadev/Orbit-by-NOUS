# Experience Refinement

- Remove BROWSER enum; legacy global/rule/backup BROWSER values read as FULL. Preserve native explicit target, order and settings. No automatic native routing.
- Exclude fe.linksheet and its package variants from candidate routing. Other third-party link routers may still need inspection; cannot guarantee every browser is a real renderer from service discovery alone.
- Orbit Actions/Dock single setting; enhanced session request even without warmup or adaptive mode. RemoteViews row and menu fallback, More opens existing tools. Browser controls display and returns current URL; Android share to Orbit is the fallback. No new permissions or overlay. Existing raw URL validation retained.
- Browser compatibility per browser in selector, no stand-alone settings entry; version-specific local manual observations. No automatic claim that optional features work. Diagnostics timing measures dispatch, not page load. Enable actions before testing menu/dock.
- Popular sites: 11 local presets, known package visibility queries, installed compatible app selection, explicit save atomically adds domain aliases and subdomain scopes. Existing overlapping/paused rules are never changed silently; edit them individually. Actual target revalidated at dispatch. No network icons; installed app icon when available.
- Hide standalone tools Home shortcut, retain contextual actions and Android share target. README and EN/PT-BR updated. New APK gate markers and regression tests.
- Pending: full CI, actual Brave/Chrome menu/dock and native app tests on physical device, accessibility, visual review, and emulator boot/instrumentation. Manual compatibility observations not exported in settings backup. Existing emulator failure is independent.

Prior build 31 device workflow: API 31 actually ran six tests successfully. API 35 failed before emulator startup resolving AGP 9.4.1, not on a test. Added read-only Gradle dependency caching and one bounded retry for resolution failures, keeping the same pinned AGP and Design System. The new run must establish its own results.
