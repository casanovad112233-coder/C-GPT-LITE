# C~GPT-LITE

A local-first, multi-model AI workstation for Android, built around **Reason → Execute → Audit**.

> Early scaffold: provider adapters, live model calls, and agent execution are not implemented yet.

## Repository layout

- `android/` — standalone Android Gradle project (Kotlin + Jetpack Compose)
- `backend/` — FastAPI mission-queue prototype
- `docs/` — architecture and security decisions
- `.github/workflows/` — independent Android and backend CI workflows

## Android build

The Android project is rooted in `android/`. It uses Android Gradle Plugin 9.5.3, Gradle 9.6.0, JDK 17, compile/target SDK 37, and Build Tools 36.0.0.

Prerequisites for a local desktop build:

- JDK 17
- Android SDK Platform 37
- Android SDK Build Tools 36.0.0
- Android SDK licenses accepted

From the repository root:

```bash
cd android
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is produced at:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

GitHub Actions runs the Android build on a hosted Linux runner. If the Gradle wrapper is not yet checked in, the workflow bootstraps Gradle 9.6.0, generates the wrapper, builds the app, and uploads the wrapper files as an artifact named `android-gradle-wrapper-bootstrap`. Download and extract that artifact into `android/`, preserving its directory structure, then commit `android/gradlew`, `android/gradlew.bat`, and `android/gradle/wrapper/`. Subsequent CI runs use the checked-in wrapper.

Termux is suitable for Git operations and editing, but this repository's Android build requires an Android SDK. Use GitHub Actions or a desktop Android SDK installation to build the APK.

## Backend quick start

```bash
cd backend
python -m venv .venv
. .venv/bin/activate
pip install -r requirements-dev.txt
export CGPT_LITE_API_TOKEN='replace-with-a-long-random-secret'
uvicorn cgpt_api.main:app --host 127.0.0.1 --port 8000
```

Run tests with `PYTHONPATH=. pytest -q` from `backend/`.

## Current status

This repository is an early engineering scaffold, not a production-ready AI agent. Provider integrations, secure Android credential storage, local model runtime, and actual mission execution remain future work. See [Architecture](docs/ARCHITECTURE.md).
