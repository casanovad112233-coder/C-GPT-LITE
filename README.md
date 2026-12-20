# C~GPT-LITE

A local-first Android AI workbench built around **Reason → Execute → Audit**.

> Current boundary: local workspace workflows are implemented. A first backend-backed chat path and Anthropic, DeepSeek, and Z.AI GLM adapters are present on the active feature branch, but post-change CI, live provider connectivity, durable chat history, BOT execution, multi-user security, and production readiness are not verified.

## Start here

- [Repository instructions](AGENTS.md)
- [Contributing](CONTRIBUTING.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Product strategy](docs/PRODUCT_STRATEGY.md)
- [Master gap register](docs/MASTER_AUDIT_AND_APP_TREE.md)
- [Acceptance and remediation standard](docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md)
- [Repository structure](docs/REPOSITORY_STRUCTURE.md)
- [Authoritative project handoff](docs/PROJECT_HANDOFF.md)
- [Session handoff pointer](docs/SESSION_HANDOFF.md)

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

For Kotlin/JVM command-line experiments, run `bash scripts/termux-kotlin-setup.sh` from the repository root inside Termux. The script installs Kotlin only when missing, verifies Java (installing Termux OpenJDK 21 only when needed), and compiles/runs a smoke test. It does not install the Android SDK or build an APK.

On the inspected Termux ARM64 device, Kotlin/JVM compilation and JAR execution succeeded despite a non-fatal Jansi warning. The warning is caused by the native Jansi library expecting glibc (`libc.so.6`), which is unavailable in Android's Bionic environment. The old `libjansi` package and `$PREFIX/lib/jansi` workaround are not available on that device; the setup script no longer depends on them.

This installs the Kotlin/JVM command-line compiler for source experiments. It does not install the Android SDK, Android Studio, or a device emulator. Android Compose APK builds remain CI/desktop builds.

## Backend quick start

```bash
cd backend
python -m venv .venv
. .venv/bin/activate
pip install -r requirements-dev.txt
export CGPT_LITE_API_TOKEN='replace-with-a-long-random-secret'
export ANTHROPIC_API_KEY='your-server-side-key'
export ANTHROPIC_MODEL='your-account-model-id'
# Optional alternative providers (never place these keys in Android or Git):
# export DEEPSEEK_API_KEY='...'; export DEEPSEEK_MODEL='...'
# export ZAI_API_KEY='...'; export ZAI_MODEL='...'
uvicorn cgpt_api.main:app --host 127.0.0.1 --port 8000
```

Run backend tests from `backend/`:

```bash
PYTHONPATH=. pytest -q
```

**Security warning:** the backend is a prototype using a shared bearer token without user identity or tenant isolation. Do not expose it as a public multi-user service.

## Actual local application capabilities

- **Home:** local task capture, completion, deletion, and a backend-backed AI conversation panel.
- **AI Hub:** private HTTPS backend connection, encrypted backend bearer token, and local provider preference. Anthropic, DeepSeek, and Z.AI GLM server adapters are present on the active provider branch; each requires a provider key and model configured on the backend.
- **R&D:** local research plans with `PLANNED` status; no BOT executes them.
- **Knowledge:** local notes and bounded lexical note retrieval for chat; no vector RAG, document ingestion, or cloud indexing.
- **Settings:** local theme choice, privacy/storage information, JSON export, and local JSON import/restore (preview, merge, confirmed replace, safety snapshot and SQLite transaction).

The local workspace uses versioned SQLite and preserves the existing `cgpt_home.db` Home-task table during the v1→v2 additive migration.

## Verification policy

A screen, endpoint, mock, queued mission, test file, or CI workflow is not proof of a working feature. Features progress through design, implementation, integration, automated tests, real-device tests, recovery tests, and evidence-backed verification.

The integrated source baseline includes the AI conversation foundation from PR #9. [PR #12](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/12) is a draft API 26 theme lint fix. The DeepSeek and Z.AI GLM adapter work is on a separate review branch; its PR is pending. Keep `main` unchanged until explicitly approved. Do not publish releases or deploy the shared-token prototype backend as a multi-user service.

**Project execution policy:** engineering changes, documentation, reviews, and CI verification are managed through GitHub. See [the authoritative handoff](docs/PROJECT_HANDOFF.md) for current branch state, blockers, evidence and next steps. GitHub Actions runner failures are tracked in [Issue #6](https://github.com/casanovad112233-coder/C-GPT-LITE/issues/6).
