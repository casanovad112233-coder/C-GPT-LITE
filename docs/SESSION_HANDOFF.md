# C~GPT-LITE — Current Engineering Handoff

**Updated:** 2026-12-19 (Asia/Dhaka)  
**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Current remediation branch:** `fix/p0-completion`  
**Branch base:** `audit/fix` (the richer 99-commit implementation branch)  
**PR #1:** Draft/Open; targets `main`; not merged.  
**PR #2:** Draft/Open; targets `main`; not merged.  
**Main:** unchanged.

## Product goal

Build a dependable, local-first Android AI workbench around **Reason → Execute → Audit**. Preserve exactly five top-level destinations: Home, AI Hub, R&D, Knowledge, Settings.

The product strategy is to make the workflow Ask → Choose → Work → Verify → Keep → Act. Trust, source provenance, user control, permission boundaries, data integrity, cost transparency and recoverability are core requirements.

Do not describe local plans, provider preferences, mocked calls, queued records or UI controls as live AI/BOT execution.

## Branch strategy

- `audit/fix` contains 99 commits beyond `main`, including feature UI decomposition, local task/mission/note workflows, repository and SQLite layers, tests, product strategy and the master audit register.
- `fix/p0-completion` was created from `audit/fix` to preserve that work while applying P0 remediation.
- `fix/android-build-bootstrap` was created earlier from `main`; it remains separate and must not replace the richer implementation branch.
- Do not merge or force-push. Keep PR #1 and PR #2 Draft/Open; keep `main` unchanged unless explicitly approved.

## Current repository structure

- `android/` is now the standalone Android Gradle project root.
  - `android/settings.gradle.kts` includes module `:app`.
  - `android/build.gradle.kts` pins AGP 9.5.3 and Compose compiler plugin 2.2.10.
  - `android/gradle.properties` enables AndroidX and AGP built-in Kotlin.
  - `android/app/` contains the preserved Kotlin/Compose application.
  - Authentic Gradle Wrapper scripts/JAR/properties are NOT yet checked into Git. CI generates them from Gradle 9.6.0 and uploads an artifact when artifact storage permits.
- `backend/` is a FastAPI + SQLite prototype.
- `.github/workflows/` contains separate `android.yml` and backend CI.
- `docs/` contains product strategy, audit register, acceptance standard, architecture, local workflow contract and handoff.

## Verified P0 work in this branch

### F-051 — malformed Settings navigation source

- `android/app/src/main/java/com/cgptlite/app/AppNavigation.kt` contained literal `\\n` escape sequences in the Settings branch; it was replaced with normal Kotlin line breaks while preserving the theme-store callback.
- Added `android/app/src/androidTest/java/com/cgptlite/app/ThemePreferenceStoreTest.kt` for preference persistence and fallback on an unknown stored value.
- Source commits are confirmed on this branch.
- Android compilation and instrumentation execution are still PENDING.

### F-052 — backend Unicode bearer-token failure\n\n- Updated `require_auth` to compare UTF-8 byte strings, avoiding `TypeError` for non-ASCII credentials.\n- Added regression tests for non-ASCII authorization (401) and missing server token configuration (503).\n- Existing mission pagination implementation remains intact.\n- Backend tests are NOT RUN on this remediation head.\n\n### F-053 — local workspace backup import/restore implemented; tests pending

- Added `WorkspaceBackupCodec` for strict version-1 JSON validation, 5 MiB maximum size, up to 10,000 records per collection, field validation and duplicate-ID rejection.
- Settings opens a JSON document, shows a task/mission/note count preview, then allows Merge or a second-confirmation Replace.
- Merge preserves local rows and skips imported primary-key conflicts with explicit counts.
- Replace writes an app-private safety JSON to `filesDir/workspace-backups`, then replaces the three workspace tables in one SQLite transaction. Failure within the transaction rolls back.
- Original IDs and existing data semantics are preserved. No provider credentials or cloud data are in this format.
- Added `WorkspaceBackupRestoreTest` for merge, collisions, replace, original-ID restoration, safety backup, invalid schema, duplicate IDs and size limit; updated the Settings UI test to assert the restore entry point.
- **Tests NOT RUN:** instrumentation suite still awaits a usable GitHub runner/API 35 emulator.

### F-017 — reproducible Android project root / wrapper bootstrap

- Moved settings, plugin declarations and Gradle properties under `android/`.
- Removed the obsolete root Android Gradle files.
- Android CI now runs from `android/`, pins Gradle 9.6.0 and its distribution SHA-256, generates the wrapper if missing, builds the APK, runs JVM tests and API 35 instrumentation tests, and attempts to upload wrapper/APK artifacts.
- CI has not yet been verified for the latest remediation commit. Wrapper binary remains pending artifact generation and review.

## Existing app behavior — exact boundary

