# Native app discovery correction

Owner screenshots show Instagram, X and TikTok presets without native mode. The old preset check required an installed app to handle the exact HTTPS domain root; Android apps can register narrower hosts or paths. Separate installation discovery (known package, visible and enabled, not a browser/router) from real URL capability. Use known host-bound packages alongside unscoped Android results in the chooser and validate the real URL with a package-scoped ACTION_VIEW query. Never launch an unrelated app, force its launcher, rewrite URLs or assume support. Existing fallback and chooser behavior remain. Rule editor may suggest installed known packages for domain/prefix rules without claiming all links are handled. Work-profile/clone apps outside the visible Android profile may remain unavailable.

Tests: host aliases, subdomains and deceptive suffixes; existing native rule and fallback tests. Physical test: install Instagram, X, TikTok, reopen presets, choose native and save; open real post/profile/video URL, unsupported URL, disable/remove app and verify chooser/fallback. No new permissions or package enumeration. Actual device confirmation pending.

Also fix the existing LinkToolsActivity compilation error (FolioBridge expects Uri, not String).
