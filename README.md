# Humanize AI

**CHECK • HUMANIZE • VERIFY**

Native Android starter built with Kotlin, Jetpack Compose and Material 3. Brand palette: cherry red `#A80F20`, dark cherry `#760A17`, off-white `#FFF9EF`, mustard `#D6A52C`.

## Current status

This repository contains an initial Android application scaffold with:
- Compose home screen, editable text input, word/character counts and style selector
- Local heuristic writing observations (explicitly not an AI-authorship detector)
- Safe demo mode when no AI backend is configured
- HTTPS-capable backend client, preserving the original text on request failures
- Basic diagnostics button that reports app-level checks; it cannot patch its own APK or Android OS

**Not yet implemented:** Room-backed history, all 16 requested screens, actual logo image/adaptive icon assets, clipboard/download integrations, comprehensive automated tests, and a production backend. Do not describe this scaffold as a complete production app or claim that an APK has been built.

## Build

1. Open this repository in Android Studio (JDK 17; Android SDK 35).
2. Sync Gradle.
3. Run the `app` configuration on an emulator or Android device.

The project currently targets Android 8.0+ (API 26) and uses Android Gradle Plugin 8.7.3.

## Configure real AI rewriting

The app deliberately defaults to demo-safe mode. To enable rewriting, set `AI_BACKEND_URL` in `app/build.gradle.kts` to your own HTTPS endpoint (or wire it to a non-committed Gradle property/environment variable before release). Never put a provider API key in the APK.

Expected request:
```json
{ "text": "Text to rewrite", "style": "Natural and Conversational" }
```
Expected response:
```json
{ "rewrittenText": "Rewritten text" }
```

The backend must enforce authentication, rate limits, input-size limits, abuse protection, consent-aware processing, and secure secret storage. Tell users clearly when their text leaves the device. Avoid logging request bodies.

## Official logo

The supplied red-and-mustard feather image is the brand reference. It still needs to be added as the original source asset and exported into Android drawable/mipmap/adaptive-icon resources. Do not substitute an emoji or redraw it.

## Fix All Bugs / diagnostics

An installed app cannot safely repair its own Kotlin source, Gradle project, APK binary or Android system. The in-app diagnostics action therefore checks safe runtime conditions and reports findings; source-code defects must be fixed in the repository and verified by builds/tests. Any future automated repair must be allow-listed, reversible, and confirmed by post-fix tests.

## Privacy

Local heuristic checks run on-device. Rewriting is sent to the configured backend only when enabled. Obtain explicit consent before sending text. Saved history must remain local unless the user explicitly chooses otherwise.
