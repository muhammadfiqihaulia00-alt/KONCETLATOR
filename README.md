# KONCETLATOR

KONCETLATOR is an Android Windows-application compatibility project. The current runtime build is based on the open-source Winlator Android application, with a separate Android application ID and KONCETLATOR branding.

## Runtime build

The GitHub Actions workflow checks out the Winlator application source at the pinned upstream revision:

- Upstream project: https://github.com/brunodev85/winlator-app
- Upstream revision: `94a5a4ee02a775705d421fa45f05110baf4bcf0d`
- Upstream license: GNU LGPL-2.1
- Target ABI: `arm64-v8a`
- Android application ID: `com.koncetlator.app`
- Branding/version: KONCETLATOR 0.3.0

The upstream application includes the Wine/container management code, Box64 support, graphics-driver options, input controls, and runtime assets used by that Winlator revision. The workflow builds this source rather than treating imported EXE files or profile names as executable containers.

## Build and verification

Workflow: `.github/workflows/android.yml`

The workflow:
1. Checks out this repository and the pinned upstream Winlator source.
2. Sets up JDK 17, Android NDK 24.0.8215888, and CMake 3.22.1.
3. Applies the KONCETLATOR application ID, display name, and version.
4. Builds the Android debug APK.
5. Checks the APK package identity and confirms ARM64 native libraries are present.
6. Publishes an artifact only if those checks pass.

A successful CI build does **not** prove that every Windows application works on every Android device. Device testing is still required, especially for GPU-driver compatibility, Android storage permissions, audio, and individual game/application behavior. Do not treat the APK as release-ready until it has also been installed and tested on a physical device.

## Project status

This is an upstream-based runtime integration stage, not a completed independent reimplementation of Wine or Box64. The upstream source is pinned for reproducibility. Further work is needed to validate installation, first container creation, Wine startup, EXE launch, graphics, audio, and input on real ARM64 Android hardware.

## Credits and licenses

KONCETLATOR acknowledges the Winlator project and its contributors:
https://github.com/brunodev85/winlator

The upstream application source is distributed under LGPL-2.1. Wine, Box64, Mesa/Turnip, DXVK, VKD3D, and other bundled or referenced components retain their own licenses and attribution requirements. See the upstream repository and included license/notice files before redistributing modified binaries or source.

KONCETLATOR branding does not imply endorsement by the Winlator project.
