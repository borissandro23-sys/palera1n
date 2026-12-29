# Palera1n Mobile

Android companion/prototype for the `borissandro23-sys/palera1n` fork.

## Current status: 0.2.0

This milestone adds a target profile for **iPhone 6s (A9), iOS 15.8.8** and clearer
Apple USB device reporting. The app lists attached USB devices and requests access
through Android's USB Host API.

The upstream palera1n project lists iPhone 6s and iOS 15.x in its supported device
and OS families. This Android project does **not** yet contain a working Android
port of the jailbreak engine. Selecting a supported target profile is not a
jailbreak operation.

USB descriptors can identify an Apple USB device, but do not reliably confirm the
exact iPhone model or installed iOS version. Those details in the app are the
user-selected target profile.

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

## Android port status

The upstream palera1n README specifies a Linux or macOS computer. Android USB
permission does not grant arbitrary access to `/dev/bus/usb`, and does not make
the existing native engine Android-compatible. A separate Android transport,
native dependency port, device-mode handling, and hardware validation are still
required before jailbreak functionality can be implemented safely.

This build is diagnostic-only. It does not enter DFU, exploit the device, install
a jailbreak, or modify iPhone partitions.
