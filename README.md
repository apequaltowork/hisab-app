# Hisab – credit / debit book (Android)

Kotlin + Jetpack Compose + Room. Offline, no account, no internet permission.

## Get the APK (no Android Studio needed)
1. Create an empty GitHub repo and push this folder to it (branch `main`).
2. Open the repo's **Actions** tab -> "Build APK" -> wait ~4-6 minutes.
3. Open the finished run -> **Artifacts** -> download `hisab-apk` -> unzip -> `app-debug.apk`.
4. Copy it to your phone and install (allow "install unknown apps").

## Or build locally
Open this folder in Android Studio (latest stable), let it sync, then
Build -> Build APK(s). Output: app/build/outputs/apk/debug/app-debug.apk
