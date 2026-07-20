# Changelog

## Unreleased

- Initial Android project scaffold for LAFRYHI Video Factory Mobile
- Compose UI layout and navigation
- Image selection, audio selection, settings, preview, and export screens
- Fixed release APK launch crash by applying the Kotlin Android plugin so `MainActivity` is packaged correctly
- Improved Storyboard layout so scene cards fill the available width on the phone
# Changelog

## RC1 stabilization

- Preserved the export output at 1080x1920 by tightening the Media3 encoder configuration
- Added bundled test music so automated RC1 export can exercise the optional music path
- Added export and cancel controls to the accessible Storyboard screen for manual stabilization checks
- Verified export cancellation and re-export after cancel on Samsung SM-A032F
