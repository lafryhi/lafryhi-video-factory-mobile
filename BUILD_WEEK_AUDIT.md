# Build Week Audit

Project: `LAFRYHI Video Factory Mobile`

Historical audit notes. The final submission pack now includes the files that were missing at the time of this audit.

## Working

- Android app opens with a Compose-based navigation shell.
- Main screens exist for Home, Storyboard, Audio, Settings, Preview, Export, and About.
- The storyboard accepts up to 30 images and keeps them in an editable order.
- Scene controls exist for enable/disable, reordering, and delete.
- Voice narration, optional background music, and export folder selection are present.
- The preview and export flows are implemented around the local project state.
- Media3-based export support is already in the codebase.
- A release build path exists and the project has prior successful RC1 validation in `TEST_REPORT.md`.
- The app is configured as a local-processing workflow rather than a cloud-dependent workflow.

## Partially Working

- The user-facing language is still mixed in places that are hardcoded in Kotlin and should be moved fully into Android string resources.
- The app has a usable demo path, but it still benefits from clearer English-only presentation text for judges.
- The landing page and submission pack now exist in the repository; this audit is kept as a historical snapshot.
- The project status and submission documentation were later aligned in the final submission pack.

## Missing

All items previously listed here are now present in the repository or the final submission bundle:

- `build-week-submission/PROJECT_SUBMISSION.md`
- `build-week-submission/DEMO_SCRIPT.md`
- `build-week-submission/DEMO_RECORDING_CHECKLIST.md`
- `build-week-submission/SCREENSHOT_PLAN.md`
- `build-week-submission/JUDGING_PITCH.md`
- `build-week-submission/FAQ.md`
- `build-week-submission/landing-page/`
- `OPENAI_USAGE.md`
- `SECURITY_REVIEW.md`
- `BUILD_WEEK_STATUS.md`
- Root `.gitignore`

## Risks

- Release signing currently uses the debug signing config, which is acceptable for demo work but not a final production signing strategy.
- Several UI strings were originally hardcoded in Kotlin, which increases localization drift risk until the resources cleanup is complete.
- The export flow depends on device storage permissions and media availability, so demo devices should be prepared carefully.
- The repo already contains generated artifacts and logs, so accidental commits remain a risk until ignore rules are in place.

## Recommended Demo Flow

1. Open the app on the Home screen.
2. Start a new storyboard project.
3. Add test images or sample photos.
4. Reorder a scene and toggle one off to show the timeline controls.
5. Open Audio and choose a voice file, optional music, and an export folder.
6. Review the Settings screen to show aspect ratio, resolution, motion, and fill options.
7. Open Preview to show the staged result.
8. Run Export and show the success result, then open or share the final MP4.
