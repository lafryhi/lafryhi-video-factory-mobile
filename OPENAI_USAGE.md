# OpenAI Usage

## Current Implementation

The Android app does not call the OpenAI API at runtime.

The current product is a local video-building experience that focuses on:

- importing images,
- arranging a storyboard,
- adding voice narration and optional music,
- setting export parameters,
- rendering and saving a local MP4.

## OpenAI Integration

There is no direct OpenAI API integration in the app codebase at this stage.

OpenAI tools were used during development to help plan, review, and polish the project, but that is not the same as a runtime product dependency. The repository should not imply that the shipped Android app talks to OpenAI services unless a real integration is added later.

## Prototype Features

The current prototype behavior is local and deterministic:

- storyboard editing,
- media selection,
- scene enable/disable,
- preview preparation,
- export validation,
- foreground export execution,
- result sharing/opening.

## Planned Features

The following items are planned future work only:

- Script generation
- Scene planning
- Caption generation
- Metadata generation
- Content repurposing
- Intelligent editing assistance

## Implementation Note

If OpenAI support is added in a later phase, the app should use a clean abstraction layer and keep the API key out of the Android app and out of Git history.

