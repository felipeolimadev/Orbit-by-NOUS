# Findings

Pending initial audit results. Historical findings will be revalidated against current source before acceptance.

## Candidate findings
The inspected baseline mixed RxJava and suspend/Flow APIs, referenced incorrect nested types, used missing string resources and invalid Compose calls, performed synchronous preference and browser discovery reads in redirect, rebuilt decoded queries, and allowed unrestricted ACTION_VIEW fallback with CLEAR_TASK. The source manifest had no permissions and allowBackup=false. Existing Gradle settings require local composite substitution or a configured package registry for the pinned NOUS library; exact cause of earlier wrapper failure remains unverified. The candidate addresses these source issues without claiming an Android build.
