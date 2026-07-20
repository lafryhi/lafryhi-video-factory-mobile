# Known Issues

Date: 2026-07-19

## Non-Blocking Issues

### 1. Demo-Oriented Release Signing

- File: `app/build.gradle.kts`
- The release build currently uses the debug signing config.
- Impact: acceptable for Build Week demo work, not acceptable for production release distribution.

### 2. Debug Demo Paths

- File: `app/src/main/java/com/lafryhi/videofactory/media/DebugExportBootstrapper.kt`
- The debug export bootstrapper still uses hardcoded `/sdcard` demo paths.
- Impact: stable for the controlled demo flow, but not ideal for general-purpose production code.

### 3. Informational Lint Warnings

- File group: `app/src/main/res`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`
- Remaining warnings include resource-unused notes, dependency update suggestions, icon shape guidance, and an obsolete SDK lint note for `allowBackup`.
- Impact: non-blocking for the demo, but worth addressing later.

### 4. No Unit Tests Present

- `testDebugUnitTest` completed with `NO-SOURCE`
- Impact: runtime verification was done manually on the emulator, but automated unit coverage is still absent.

## Issues Fixed in This Pass

- Negative padding crash in `UiKits.kt`
- Notification posting guard in the export foreground service
- Storyboard string formatting mismatch
- Manifest launcher icon wiring

## Summary

Nothing in the remaining issue list blocks Build Week submission.
