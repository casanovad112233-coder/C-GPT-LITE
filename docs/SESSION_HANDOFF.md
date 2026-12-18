# C~GPT-LITE — Engineering handoff

**Handoff updated:** 2026-12-18  
**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Working branch:** `audit/fix`  
**Draft PR:** https://github.com/casanovad112233-coder/C-GPT-LITE/pull/1  
**Last inspected branch head before this handoff file:** `19eabe899e6803d45dcaa6841a3f2a9810d721fc`

## Goal and working rules

Build C~GPT-LITE as a dependable local-first Android AI workbench. Preserve five tabs: Home, AI Hub, R&D, Knowledge, Settings. Keep truth, evidence, permissions, data integrity and auditability in the core architecture. Do not claim unimplemented features are live. Do not merge to `main` or deploy without explicit approval.

Work method: inspect → reproduce → root-cause fix → tests → verify → document. Never delete user data silently.

## Current implementation state

### App architecture

- `MainActivity.kt`: lifecycle host only.
- `AppNavigation.kt`: five-tab navigation and ViewModel wiring.
- `home/HomeScreen.kt`: local task UI.
- `workspace/WorkspaceScreens.kt`: local R&D mission planner and Knowledge notes.
- `settings/ControlScreens.kt`: provider preference and Settings/export UI.
- `home/HomeViewModel.kt`, `workspace/WorkspaceViewModel.kt`: StateFlow UI state and operations.
- `data/WorkspaceRepository.kt`: repository boundary; SQLite I/O on `Dispatchers.IO`.
- `data/local/LocalWorkspaceDatabase.kt`: versioned SQLite database.
- `home/WorkspaceModels.kt`: task, mission, note models and title validation.
- `settings/ProviderPreferenceStore.kt`: app-private local provider preference.

### Local data

- Existing database filename remains `cgpt_home.db`.
- Schema v1 `home_tasks` table is preserved.
- Schema v2 adds `research_missions` and `knowledge_notes`.
- Settings can export tasks, mission plans and notes as a versioned JSON snapshot using Android's document picker.
- No import/restore yet. Verify exported JSON before relying on it as a backup.
- Provider preference is local metadata only; no provider is connected.

### Actual tab workflows

| Tab | Real behavior | Not implemented |
|---|---|---|
| Home | Create, complete, refresh, confirmed-delete local tasks | AI chat |
| AI Hub | Persist preferred provider selection | Provider adapter, credentials, model calls |
| R&D | Create/delete local mission plans | BOT execution, scheduler, backend submission |
| Knowledge | Create/delete local notes | Cloud indexing, RAG, document ingestion |
| Settings | Privacy/network status; export local records to JSON | Import/restore, cloud sync, account management |

Draft inputs are cleared only after successful writes. Loading/error/empty/retry states exist in local workflows. There is no remote service yet, so network-dependent controls are not falsely shown as connected.

## Automated tests added

- JVM: four Home task title validation tests.
- Android instrumentation: all five navigation destinations; preferred provider preference persistence; Home task save and completion; R&D mission creation; Knowledge note creation; v1→v2 migration preserves an existing Home task; JSON export includes tasks, missions and notes; Settings export entry point is visible.
- Android CI runs debug build + JVM tests + API 35 emulator `connectedDebugAndroidTest`.
- Android and Backend workflows now use per-branch concurrency to cancel stale validation runs.

## Verification state — do not overclaim

At handoff time, latest GitHub Actions runs are queued:
- Android CI run: `50173866418` (queued)
- Backend CI run: `50173866475` (pending)

Therefore the current source has **not yet been CI-verified**. A previous Backend CI run passed on an earlier commit (`50171849811`); this is not proof for the current head. Prior Android artifact upload encountered a GitHub Actions storage-quota failure. No physical Android device/emulator QA has been performed in this session.

## Open blockers and risks

1. CI queue is pending; compile/test failures may still be present.
2. Gradle Wrapper scripts/JAR/properties are absent; CI uses Gradle 9.6.0 directly.
3. Android emulator tests are newly wired but not yet observed passing.
4. Local JSON export exists; import/restore and conflict preview are not implemented.
5. No physical-device QA; inspect keyboard, scroll, TalkBack, font scaling, lifecycle and restart persistence.
6. No live AI chat/provider adapters or secure credential flow.
7. R&D missions are local plans only; no BOT runtime.
8. Backend is prototype-only: shared bearer token, no user/tenant ownership, rate limits or retention controls. Do not expose publicly.
9. Android backup is disabled; uninstall/clear-data can destroy local records. Export and verify first.

