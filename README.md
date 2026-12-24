# RIZQEN LAUNCHER

A premium Android home-screen launcher by RIZQEN INTERNATIONAL.

**Design direction:** dark glass surfaces, champagne-gold accents, elegant typography, fluid motion, and a clean app grid.

## Project status

Early foundation. The first milestone is a real Android HOME launcher that can display and open installed apps. Widgets, wallpaper controls, folders, gestures, search improvements, and theme settings will follow.

## Tech stack

- Kotlin
- Jetpack Compose
- Material 3
- Android launcher intent (MAIN / HOME / DEFAULT)

## Open the project

1. Install the latest stable Android Studio.
2. Clone this repository.
3. Open the repository folder in Android Studio.
4. Allow Gradle to sync and install the required Android SDK.
5. Run the `app` configuration on an Android device or emulator.

The initial source targets Android SDK 35 and Java 17. Android Studio can generate or update local Gradle wrapper files when opening the project.

## Make it the default home screen

Install and launch the app. Press the device Home button and choose **RIZQEN LAUNCHER**. Select **Always** to make it the default launcher. You can change this later in Android Settings > Apps > Default apps > Home app.

## Privacy

The launcher queries activities that declare the Android launcher intent so it can show apps the user can open. It does not upload the installed-app list.
