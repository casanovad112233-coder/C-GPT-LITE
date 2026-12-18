# C~GPT-LITE — Current Engineering Handoff

**Updated:** 2026-12-18  
**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Working branch:** `audit/fix`  
**Draft PR:** [#1](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/1) — targets `main`; not merged.  
**Current branch head at handoff preparation:** `592cf3d2969671986c894470ecdf29dfa6ddb06c` (subsequent documentation commits may advance it; always re-fetch PR head before editing).

## Goal and non-negotiable rules

Build a dependable local-first Android AI workbench around **Reason → Execute → Audit**. Preserve five tabs: Home, AI Hub, R&D, Knowledge, Settings.

Truth, evidence, permissions, data integrity, maintainability and recovery are core requirements. Every fix needs a finding, evidence, root cause, acceptance criteria, tests and an honest status. Never claim an unimplemented feature, unrun test, unavailable device check, or unverified deployment as complete.

Do not merge to `main`, force-push, deploy production, spend money, or perform destructive data changes without explicit approval.

## Repository organization

- `AGENTS.md` — repository-wide instructions for developers and AI agents.
- `docs/REPOSITORY_STRUCTURE.md` — audited app tree, module ownership, file placement, keep/delete rules and build entry points.
- `README.md` — project entry point and quick links.
- `android/` — Android Kotlin/Compose client.
- `backend/` — FastAPI prototype.
- `.github/workflows/` — Android and backend CI.
- `docs/` — architecture, product strategy, acceptance standard, audit register, feature specs and handoff.

## Audited Android source map

- `MainActivity.kt`: lifecycle host.
- `AppNavigation.kt`: five-tab navigation and ViewModel wiring.
- `CgptLiteTheme.kt`: current fixed Material 3 dark color scheme.
- `home/`: Home screen, ViewModel and workspace models.
- `workspace/`: R&D and Knowledge screens/ViewModel.
- `settings/`: AI Hub/Settings screens and local provider preference.
- `data/WorkspaceRepository.kt`: repository boundary.
- `data/local/LocalWorkspaceDatabase.kt`: versioned SQLite database.
- `src/test/`: JVM tests.
- `src/androidTest/`: Compose/navigation/database instrumentation tests.

Full audited tree and ownership rules are in `docs/REPOSITORY_STRUCTURE.md`.

## Actual feature state — do not overclaim

| Tab | Implemented | Not implemented |
|---|---|---|
| Home | Local task create/complete/delete | AI chat |
| AI Hub | Persist preferred provider locally | Provider connection, credentials, model calls |
| R&D | Local mission plans with `PLANNED` status | BOT execution, scheduler, remote mission submission |
| Knowledge | Local notes | RAG, document ingestion, cloud indexing |
| Settings | Local information and JSON export | Import/restore, cloud sync, account management |

Database `cgpt_home.db`: schema v1 `home_tasks` preserved; schema v2 adds `research_missions` and `knowledge_notes`. Export is not restore. Preferred provider is not connected.

Backend is a prototype with shared bearer-token access and no user identity/tenant isolation. Do not expose publicly as a multi-user service.

## Repository cleanup performed

- Added root `AGENTS.md` with project boundaries, engineering workflow, data safety, Git rules, security boundaries and test expectations.
- Added `docs/REPOSITORY_STRUCTURE.md` with the audited app tree, module ownership, file placement rules, keep/delete policy and build entry points.
- Reworked `README.md` into the project entry point with links to the canonical engineering documents.
- No tracked files were deleted: the audited tree contained no obvious generated build output, IDE state, local database, cache, APK, or secret. Existing docs contain valuable product decisions, acceptance criteria, audit history and handoff context.
- Root `.gitignore` already excludes the main build/IDE/Python/cache/database/environment/signing-key patterns.
- Gradle Wrapper is absent; add authentic wrapper scripts/JAR/properties and verify them rather than fabricating binaries.

## CI and verification

The latest previously inspected CI job logs could not be retrieved (GitHub returned `404 BlobNotFound`), so the exact failure root cause was UNKNOWN. The current documentation-only commits have not yet been independently verified by a fresh CI run in this handoff.

- Android workflow: `.github/workflows/android-ci.yml`; builds debug APK, runs JVM test task and API 35 emulator instrumentation.
- Backend workflow: `.github/workflows/backend-ci.yml`.
- Historical CI results are not proof for the current branch head.
- No physical-device QA has been evidenced.
- No local Android Studio/emulator or developer PC shell has been verified in this environment.

## Railway status

Railway project discovery returned an empty accessible-project list in this session. No Railway project, service, deployment, domain, or database was created or modified. Railway is not required to organize the GitHub source tree. Revisit Railway only when a specific backend/service deployment target is identified and available.

## Current structural findings / next steps

1. Re-fetch PR #1 and current branch head before any further edit; PR metadata showed `mergeable: false` after the latest documentation commits. Investigate the reason before attempting any merge or branch operation.
2. Trigger/check Android and backend CI for the exact current head; inspect actionable logs. Do not guess at previous log failures.
3. Add authentic Gradle Wrapper and verify clean-checkout build.
4. Inspect and validate the Android toolchain/dependency versions and CI runner/SDK compatibility.
5. Continue app feature implementation only through the finding → root cause → design → implementation → integration → automated tests → device tests → recovery tests → verified lifecycle.
6. Implement independent theme selection from the existing fixed `CgptLiteTheme.kt` and the existing theme/device specification.
7. Continue secure provider connection and real AI chat only after credential storage, auth, cancellation, cost limits and error handling are designed.
8. Add safe import/restore only with schema validation, preview, explicit merge/replace, backup-before-restore, transaction/rollback and integrity verification.
9. Keep PR #1 Draft/Open and `main` unchanged until explicit approval.

## Handoff rule

Before continuing, read `AGENTS.md`, `docs/REPOSITORY_STRUCTURE.md`, and `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md`. Re-check the live branch head and PR state. Update this file with exact commits, tests actually run, results, blockers and next actions after each substantial work session.
