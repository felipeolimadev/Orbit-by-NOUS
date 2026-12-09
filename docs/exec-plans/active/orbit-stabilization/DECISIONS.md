# Decisions

- 2026-12-09: Preserve current untracked workspace configuration and AGENTS backup; do not overwrite or clean them.
- 2026-12-09: Start with read-only parallel audits before overlapping implementation.

- 2026-12-09: Keep the original preference storage name/key schema and use coroutine DataStore rather than RxJava.
- 2026-12-09: Prefer explicit Custom Tabs dispatch only; unavailable selection falls back deterministically to another validated provider without changing the persisted selection. No unrestricted or full-browser fallback.
- 2026-12-09: Keep URL cleaning opt-in and conservative; preserve ambiguous and sensitive fields.
- 2026-12-09: Sequential file ownership for the external candidate; no independent subagents or review claimed. Owner authorized direct commit to main; release/publication remain prohibited.
