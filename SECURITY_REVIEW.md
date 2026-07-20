# Security Review

## What Was Checked

- API keys
- Tokens
- Passwords
- Signing files
- Service account files
- Google configuration files that should not be published
- Local build artifacts and generated output
- Hardcoded sensitive paths

## What Was Found

- No runtime API keys or cloud credentials were found in the app sources.
- The project uses the debug signing config for release signing in `app/build.gradle.kts`.
- The repository root was missing a dedicated `.gitignore` before this pass.
- Generated build artifacts and logs were present in the workspace.

## What Was Fixed

- Added a project-level `.gitignore`.
- Excluded Gradle output, Android build output, IDE metadata, logs, artifacts, and common keystore extensions from Git.
- Set `android:allowBackup="false"` because the app does not rely on local backup/restore data.
- Added a runtime notification permission guard so the foreground export path does not crash when notifications are unavailable.

## What Must Not Be Uploaded

- `local.properties`
- `*.jks`
- `*.keystore`
- `*.p12`
- `*.pem`
- `artifacts/`
- `build/`
- `.gradle/`
- `.idea/`
- Generated logs

## Remaining Risks

- The release signing setup is still a demo-oriented local configuration.
- If real cloud integration is added later, the key management layer must be reviewed again before any public release.
- Device-side media paths and output locations should continue to be treated as user data and not committed.
