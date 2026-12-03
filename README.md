# Poker HORSE

A mobile poker game developed in Kotlin using Android
and Jetpack Compose, with a retro pixel art aesthetic.

## Game modes

- H — Texas Hold'em
- O — Omaha Hi-Lo
- R — Razz
- S — Seven Card Stud
- E — Stud Eight-or-Better

Play locally against bots or over LAN with humans and bots (2–8 seats).
Connect devices to the same Wi-Fi/hotspot and enter the host's displayed IP.
All devices must use the same APK (LAN protocol v3). Virtual chips only.

## Architecture

The project consists of two independent responsibilities:

- `core`: Pure Kotlin/JVM domain and game engine.
- `app`: Android application built with Jetpack Compose.

The Android application depends on core, never the reverse.

## Technology stack

- Kotlin 2.4.21
- Gradle 9.6.0
- Android Gradle Plugin 9.5.2
- Jetpack Compose
- JUnit 4

## Requirements

- Android Studio
- JDK 21 for the core toolchain
- JDK 25 for the Gradle daemon
- Android SDK API 37
- Android 8.0 or higher for the device

## Build

```bash
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug
```

## Install

Connect an Android device with USB debugging enabled.

```bash
adb devices
./gradlew :app:installDebug
```

## Development status

Five HORSE strategies, fixed-limit betting, side pots, bots, local play,
authoritative LAN multiplayer and responsive Compose UI are implemented.
Showdown exposes only contenders' cards and identifies high/low awards.
The end of the game is published to all participants.

The final implementation is integrated into **main** from
`feature/implementacion-final`. For additional instrumented regression
coverage on a connected device, run:

```bash
./gradlew :app:connectedDebugAndroidTest
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
The JVM test and debug APK build command succeeded locally on `4a6e030e`.
The owner also reported successful physical tests of rotation during play,
showdown card visibility, and synchronized LAN game completion.
Instrumented test execution has not been independently confirmed.
See docs/REGISTRO_PRUEBAS.md for evidence and test counts.

## Documentation

See the `docs/` directory for architecture,
technical decisions, development status and test records.

## License

Pending agreement between the project authors.
