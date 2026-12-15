# Smart NoteCam Pro 1.1

Android 10+, JDK 17, SDK 35, Gradle 8.9. Existing GitHub Actions workflow retained. Upload the contents (including hidden .github folder) to the existing repository. Run Build Android APK and download its artifact.

Changes: date/time pickers, rotation, remembered note, density-aware layout, live preview memory cleanup, stamp typography, distinct SmartCam watermark and launcher icon. Imported and post-capture details remain visibly labeled. GPS is sampled after capture and is not historical location. Original image is not overwritten; JPEG export re-encodes at quality 98. Long notes may truncate.

Validation: source and XML inspection only; no Android SDK/device build performed here. Test camera, gallery, GPS permission, date/time, rotation, long notes, save/share and orientation. Debug APK updates require the same signing certificate; GitHub runners may generate different debug keys. Back up photos before uninstalling if required.
