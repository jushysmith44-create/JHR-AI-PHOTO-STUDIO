# JHR AI PHOTO STUDIO PREMIUM — Android project starter

This is a native Android/Kotlin project scaffold intended for cloud compilation (GitHub Actions).
It is **not yet a finished AI editor**: real model files, device validation, and implementation/testing of
the advanced AI pipelines are still required.

## Target
- Android 10+ (minSdk 29)
- Kotlin + Android Gradle Plugin
- Local-first image workflow
- 6 GB RAM device profile: process resized working copies, keep original untouched, load AI models on demand.

## Build in the cloud
1. Upload this folder's contents to a new GitHub repository.
2. Open the repository's **Actions** tab.
3. Run **Build Android APK** (or push to `main`).
4. Download `app-debug` from the workflow Artifacts.
5. Install the APK on your Android phone. Android may ask you to allow installs from the browser/file manager.

The cloud runner builds the Android shell. It does not validate the app on your POCO X2.

## AI status
- The app currently includes a native editor shell and manual image adjustments.
- No AI model weights are bundled in this starter.
- Face retouch, segmentation, and super-resolution must be integrated and tested separately.
- The app does not upload images. Keep all processing local unless you explicitly add a remote service.

## Important
Do not claim AI enhancement is active until a compatible model is added and tested. Avoid shipping large models inside the APK; use optional model downloads or a separate model pack once licensing, size, and compatibility are confirmed.
