# Project Submission

## Project Name

LAFRYHI Video Factory Mobile

## Tagline

Your AI-powered video studio in your pocket.

## Short Description

LAFRYHI Video Factory Mobile is a local Android video builder that turns selected images, narration, and optional music into a shareable MP4.

## Full Description

This project packages a mobile-first workflow for building short social-style videos on Android. Users can collect images, arrange them into a storyboard, attach voice narration and optional music, adjust export settings, preview the result, and render a local MP4 file.

The product is intentionally demo-friendly: it emphasizes a clear presentation path, a polished cinematic UI, and honest disclosure about what is implemented today versus what is planned next.

## Problem

Content creators often juggle separate tools for images, audio, trimming, previewing, and export. That creates friction, especially for quick mobile workflows and live demos.

## Solution

LAFRYHI Video Factory Mobile brings the most important steps into one Android app:

- select media,
- arrange scenes,
- add narration,
- choose optional music,
- preview the flow,
- export a final video.

## Target Users

- Content creators
- Teachers
- Students
- Small businesses
- Social media managers
- Independent entrepreneurs

## What We Built

- A Compose-based Android app shell
- A storyboard editor with up to 30 images
- Local audio and output-folder pickers
- Settings for export format and motion style
- A preview screen for demo presentation
- A Media3 export pipeline that produces local MP4 output
- A polished dark cinematic visual language
- A curated `DemoAssets/` pack for recording and final presentation prep

## How We Used OpenAI

OpenAI tools were used during development to help inspect, plan, and polish the project. The shipped Android app does not rely on a runtime OpenAI API integration at this stage.

## Technical Architecture

- Kotlin
- Jetpack Compose
- Android ViewModel and state flows
- Local media access via Android pickers
- Media3 export pipeline
- Material 3 theming

## Key Features

- Up to 30 images per storyboard
- Reorder, enable, and delete controls
- Voice narration support
- Optional background music
- Aspect ratio and resolution presets
- Motion intensity and transition controls
- Preview-first demo path
- Share/open actions for exported MP4 files

## Innovation

The innovation here is not a complex new model layer. It is a tightly scoped mobile workflow that keeps the presentation stable, honest, and easy to demonstrate under time pressure.

## Impact

The app reduces friction for fast video assembly on a phone and gives judges a clear end-to-end story from input media to exportable output.

## Challenges

- Keeping the demo flow stable on Android devices
- Balancing a polished look with performance
- Avoiding claims that exceed the current implementation
- Preparing honest documentation for the build week submission

## What We Learned

- A small, stable demo path is more valuable than a broad but fragile feature list.
- Clear disclosure is part of product quality.
- Local media workflows need careful handling of permissions and device differences.

## Future Roadmap

- Script generation
- Scene planning
- Caption generation
- Metadata generation
- Content repurposing
- Intelligent editing assistance

## Links

- Demo Video: `YouTube upload and URL pending`
- GitHub Repository: `Public repository URL pending`
- Landing Page: `https://lafryhi-video-factory-build-week.vercel.app`
- Demo Assets Pack: `build-week-submission/DemoAssets/`
- APK or Test Build: `build-week-submission/releases/app-release.apk`
- Full Submission Archive: `build-week-submission/releases/LAFRYHI-Video-Factory-Mobile-build-week-submission.zip`
