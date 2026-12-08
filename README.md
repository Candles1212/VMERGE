# VMERGE — Android Clip Joiner

Phone-friendly clip joining app. The video processing runs on-device; clips are not uploaded.

## Build APK

GitHub Actions builds a debug APK on pushes to `main` and when manually started. Open **Actions → Build VMERGE APK**, then download the `VMERGE-debug-apk` artifact from the completed run.

The APK is a WebView wrapper around the local HTML app. It requires Android 7.0+ (API 24+).
