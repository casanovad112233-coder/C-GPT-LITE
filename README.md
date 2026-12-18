# C~GPT-LITE

A local-first Android AI workbench built around **Reason → Execute → Audit**.

> Current release boundary: the five-tab workspace and local SQLite workflows are implemented. Live AI chat, provider adapters, BOT execution, RAG, and cloud sync are not implemented yet.

## Start here

- [Repository instructions](AGENTS.md)
- [Contributing](CONTRIBUTING.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Product strategy](docs/PRODUCT_STRATEGY.md)
- [Master gap register](docs/MASTER_AUDIT_AND_APP_TREE.md)
- [Acceptance and remediation standard](docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md)
- [Repository structure](docs/REPOSITORY_STRUCTURE.md)
- [Current handoff](docs/SESSION_HANDOFF.md)

## Repository layout

- `android/` — standalone Android Gradle project (Kotlin + Jetpack Compose).
- `backend/` — FastAPI mission-queue prototype.
- `.github/workflows/` — independent Android and backend CI.
- `docs/` — architecture, product decisions, audits, acceptance criteria, and handoff.

## Android prerequisites

- JDK 17.
- Android SDK Platform 37.2.
- Android SDK Build Tools 36.0.0.
- Android SDK licenses accepted.

The Android project uses Android Gradle Plugin 9.5.3 and Gradle 9.6.0. AGP 9.5 has built-in Kotlin support; the Compose compiler plugin is pinned to 2.2.10.

## Android build and tests

The Gradle Wrapper is being bootstrapped from the official Gradle 9.6.0 distribution in GitHub Actions. Until the generated wrapper artifact has been reviewed and committed under `android/gradle/wrapper/`, use the Android CI workflow as the authoritative build.

After the wrapper is checked in:

```bash
cd android
./gradlew --version
./gradlew :app:assembleDebug :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

The debug APK is generated at:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

CI publishes the APK and a separate `cgpt-lite-gradle-wrapper` artifact when GitHub artifact storage is available. APK upload is best-effort and does not invalidate a successful build/test run.

### Termux

Termux is supported for Git operations, Kotlin/JVM console experiments, and source editing. The Android APK build still requires the Android SDK and is currently validated by GitHub Actions or a desktop Android SDK environment.

Install the Kotlin CLI compiler in Termux with:

```bash
pkg update
pkg upgrade -y
pkg install -y openjdk-17 kotlin libjansi
kotlinc -version
java -version
```

On some ARM64 Termux/JDK combinations, Jansi may try to load a glibc native library. The Termux workaround is to install `libjansi` and invoke the compiler with:

```bash
kotlinc -J-Dlibrary.jansi.path="$PREFIX/lib/jansi" -version
```

Do not use Debian/Ubuntu packages inside Termux. Check the package availability with `pkg search kotlin` and `pkg show kotlin`.

## Backend quick start

```bash
cd backend
python -m venv .venv
. .venv/bin/activate
pip install -r requirements-dev.txt
export CGPT_LITE_API_TOKEN='replace-with-a-long-random-secret'
uvicorn cgpt_api.main:app --host 127.0.0.1 --port 8000
```

Run backend tests from `backend/`:

```bash
PYTHONPATH=. pytest -q
```

**Security warning:** the backend is a prototype using a shared bearer token without user identity or tenant isolation. Do not expose it as a public multi-user service.

## Actual local application capabilities

- **Home:** local task capture, completion, and deletion.
- **AI Hub:** locally saved preferred-provider choice; no provider is connected.
- **R&D:** local research plans with `PLANNED` status; no BOT executes them.
- **Knowledge:** local notes; no RAG or cloud indexing.
- **Settings:** local theme choice, privacy/storage information, and JSON export. Import/restore is not implemented yet.

The local workspace uses versioned SQLite and preserves the existing `cgpt_home.db` Home-task table during the v1→v2 additive migration.

## Verification policy

A screen, endpoint, mock, queued mission, test file, or CI workflow is not proof of a working feature. Features progress through design, implementation, integration, automated tests, real-device tests, recovery tests, and evidence-backed verification.

PR #1 remains Draft/Open and targets `main`. Keep `main` unchanged until explicitly approved. Do not publish releases or deploy the prototype backend as a multi-user service.
