# LAFRYHI Video Factory

A native Android application that helps creators turn images, voice narration, and optional music into cinematic short videos with a storyboard workflow and local MP4 export.

## 1. Project Overview

LAFRYHI Video Factory is a focused Android editor for quickly assembling short-form videos from a sequence of images. The workflow is designed around storyboard-first editing, local audio selection, previewing the project state, and exporting an MP4 directly on device.

## 2. Key Features

- Import up to 30 storyboard images
- Reorder scenes and toggle scenes on or off
- Attach voice narration
- Add optional background music
- Choose project output settings
- Export a local MP4 file
- Keep the workflow simple for live demo and judging

## 3. Technology Stack

- Android
- Kotlin
- Jetpack Compose
- Android Media3
- Material 3
- Local file and media handling

## 4. How to Build and Run

### Requirements

- Android Studio
- Android SDK 36+
- A connected Android device or emulator

### Build

```powershell
gradlew.bat clean assembleDebug
```

### Run

Open the project in Android Studio or install the debug build on a connected device or emulator.

## 5. Demo Links

- Landing page: [https://lafryhi-video-factory-build-week.vercel.app/](https://lafryhi-video-factory-build-week.vercel.app/)
- Demo video: [https://youtu.be/c2dhoQaE2Ls](https://youtu.be/c2dhoQaE2Ls)

## 6. Architecture / Local Processing

The shipped app performs its current workflow locally on Android. Images, narration, preview state, and export handling are organized around local project assets and on-device processing. The Build Week demo flow is centered on the app UI and local media selection rather than a cloud runtime pipeline.

## 7. OpenAI Build Week

This repository is prepared for the OpenAI Build Week 2026 Devpost submission. It includes the Android application source, the landing page source, submission notes, screenshots, and supporting assets needed to review and present the project clearly.

## 8. How Codex and GPT-5.6 Were Used

ChatGPT, GPT-5.6, and Codex were used during development for planning, implementation support, debugging, code review, UI refinement, security review, documentation, asset preparation, and submission packaging.

## 9. Transparency Disclosure

The shipped Android application does not require a runtime OpenAI API integration. The app's current workflow runs locally on Android. No runtime cloud dependency is required for the demo path included in this repository.

## 10. Current Limitations

- Release signing currently uses the debug signing config for demo-oriented builds.
- The current workflow is focused on the Build Week submission path rather than a full commercial editor.
- The app does not ship with a runtime OpenAI API integration.

## 11. Future Roadmap

- Stronger project management and media organization
- More advanced transitions and visual effects
- Smarter editing assistance
- Expanded export options
- Additional polish for production release signing and packaging

## 12. Builder

LAFRYHI EL MOSTAFA  
Primary School Teacher • Independent Android Developer • AI Builder
