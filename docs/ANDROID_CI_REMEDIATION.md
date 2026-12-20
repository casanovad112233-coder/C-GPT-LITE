# Android CI SDK package correction

**Date:** 2026-12-20  
**Scope:** Android CI SDK installation only.

## Finding

The Android module configures compileSdk as API 37 with minorApiLevel = 2, but the CI workflow attempted to install the SDK package path `platforms;android-37.2` and Build Tools `36.0.0`.

The Android 17 SDK setup documentation identifies Android 17 as API 37 and instructs developers to use the Android SDK Build-Tools 37 line. The SDK Manager documentation specifies SDK-style package paths such as `platforms;android-36`; current Android 37 CI examples use `platforms;android-37.0` with `build-tools;37.0.0`.

## Correction

The Android CI workflow now installs:

- `platforms;android-37.0`
- `build-tools;37.0.0`

The Gradle module API 37.2 minor API configuration is unchanged. Gradle, AGP, Kotlin/Compose versions, emulator API 35 test target, and application sources are unchanged.

## Verification status

- [x] Workflow package IDs updated on isolated repair branch.
- [ ] GitHub Actions Android build — pending runner execution.
- [ ] Gradle JVM unit tests — pending runner execution.
- [ ] API 35 emulator instrumentation tests — pending runner execution.
- [ ] Debug APK artifact — pending successful build/upload.
- [ ] Physical Android device QA — not run.

A previous Actions retry failed before any workflow step ran (no step summaries or job logs were available). That is an infrastructure/runner-startup failure, not evidence that the Android source compiles or fails to compile.

## References

- [Android 17 SDK setup](https://developer.android.com/about/versions/17/setup-sdk)
- [Android 17 QPR2 / API 37.2](https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp)
- [Android SDK Manager package syntax](https://developer.android.com/tools/sdkmanager)
