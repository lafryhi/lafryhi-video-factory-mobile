# RC1 Open Issues

Date: 2026-07-19

No blocking issues found within the executed RC1 scope.

## Open By Severity

### Medium

- Release signing is still demo-oriented and uses the debug signing config.
- File: `app/build.gradle.kts`
- Impact: acceptable for Build Week, not suitable for production distribution.

### Low

- The debug export bootstrapper still attempts controlled `/sdcard/Download/LAFRYHI_Test` locations before falling back to bundled assets when permission access fails.
- File: `app/src/main/java/com/lafryhi/videofactory/media/DebugExportBootstrapper.kt`
- Impact: the RC1 flow still exports successfully, but the external demo-asset cache path remains a limitation.

### Low

- No unit test sources are present, so `testDebugUnitTest` completes with `NO-SOURCE`.
- Impact: runtime verification exists, but automated unit coverage is still absent.

### Low

- Informational lint warnings remain for dependency freshness, resource usage, and icon guidance.
- Impact: non-blocking for Build Week.

## Not Open

- `FATAL EXCEPTION`: not observed in the executed RC1 scope.
- App-level ANR: not observed in the executed RC1 scope.
- Export failure: not observed in the executed RC1 scope.
- Share Sheet failure: not observed in the executed RC1 scope.
- MP4 playback failure: not observed in the executed RC1 scope.
