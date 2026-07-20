# Known Limitations

- Automated RC1 validation used bundled test assets because direct raw file access to `/sdcard/Download` was blocked on the device during bootstrap.
- The accessible testing flow currently relies on the Storyboard screen for export and cancellation.
- Some Media3 APIs still emit deprecation warnings during build.
