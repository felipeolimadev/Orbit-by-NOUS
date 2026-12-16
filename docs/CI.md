# GitHub Actions APK

Main pushes and manual dispatch use JDK 21, Android API 37 and the exact committed immutable private NOUS Maven package. FAST publishes the signature-verified APK before tests and lint; validated/full retain their pre-publication gates. Instrumentation APK compilation is full only. Device instrumentation execution is separate. The APK identity gate inspects the actual package/version, DEX class definitions, embedded commit and library markers, resources, and certificate. Actions uploads the raw APK (14 days) and a separate reports archive. The rolling main prerelease records exact built commit, APK, checksums, signing report and build-info.json. Stable releases remain owner-approved.

## Build identity

CI versionCode = run_number * 1000 + run_attempt, versionName = 1.0.0-ci.<run>.<attempt>. Reruns of older workflow runs are not newer than later run numbers. The source SHA is the exact workflow event SHA, verified against main before building; CI cannot update the lock. Home shows the version; Settings > About Orbit shows the build, full source SHA and Design System version/SHA. Local builds are labeled local.

## Historical signing initialization (superseded)

The following is historical only. Current builds use the existing unified NOUS signing contract; do not initialize or rotate signing keys.

The previous pipeline used an ephemeral runner debug key. A new persistent key cannot update an existing installation signed by a different key. Do not uninstall automatically; the owner should preserve any needed settings. Reuse an existing compatible signing key if available. CI reads ORBIT_CI_SIGNING_BUNDLE, or existing ANDROID_CI_SIGNING_BUNDLE / ANDROID_CI_KEYSTORE_BASE64 and ANDROID_CI_KEYSTORE_PASSWORD. Bundle JSON contains keystore_base64, password, alias and type (PKCS12 or JKS, same key/store password). Never commit or print secrets. Only the initialization commit or explicit manual initialize_signing input can create a missing key; the existing NOUS_PACKAGES_TOKEN must be authorized to inspect and create repository Actions secrets. If unavailable, provision the bundle securely in repository Settings > Secrets and variables > Actions. Never replace existing secrets or rotate a missing key. Once a managed release exists, publication compares its certificate to prior managed releases and fails on changes. Temporary signing material stays in runner temp with restrictive permissions and is removed even on failure. This procedure does not recover the old ephemeral key. No claim of upgrade compatibility until tested with matching certificates.

## Dependency and evidence

Use NOUS_PACKAGES_USER and NOUS_PACKAGES_TOKEN with upstream repository, Actions and package read access; pin verification fails closed. Never use a local dependency fallback. The new APK identity and signing configuration requires successful CI evidence before claiming operational status.

## Final artifact signing

Build 13 compiled and produced a valid v2-signed APK with certificate DN CN=Orbit CI, O=NOUS. Its archived original-signing report used the newer apksigner scheme-specific label "V2 Signer: certificate SHA-256 digest:" instead of "Signer #1 certificate SHA-256 digest:". The old verifier did not recognize this format. A redundant second signing attempt failed because apksigner consumed two password lines from a single-line file. The pipeline now records the original Gradle-signed APK certificate and verifies its exact SHA-256 against the existing persistent keystore fingerprint, without re-signing. The verifier accepts numbered and scheme-specific formats, requires an explicit single signer for scheme-specific reports, rejects conflicting digests, and ignores source stamps/public keys. Regression tests include the actual Build 13 report format. No key rotation or verification bypass. Gradle build-output cache remains disabled during validation; dependency caching remains enabled.

## Artefact Foundation
The published immutable `com.nous:designsystem` and `com.nous:backdrop` pair replaces the old Maven group. The lock verifies official main ancestry, exact library/Gradle tree identity and successful publication provenance, plus both POM coordinates and metadata. A separate authorized reviewed commit updates the pin; CI never writes it. A docs-only advance in main does not require republishing. Use full CI for migration and separately validate device tests.
