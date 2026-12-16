# Smart NoteCam Pro 1.1

Android 10+, JDK 17, SDK 35, Gradle 8.9. Existing GitHub Actions workflow retained. Upload the contents (including hidden .github folder) to the existing repository. Run Build Android APK and download its artifact.

Changes: date/time pickers, rotation, remembered note, density-aware layout, live preview memory cleanup, stamp typography, distinct SmartCam watermark and launcher icon. Imported and post-capture details remain visibly labeled. GPS is sampled after capture and is not historical location. Original image is not overwritten; JPEG export re-encodes at quality 98. Long notes may truncate.

Validation: source and XML inspection only; no Android SDK/device build performed here. Test camera, gallery, GPS permission, date/time, rotation, long notes, save/share and orientation. Debug APK updates require the same signing certificate; GitHub runners may generate different debug keys. Back up photos before uninstalling if required.

## V2.0 layout update
Camera captures are center-cropped to selected ratio after EXIF-aware ImageDecoder decoding. Originals remain in the Originals folder. Default 16:9 landscape / 9:16 portrait; JPEG 95%. Photo settings also offers 4:3 and original ratio. Imported photos retain original dimensions. Watermark remains bottom-right and shrinks to avoid the bottom-left stamp. Imported and changed capture details retain visible disclosure. Uses existing system camera, not CameraX; flash and camera selection remain in the system camera. Build and device tests required.

## V3.0
CameraX live camera, live GPS (15-second freshness limit), time, note and SmartCam overlay. Capture returns to existing editor. Original camera ratio uses 4:3 request. No last-photo thumbnail yet. Build and device testing required; not compiled in this environment.
