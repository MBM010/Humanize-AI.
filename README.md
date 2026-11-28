# Humanize AI

**CHECK • HUMANIZE • VERIFY**

Native Android writing assistant built with Kotlin and Jetpack Compose. The first commit establishes the Android project, secure backend starter, and CI build workflow.

## Status

This is an initial MVP scaffold, not a finished production app. The Android screen currently uses clearly labelled demo rewriting; real provider integration in the Android client and the remaining requested screens are still pending.

## Branding

Add the exact approved feather artwork at `app/src/main/res/drawable-nodpi/humanize_logo.png`. It was not attached when this project was initialized, so no replacement artwork is used.

## Build

Open in Android Studio with JDK 17 and Android SDK 35. GitHub Actions builds `:app:assembleDebug` and uploads the debug APK.

Text analysis is a heuristic, not an AI-authorship detector. The app must not claim to prove whether text was AI-written.