## Next steps on PC

1. Pull latest `audit/fix` branch; confirm clean working tree and PR head before editing.
2. Check runs `50173726642` and `50173726610`; if queued, wait. If failed, inspect exact logs and fix the first root cause only.
3. Confirm `assembleDebug`, JVM unit tests and emulator instrumentation tests pass. Check artifact upload separately.
4. On a physical Android device, install the debug APK and verify the existing Home task database migrates without data loss. Do not clear app storage.
5. Test export via Android document picker and inspect the JSON file.
6. Add import/restore only with schema validation, preview, explicit merge/replace choice, backup-before-restore and rollback.
7. Continue app workflows after the local data foundation is verified; implement secure provider connection before real AI chat.
8. Keep PR #1 Draft/Open. Never merge to `main` without explicit approval.

## Product boundaries

- “PLANNED” does not mean running.
- “Preferred provider” does not mean connected.
- JSON export does not mean restore is supported.
- Local SQLite persistence does not mean cloud backup.
- Self-healing means diagnosed and recoverable failures under policy; never silent self-modification or bypassing permissions.

## Continuation update — 2026-12-18 18:35 +06:00

**Latest inspected PR head before this update:** `f286401b9867d949faf3bacf5b550f926c6410b6`  
**Latest CI runs inspected:** Android `50294361927`; Backend `50294361993`. Both concluded failure.  
**Log retrieval:** GitHub Actions job-log retrieval returned `404 BlobNotFound` for both jobs; job-step details were unavailable. The precise root cause of these two failures is therefore UNKNOWN, not proven to be an application-code failure.

### Verified follow-up change

- Android CI had a known independent failure mode: artifact upload can fail when GitHub Actions artifact storage quota is exhausted, even after build/tests succeed.
- Changed APK upload to best-effort with `continue-on-error: true`; build and test failures still fail the job. This prevents optional artifact storage from masking the actual build/test result.
- Commit: `db1f259d9d220ccf8f04b1531a188a094e2ff26f` on `audit/fix`.
- PR #1 remains Draft/Open and targets `main`; no merge performed.
- CI runs for this new commit were not yet visible at the time of this update. Do not claim this change is CI-verified.

### Important investigation notes

- `docs/MASTER_AUDIT_AND_APP_TREE.md` records an Android CI history where APK upload failed from storage quota and `testDebugUnitTest` was `NO-SOURCE`; this is separate from the later emulator boot timeout. Keep these failure modes distinct.
- Current Android workflow pins `ubuntu-24.04`, installs SDK platform `android-37.2`, builds with Gradle 9.6.0, and runs API 35 emulator instrumentation tests.
- Backend remains a shared-token prototype with one global missions table. Do not expose it as a multi-user service.
- Gradle Wrapper, import/restore, live provider/chat, authenticated user/tenant isolation, real BOT execution and RAG remain unimplemented.

### Next actions

1. Recheck CI for commit `db1f259d9d220ccf8f04b1531a188a094e2ff26f` and inspect run/job metadata. If logs remain unavailable, use GitHub Actions UI or downloadable logs from the user's PC rather than guessing.
2. Fix the first actionable CI root cause with evidence. Ensure `testDebugUnitTest` has actual source tests or remove the misleading task expectation only after confirming instrumentation coverage; do not label `NO-SOURCE` as unit-test success.
3. Add a real Gradle Wrapper (scripts, JAR, properties) and verify clean checkout using the wrapper; do not handcraft a fake wrapper JAR.
4. Continue P0 database restart/migration and safe import/restore implementation with backup-before-restore, preview, explicit merge/replace, transaction/rollback and integrity checks.
5. Keep PR Draft/Open and `main` unchanged until explicit user approval.

**Status rule:** the artifact-upload change is IMPLEMENTED, but its CI effect is NOT VERIFIED. Physical-device QA remains NOT DONE.
