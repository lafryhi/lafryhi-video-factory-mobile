# Functional Test Report

Date: 2026-07-19

## Test Environment

- Device: `emulator-5554`
- Physical Samsung device present: not used
- Scope: emulator-only verification

## Build Tests

- `.\gradlew.bat --no-daemon clean` -> passed
- `.\gradlew.bat --no-daemon testDebugUnitTest` -> passed, `NO-SOURCE`
- `.\gradlew.bat --no-daemon lintDebug` -> passed
- `.\gradlew.bat --no-daemon assembleDebug` -> passed
- `.\gradlew.bat --no-daemon assembleRelease` -> passed

## Runtime Checks

- App installed on the emulator successfully
- App launch reached the main UI
- Launcher icon was visible in the app drawer
- No `FATAL EXCEPTION` occurred during the final pass
- No `Padding must be non-negative` crash was reproduced
- Export flow completed successfully

## Export Verification

- Triggered via `RUN_TEST_EXPORT=true`
- Foreground export service started
- Export completed successfully
- Output recorded in MediaStore:
  - `content://media/external/video/media/53`
  - file name: `LAFRYHI_Video_Factory_20260718_221934.mp4`
  - size: `3928072 bytes`
  - relative path: `Movies/LAFRYHI Video Factory/`

## Screenshot Evidence

- `artifacts/final-audit/screenshots/launcher-icon.png`
- `artifacts/final-audit/screenshots/app-running.png`
- `artifacts/final-audit/screenshots/export-success.png`

## Notes

- Some system apps on the emulator logged ANR events during the session, but no app-level ANR attributable to `com.lafryhi.videofactory` was observed in the final audit pass.
- `testDebugUnitTest` had no source files, so there is still no unit test coverage in the repository.

## Functional Verdict

Core user flows required for the Build Week demo worked successfully in the final audit pass.
