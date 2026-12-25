# RIZQEN CONNECT

Nigerian-first business networking and discovery platform.

## Current milestone: Android interface foundation

This branch replaces the previous drifting-game prototype with a Kotlin + Jetpack Compose Android app shell.

Included:
- Premium blue/white interface foundation.
- Home, Discover, Marketplace, Inbox and Profile navigation.
- Illustrative business feed cards and sector categories.
- Local preview interactions for navigation, likes, saves and the post composer.
- Clear labels wherever a live service is not connected.

Not yet implemented:
- Authentication, verification and account management.
- Production API, relational database and object storage.
- Live feed, media uploads, messaging and push notifications.
- Marketplace inquiries and transactions, opportunities, reviews and admin dashboard.
- Voice/video calls and production security controls.

No sample action is represented as a completed server feature. Backend and security work must be implemented and tested in later milestones.

## Build

GitHub Actions builds a debug APK on pushes and manual workflow runs. The repository does not include a Gradle wrapper, so CI installs Gradle 8.9.
