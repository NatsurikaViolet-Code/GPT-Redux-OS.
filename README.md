# GPT-Redux OS

Futuristic Android desktop-shell prototype built with Kotlin and Jetpack Compose.

## Target
- Android 8.0+ (min SDK 26); target SDK 33
- Landscape desktop-style interface
- Application ID: com.redux.os

## Current prototype
- Desktop home screen and app shortcuts
- Start menu and bottom taskbar
- Basic single-window app switching
- Files, Settings, and Terminal are placeholder screens

## Build
Use Android Studio with JDK 17 and Gradle 8.9. Run: gradle assembleDebug
APK output: app/build/outputs/apk/debug/app-debug.apk

GitHub Actions builds on pushes to main and manual dispatch. Download the artifact named GPT-Redux-Android-v0.1 from the Actions run.

## Roadmap
Multi-window behavior, real file management, keyboard/mouse enhancements, and Windows app compatibility are not implemented in v0.1. Android does not natively run Windows EXE files; this would require a separate compatibility layer.
