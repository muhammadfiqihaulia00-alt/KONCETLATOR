# KONCETLATOR

KONCETLATOR is an Android project inspired by Winlator. It is being developed as a native Kotlin/Jetpack Compose application.

## Current prototype (0.2.0)

- Native Android dashboard.
- Import and list Windows `.exe` files (selection/library prototype only).
- Create, list, and delete named container configuration profiles.
- Profile names are persisted locally with Android SharedPreferences.
- GitHub Actions builds a debug APK.

## Important limitations

**This is not yet a Windows compatibility layer.** A profile is currently configuration metadata only; it does not create a Wine prefix or virtual machine. Imported EXE files are not executed. Wine, Box64, graphics translation, actual container lifecycle, and input mapping have not yet been integrated.

## Build

GitHub Actions runs on pushes to `main` and can be started manually from the Actions tab. It builds a debug APK and uploads it as `KONCETLATOR-debug`.

Requirements for local builds:
- JDK 17
- Gradle 8.9
- Android SDK 35

Run:

```bash
gradle assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Runtime integration roadmap

1. Stabilize and test the native app and its profile/library storage.
2. Confirm supported device ABI (initial target: Android ARM64 / `arm64-v8a`).
3. Integrate a compatible Wine build and Box64/Box86 components with their required native dependencies and license notices.
4. Add graphics translation options appropriate to the Android device and GPU.
5. Implement real Wine-prefix/container creation, environment configuration, logs, and process lifecycle.
6. Add input mapping and test actual Windows applications on physical devices.

Runtime components are substantial native projects. They must be built for Android's ABI and API level; merely bundling desktop Linux binaries will not work. Third-party components must retain their respective licenses and notices.

## License

A project license has not been selected yet. Third-party components will retain their respective licenses and notices.
