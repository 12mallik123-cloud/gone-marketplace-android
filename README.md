# Gone Marketplace — Android

A native Android marketplace MVP built with Kotlin, Jetpack Compose and Material 3.

## Included
- Home feed with search, category filters, city filter and sort toggle
- Product detail view
- Save / unsave listings
- Sell form that adds listings to the current app session
- Saved, Orders and Account tabs
- GitHub Actions build pipeline that produces a debug APK

## Build APK from GitHub
1. Open the repository's **Actions** tab.
2. Select **Android CI** and open the newest run.
3. Download the **gone-debug-apk** artifact.

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Local build
Use JDK 17, Android SDK Platform 35, and Gradle 8.9+:
```bash
gradle --no-daemon :app:assembleDebug
```

## Current integration status
This is a local-first MVP with illustrative sample listings. Listings created in the Sell tab and saved favorites currently stay in app memory on this device/session. Firebase Authentication, Cloud Firestore, Firebase Storage, live messaging, checkout/payments, push notifications and production moderation are not connected yet. They require a Firebase project, app registration and secret configuration. No credentials or API keys are committed here.

- App name: Gone.
- Application ID: `com.gone.marketplace`
- Minimum Android version: Android 7.0 (API 24)
