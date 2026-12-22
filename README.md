# KONCETLATOR

KONCETLATOR is an Android project inspired by Winlator. This repository currently contains the first native Android prototype and a GitHub Actions workflow for producing a debug APK.

## Current prototype

- Native Android app built with Kotlin and Jetpack Compose.
- Dark, minimal dashboard.
- File picker to import and list Windows `.exe` files.
- Basic Android project structure and CI build workflow.

## Important status

**This is not yet a Windows compatibility layer.** Imported EXE files are only listed in the app; they cannot be executed yet. Wine, Box64, graphics translation, container creation, input mapping, and Windows runtime integration are future engineering work.

## Build

The GitHub Actions workflow runs on pushes to `main` and can also be started manually from the Actions tab. It builds the debug APK with Gradle and uploads it as an artifact named `KONCETLATOR-debug`.

Local requirements:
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

## Roadmap

1. Verify the first APK build and fix compile/runtime issues.
2. Add persistent app library and container configuration models.
3. Design a supported runtime integration strategy for Android CPU architectures and graphics drivers.
4. Integrate and test compatible open-source runtime components, respecting their licenses.
5. Add container lifecycle, input mapping, logs, and compatibility diagnostics.

## License

A project license has not been selected yet. Third-party components will retain their respective licenses and notices.
