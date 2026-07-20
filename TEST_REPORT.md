# Test Report

## RC1 stabilization validation

- Device used: Samsung SM-A032F
- Debug APK installed successfully
- Release APK built successfully
- Auto export launched successfully with `RUN_TEST_EXPORT=true`
- Export cancellation worked from the Storyboard screen
- Re-export after cancel completed successfully
- Video output verified with `ffprobe`

## Verified export result

- Final test video: `C:\Users\LAFRYHIELMOSTAFA\Desktop\LAFRYHI Video Factory Mobile\artifacts\LAFRYHI_Video_Factory_20260715_225205.mp4`
- Duration: `00:00:30.13`
- Resolution: `1080x1920`
- FPS: `29.96` / `30`
- Audio: AAC mono, 44100 Hz

## Visual checks

- Start frame: non-black, valid scene content
- Middle frame: valid scene content, no black frame
- End frame: valid scene content, no black frame
- No visible frame corruption was detected in the sampled checks

## Functional checks

- Resolution fix held at export time
- Optional music path was added to bundled test assets
- Cancel request stopped the running export job
- Re-export after cancel succeeded

## Notes

- Direct access to `/sdcard/Download` test assets was blocked on device, so bundled test assets were used for the automated RC1 run
