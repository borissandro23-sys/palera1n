# Palera1n Mobile

Android companion/prototype for the `borissandro23-sys/palera1n` fork.

## Current status: 0.1.0

This first milestone is an Android USB Host diagnostics app. It lists attached USB
devices and requests permission using Android's USB Host API. It does not yet run
the palera1n jailbreak engine.

## Build

Open this directory in Android Studio with JDK 17 and Android SDK 35, or build with
a compatible Gradle 8.9 installation:

```sh
gradle assembleDebug
```

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Package

`com.palera1n.mobile`

## Compatibility notes

The original palera1n project documents Linux or macOS computer requirements.
An Android APK and Android USB permission do not automatically make the existing
native engine compatible with Android. Native USB transport, required libraries,
device-mode transitions, and the engine's platform assumptions need separate
porting and hardware testing before any jailbreak operation can be offered.

Do not use this prototype to modify or restore a device. It is diagnostic-only.
