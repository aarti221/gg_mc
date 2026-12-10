# NEXOS Android — Git-Ready Source

NEXOS is a local-first Android gaming control, monitoring, floating overlay, and local-tool assistant app.

This repository is a **native Kotlin + Jetpack Compose implementation** derived from the supplied NEXOS HTML reference. The HTML is retained under `reference/` as a design source only; it is not shipped as the app UI.

## What is implemented

- Native Jetpack Compose NEXOS home/game hub.
- Real installed-app discovery through Android `PackageManager`.
- Real game launching through `getLaunchIntentForPackage()`.
- Real battery percentage/charging/temperature when Android exposes it.
- Real memory availability through `ActivityManager.MemoryInfo`.
- Real network transport state through `ConnectivityManager`.
- Real display refresh-rate information through `DisplayManager`.
- Real Android thermal status through `PowerManager` where supported.
- Explicit unavailable states for game FPS/GPU clock data when Android does not expose them.
- NEXOS launch animation and game-launch transition.
- AURA FLOAT overlay service using `TYPE_APPLICATION_OVERLAY` and a visual `WindowContext` so background contexts are not used to obtain a display.
- In-game left-edge handle and expandable Game Manager.
- Game Manager performance/tools/me/session panels.
- Local notes, safe calculator, timer, flashlight, system settings and home controls.
- Local game session storage using `SharedPreferences`.
- Diagnostics page.
- Local command/tool router for NEXOS actions.
- Optional Cactus/Needle 3 native bridge architecture that fails closed when the native engine is not vendored.
- GitHub Actions workflow.

## Honest capability policy

NEXOS never fabricates game FPS, GPU usage, GPU clocks, SoC temperature, ping, or optimization gains.

If Android does not expose a metric, the UI says `Unavailable on this device` or the appropriate permission state.

## Needle 3 integration

Cactus documents Needle 3 as a local tool-calling model and documents Android native targets in its deployment material. This project therefore contains an optional `Needle3Bridge` and vendor script, but it does **not** pretend to include Cactus engine binaries or model weights that are not present in this source tree.

To prepare optional native assets, follow the upstream Cactus deployment instructions and place the Android engine/headers/weights under `third_party/cactus/android/`, then wire the JNI layer using `WITH_NEEDLE3=true`.

Official project: https://github.com/cactus-compute/cactus

## Build in GitHub Actions

The repository contains `.github/workflows/android.yml`.

The workflow installs JDK 17 and Gradle 8.9 on the runner, accepts the Android SDK packages from the runner image, and runs:

```bash
gradle assembleDebug testDebugUnitTest
```

## Local build

This repository uses GitHub Actions with Gradle 8.9 rather than committing a wrapper JAR. Use Android Studio with JDK 17 or a local Gradle 8.9 installation:

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

## Signing

Never commit the release keystore.

Use environment variables or `~/.gradle/gradle.properties` for release signing:

```text
ANDROID_KEYSTORE_FILE=/secure/path/nexos-release.jks
ANDROID_KEYSTORE_PASSWORD=...
ANDROID_KEY_ALIAS=nexos
ANDROID_KEY_PASSWORD=...
```

## Current scope note

MediaProjection screenshot/recording and a fully vendored Cactus native runtime are kept behind explicit integration points rather than being faked. The rest of the app is native Android code and can run without those optional assets.
