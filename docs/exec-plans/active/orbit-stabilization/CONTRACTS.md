# Contracts

Pending Architecture Lead audit. No shared implementation contracts accepted yet.

## Stabilization candidate contracts
- NousApplication owns AppContainer; applicationContext and one process-wide Preferences DataStore delegate; existing filename and keys retained. Immutable OrbitPreferences, Flow and suspend writes; one snapshot per redirect.
- MainViewModel uses factory and StateFlow<OrbitUiState>; observable failure, retry and bounded loading transitions.
- Providers require enabled/exported Custom Tabs service and browsable HTTPS handler, deduplicate and sort deterministically; exclude Orbit. Validate actual URL against the chosen package.
- Incoming ACTION_VIEW only, hierarchical HTTP(S) URI with valid host; reject malformed syntax, userinfo and raw Unicode hostnames. Fresh explicit-package Custom Tabs intent; no forwarded extras, selector, ClipData or grants; no unrestricted fallback or CLEAR_TASK.
- Cleaning opt-in; preserve untouched raw query and fragments, ambiguous names and recognized signed/authentication patterns. Unknown proprietary signature formats remain a limitation.
- Latest in-flight redirect wins; no durable pending links. If no provider, open settings without URL and ask user to reopen the link. Launch failures fail closed.
