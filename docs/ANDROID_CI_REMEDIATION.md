# Android CI runner blocker and SDK package validation

**Date:** 2026-12-20  
**Scope:** Android CI diagnosis; no application source changes.

## SDK package configuration

The Android module compiles against API 37.2 (compileSdk API 37, minorApiLevel = 2). The workflow package identifiers are:

- platforms;android-37.2
- build-tools;36.0.0

These identifiers are intentional. Google's Android SDK platform source records the Android 37.2 package as installed via platforms/android-37.2. Android's AGP compatibility documentation lists API 37.2 support beginning with AGP 9.4.0 and lists Build Tools 36.0.0 as the default for AGP 9.4. The repository's AGP 9.5.3 is newer.

The previous proposed change to platforms;android-37.0 and build-tools;37.0.0 was not supported by the evidence and has been reverted.

## Actual CI failure

GitHub Actions jobs for the current PR head fail before any workflow step starts:

- Android run: 50611200043; latest job attempt: 156167728051; no steps and no downloadable log.
- Backend run: 50611200049; latest job: 156167728196; no steps and no downloadable log.
- A retry of Android run 50611200043 was accepted, then its job 156170888403 also completed as failure with no steps or logs.

Repository Issue #6 records a historical GitHub check-run annotation stating that a job was not started because recent account payments had failed or the spending limit needed to be increased. That establishes a historical account-level runner blocker, but the latest failed attempts expose no annotation, so the exact current cause remains UNKNOWN.

This is not evidence of an Android compilation failure. Gradle, Kotlin compilation, JVM tests, emulator tests, and APK creation have not started and remain NOT RUN.

## Required action to unblock CI

Check the repository owner's GitHub Actions billing/payment status and spending limit, then rerun the workflow. No source-code change can repair an account-level runner provisioning block.

## Verification

- [x] Read current Android workflow and Android Gradle compileSdk configuration.
- [x] Reverted the unsupported SDK package-name change on the isolated repair branch.
- [x] Confirmed the latest retry again failed before any steps.
- [ ] Android Gradle build — NOT RUN.
- [ ] JVM unit tests — NOT RUN.
- [ ] API 35 emulator instrumentation tests — NOT RUN.
- [ ] Debug APK artifact — NOT CREATED.
- [ ] Physical-device QA — NOT RUN.

## References

- [Google SDK platform source: Android SDK Platform 37.2 package](https://android.googlesource.com/platform/prebuilts/fullsdk/platforms/+/refs/heads/snapshot-goog-androidx-platform)
- [Android Gradle Plugin compatibility and API levels](https://developer.android.com/build/releases/about-agp)
- [Android SDK Manager package syntax](https://developer.android.com/tools/sdkmanager)
- [Repository CI blocker issue #6](https://github.com/casanovad112233-coder/C-GPT-LITE/issues/6)