| Tab | Implemented | Still missing |
|---|---|---|
| Home | Local task capture/list/complete/delete | Real AI chat and conversation history |
| AI Hub | Local preferred-provider selection | Credentials, real provider adapters, model selector/router and comparison |
| R&D | Local research plans stored as `PLANNED` | Eight-BOT runtime, scheduler, approvals, pause/resume and audit |
| Knowledge | Local notes | PDF/text/CSV ingestion, RAG, source citations, memory controls and knowledge graph |
| Settings | Theme preference, local privacy information, JSON export and validated local backup import/restore | Account, cloud sync, budget/usage and full privacy dashboard |

Database `cgpt_home.db` preserves schema v1 `home_tasks`; schema v2 adds `research_missions` and `knowledge_notes`. Export is not restore. Do not uninstall or clear app data if local records matter without first making and validating an external export.

## Backend security boundary

The FastAPI backend uses one shared environment-configured bearer token and a shared mission table. It has no user identity or per-user ownership. Provider endpoints return `adapter_pending`; missions can be queued/listed but are not executed.

Do NOT expose this backend as a public multi-user service. Before remote AI or missions, implement identity/session lifecycle, authorization, tenant isolation, secret management, TLS, rate limits/quotas, request bounds, retention/deletion, audit, idempotency, monitoring and cross-user negative tests.

## Master gap register

`docs/MASTER_AUDIT_AND_APP_TREE.md` tracks 51 findings:

- P0: real chat/provider adapters, streaming/cancel/retry, durable conversations, BOT runtime, Truth Core, independent verification, error recovery, tenant security, limits/quotas, deletion/retention, credential handling, Android/backend integration, test evidence, wrapper, device QA and network policy.
- P1: model routing/comparison, source/citation UI, projects, user-governed memory, documents, multimodal input, onboarding, usage/budget and audit.
- P2: RAG, knowledge graph, skill/fine-tuning pipelines, BOT collaboration, local model runtime, external tools and teams.
- Needs test: performance, backup/restore, telemetry privacy and release exposure.
- Undecided: bot-created-bot authority. It remains disabled.

The 53-item register is sourced from repository audit; F-051 records the malformed Kotlin source fix, F-052 the backend Unicode authentication fix, and F-053 the local backup import/restore feature.

## Toolchain

- JDK 17.
- Android Gradle Plugin 9.5.3.
- Gradle 9.6.0.
- Kotlin built-in support supplied by AGP 9.5.
- Compose compiler plugin 2.2.10.
- Compile SDK API 37.2, Build Tools 36.0.0, min SDK 26, target SDK 37.
- Termux device observed as ARM64/aarch64 with JDK 17 installed; Android SDK, `sdkmanager`, `adb`, and local Gradle were absent at last inspection.

## Current verification state

- GitHub source changes: confirmed.
- Kotlin syntax fix: source-level correction confirmed; compile NOT RUN.
- Theme store test source: added; test NOT RUN.
- Android APK build: NOT RUN on this remediation head.
- Android emulator tests: NOT RUN on this remediation head.
- Backend pytest: not rerun on this remediation head.
- Physical-device QA: NOT RUN.
- Gradle wrapper: not checked into Git.
- No release, production deployment or merge performed.

## Next actions

1. Run `bash scripts/termux-kotlin-setup.sh` in the user's Termux session and verify the Kotlin/JVM smoke test.
2. Confirm the latest CI run for this exact branch head. Current branch runs complete as failure within seconds, with blank `runner_name`, empty `steps`, and no downloadable logs (`BlobNotFound`). This appears to fail before runner steps; root cause is UNKNOWN and should be checked in repository Actions settings/GitHub service state.
3. Download `cgpt-lite-gradle-wrapper` artifact; inspect the scripts, wrapper JAR and properties; verify Gradle version and distribution checksum; commit authentic wrapper files under `android/`.
4. Run `cd android && ./gradlew :app:assembleDebug :app:testDebugUnitTest` on a clean checkout.
5. Run `./gradlew :app:connectedDebugAndroidTest` on an API 35 emulator and complete physical-device QA separately.
6. Execute the added backup import/restore instrumentation tests on API 35; add process-restart and physical-device recovery checks.
7. Complete the first real end-to-end AI conversation only after a provider/credential threat model, request cancellation, cost limits, persistent conversation model and error handling are defined.
8. Harden backend identity and tenant isolation before any remote mission execution or public exposure.

## Termux Kotlin setup (user-run)

The user's Termux cannot be controlled remotely. The repository now includes `scripts/termux-kotlin-setup.sh`; run it from the repository root:

```bash
bash scripts/termux-kotlin-setup.sh
```

The script adds a shell function that passes the Termux Jansi library path. This addresses the ARM64 Termux/Jansi issue reported by the Termux package maintainers.

This Kotlin CLI compiler is for Kotlin/JVM source experimentation; it does not replace the Android SDK or compile the Compose APK by itself. The script has not been executed on the user's phone.

## Handoff rule

Before continuing, re-fetch the current branch head, read `AGENTS.md`, `docs/REPOSITORY_STRUCTURE.md`, and `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md`, then continue from the highest verified milestone. Tests that were added but not run remain NOT RUN.
