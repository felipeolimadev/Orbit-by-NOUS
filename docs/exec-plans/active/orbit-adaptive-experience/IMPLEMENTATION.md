# Orbit Adaptive Experience

Owner approved the conceptual plan: one adaptive partial tab option, simpler site personalizations and contextual editing. Source and development prerelease only; device and visual validation remains required.

- Existing FULL/ASK/default behavior remains; BOTTOM and SIDE decode to ADAPTIVE in global and v1 rule storage. Existing IDs, order, scope, path, provider and enabled state are preserved; new saves write the canonical mode. No destructive storage migration.
- Adaptive passes initial height 70%, width 65% and 600 dp breakpoint via AndroidX Browser 1.8.0. Browser decides support/layout and may use a full tab. No provider guarantees or forced density changes.
- My sites: default summary, simplified list, solid shared NousSheet editor, link/domain extraction without saving query/fragment, browser and presentation dropdowns, optional scope/path/paused controls, duplicate rejection, overlap explanation with explicit priority choice. Existing first-match behavior retained. Priority management is behind an advanced toggle. Existing site rules are not silently broadened; new sites include subdomains unless changed.
- Contextual Orbit Actions use the same editor with host only; existing host-wide rules are editable, more specific rules remain intact. No automatic creation without saving. Ask chooser selects provider and presentation, preserves in-memory token expiry/revalidation. No new permissions, network access or URL logs.
- Use shared NOUS components and tokens from the pinned Design System; no local shared-component fork.
- APK gate includes new site editor class and adaptive/personalization resource IDs.
- Tests: legacy modes, pasted link handling, overlap/priority and storage round-trip tests added. Physical browser behavior, keyboard, back/dismiss, TalkBack, landscape, RTL, large fonts, contrast and existing device migration are pending. CI profiles: run validated/full for compilation/unit tests/lint; instrumentation APK compilation does not execute tests.

References: https://developer.chrome.com/docs/android/custom-tabs/guide-partial-custom-tabs ; https://developer.android.com/reference/androidx/browser/customtabs/CustomTabsIntent.Builder

The shared workflow retains fast as the normal push default. A trusted main push whose commit message contains `[full]` selects full for this change; manual profile options and repository_dispatch behavior are unchanged. The contextual editor uses the same content in its private activity rather than a modal over the browser; the My sites list uses the shared modal sheet. The app retains English strings, existing global FULL default and chosen browser.
