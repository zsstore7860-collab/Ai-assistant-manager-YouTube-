# ZS AI YouTube Manager — Android test build

This is an Android starter/test app project. It builds a debug APK through GitHub Actions.

## Build APK
1. Upload the complete contents of this project to the root of a GitHub repository.
2. Open the repository's **Actions** tab.
3. Select **Build Android APK** and tap **Run workflow** (or wait for the push build).
4. Open the completed workflow run and download the artifact named `zs-ai-youtube-manager-debug-apk`.
5. Extract the downloaded artifact ZIP and install `app-debug.apk` on your Android phone.

## Important
This is a UI test build only. YouTube OAuth/API, real AI chat, video generation, voice-over, thumbnail generation, scheduling, analytics and upload are not yet integrated. Do not enter Google passwords or API secrets into the app. Copyright checks cannot guarantee that a video will receive no claim or strike.
