# Demo Assets Audit

Date checked: `2026-07-19`

## Files Used

### Images

- `build-week-submission/DemoAssets/Images/hero-home.png`
- `build-week-submission/DemoAssets/Images/og-preview.svg`
- `build-week-submission/DemoAssets/Images/favicon.svg`
- `build-week-submission/DemoAssets/Images/home-screen.png`
- `build-week-submission/DemoAssets/Images/storyboard-loaded.png`
- `build-week-submission/DemoAssets/Images/audio-selected.png`
- `build-week-submission/DemoAssets/Images/image-picker.png`
- `build-week-submission/DemoAssets/Images/music-picker.png`
- `build-week-submission/DemoAssets/Images/share-open.png`
- `build-week-submission/DemoAssets/Images/export-running.png`

### Audio

- `build-week-submission/DemoAssets/Audio/voice.mp3`
- `build-week-submission/DemoAssets/Audio/voice_long.mp3`
- `build-week-submission/DemoAssets/Music/music.wav`
- `build-week-submission/DemoAssets/Music/music_low.wav`

### Export

- `build-week-submission/DemoAssets/Export/sample_export.mp4`
- `build-week-submission/DemoAssets/FinalVideo/final_demo.mp4`

## Files Not Used For Recording

- `build-week-submission/DEMO_RECORDING_CHECKLIST.md`
- `build-week-submission/DEMO_SCRIPT.md`
- `build-week-submission/SCREENSHOT_PLAN.md`
- `artifacts/invalid_audio.mp3`
- Other legacy `artifacts/*.xml` dumps that were part of debugging, not the live demo

## Duplicates

- `build-week-submission/screenshots/01-home.png` and `build-week-submission/landing-page/assets/hero-home.png` show the same home-screen state in different packaging contexts.
- `app/src/main/assets/test_media/voice/voice.mp3` and `artifacts/rc1_device_assets/voice.mp3` are duplicate narration variants.
- `app/src/main/assets/test_media/music_optional/music.wav` and `artifacts/rc1_device_assets/music_low.wav` are duplicate music variants.
- Several `artifacts/` images capture adjacent UI states from the same flow, so only one image from each step is needed for recording.

## Organization Suggestions

- Use `DemoAssets/Images` as the only working folder for recording prep.
- Prefer `DemoAssets/Audio` and `DemoAssets/Music` over the raw `artifacts` audio copies.
- Keep `DemoAssets/Export` for sample outputs and `DemoAssets/FinalVideo` for the final render.
- Leave `Recording/` for raw screen-recording outputs if you capture multiple takes.
