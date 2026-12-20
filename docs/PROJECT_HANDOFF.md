# C~GPT-LITE — Authoritative Project Handoff

**Record type:** Canonical engineering handoff and continuation contract  
**Last reconciled:** 2026-12-19 21:24 (Asia/Dhaka)  
**Repository:** `casanovad112233-coder/C-GPT-LITE` (private)  
**Handoff branch:** `docs/authoritative-project-handoff`  
**Current source branch head:** `fix/p0-completion` @ `37dce52eb1d15b3f5abd82fc7c1601f5461b1c1c`  
**Current PR for source baseline:** [PR #4](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/4), open, not draft, base `main`  
**Default branch:** `main`; no merge or release authorized by this handoff.

> This file is the canonical continuation record for future engineering sessions. It is evidence-based and intentionally separates implemented source from executed tests and verified behavior. Update this document whenever branch state, architecture, acceptance, test evidence, blockers, or decisions materially change.

---

## 1. Mission and product intent

C~GPT-LITE is a **local-first Android AI workbench** built around:

**Reason → Execute → Audit**

The intended user workflow is:

**Ask → Choose → Work → Verify → Keep → Act**

The app preserves exactly five top-level destinations:

1. **Home** — the user's daily workspace and eventual conversation/task entry point.
2. **AI Hub** — provider/model connection, selection, routing, comparison, usage and cost controls.
3. **R&D** — the department for all eight planned BOTs, research missions, approvals and execution oversight.
4. **Knowledge** — user-governed notes, documents, source provenance, retrieval and citations.
5. **Settings** — preferences, privacy, storage, backup/recovery and account/service controls when implemented.

Product requirements: truthfulness, source provenance, user control, data integrity, security, cost transparency, auditability and recoverability. Do not silently reinterpret the product or add a sixth top-level BOT destination.

The available repository material confirms that R&D is the home for all eight BOTs, but does **not** specify the eight BOT names, exact specializations, protocol or authority. Do not invent them. BOT-created-BOT authority remains undecided and disabled.

## 2. Operating rules for all future work

### GitHub-only execution

The user explicitly requested that project work be performed through GitHub only. Therefore:

- Use the connected GitHub integration to inspect files, branches, commits, issues, pull requests and Actions.
- Make authorized source/documentation changes directly on dedicated GitHub branches.
- Use pull requests for reviewable changes; keep changes small and scoped.
- Use GitHub Actions as the build/test execution environment whenever possible.
- Read back every changed file and verify resulting commit SHA, branch head, PR state and CI run.
- Do not ask the user to run Termux, local Git, Gradle, Python, or shell commands as the default workflow.
- Do not claim access to a phone, emulator, Android SDK, local filesystem or private runtime unless an available tool actually provides it.
- If GitHub Actions cannot execute a required device test, record that gate as BLOCKED/NOT RUN and provide the exact missing evidence. Do not substitute source inspection for a runtime test.

### Safety and change control

- Preserve existing user data, identifiers, schemas, API behavior and unrelated work.
- Inspect before editing. Record finding ID, evidence, root cause, scope, acceptance criteria and rollback plan.
- Do not delete or overwrite data, rewrite history, force-push, merge to `main`, publish a release, deploy production, change secrets/permissions, or incur material charges without explicit approval.
- Never commit secrets, tokens, private keys, signing material, personal data, local databases or generated build outputs.
- Keep provider credentials off Android client source and APK constants; future privileged AI calls should be mediated by a properly secured service or a deliberately selected local model.
- Treat retrieved documents, model output, user content and tool responses as untrusted input. Authorization must be deterministic application logic, not prompt instructions.
- No BOT/agent may bypass allowlists, permissions, approval gates, budgets, audit or cancellation.
- Never represent a UI control, mock, plan, queued mission or placeholder adapter as live execution.

### Evidence vocabulary

- **VERIFIED** — directly confirmed by a successful tool result, build, test or authoritative record.
- **PARTIALLY VERIFIED** — some checks passed; remaining checks are listed.
- **IMPLEMENTED / NOT TESTED** — source exists; runtime behavior is not yet evidenced.
- **NOT RUN** — test/build was not executed.
- **FAILED** — an attempted operation/check failed; include evidence and scope.
- **BLOCKED** — a named permission, service, runner, device, dependency or tool prevents execution.
- **UNKNOWN** — evidence does not establish the cause or state.
- **ASSUMPTION / INFERENCE** — reasoned but not directly verified.

A successful workflow file is not proof that its job ran. A test source file is not a passing test. A successful APK compilation is not real-device verification.

## 3. Repository and branch state at handoff

### Repository

- Private GitHub repository: `casanovad112233-coder/C-GPT-LITE`.
- Default branch: `main`.
- Source baseline branch: `fix/p0-completion`.
- Current source branch head: `37dce52eb1d15b3f5abd82fc7c1601f5461b1c1c` (two-parent integration commit; prior remediation and then-current `main` are parents).
- Commit subject: `Merge main into fix/p0-completion`. The source tree is preserved from the prior remediation head.
- The branch is based on the richer `audit/fix` implementation line, not the older bootstrap branch.
- `main` was verified at `a4a19efc702b38aa59035469700da7126f44c3ba` during the reconciliation; it was not modified.

### Open pull requests observed

| PR | Head | Base | State | Draft | Purpose |
|---|---|---|---|---|---|
| [#4](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/4) | `fix/p0-completion` @ `37dce52` | `main` | Open, mergeable | No | P0 remediation, backup preview performance and main-history reconciliation |
| [#1](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/1) | `audit/fix` @ `9d993c1` | `main` | Open | Yes | Earlier broad Android/app implementation and audit |

PR #4 and PR #5 remain unmerged. The main-history reconciliation is recorded on the feature branch; no PR was merged and `main` was not changed.

### Other local-only history (not remotely verified now)

Earlier user-provided Termux diagnostics reported a clean working tree on `fix/p0-completion`, a preserved stash named `PRESERVE: Termux Gradle bootstrap` on `fix/android-build-bootstrap`, Java 17 and no installed Android SDK/adb/sdkmanager. These are historical user-reported facts, not current GitHub state. Do not apply or drop the stash, and do not require local work under the GitHub-only operating rule.

## 4. Architecture and technology baseline

### Android

- Standalone Android Gradle project root: `android/`.
- Application module: `:app`.
- Language/UI: Kotlin + Jetpack Compose.
- App ID / namespace: `com.cgptlite.app`.
- Minimum SDK: 26.
- Target SDK: 37.
- Compile SDK: Android API 37.2.
- Build Tools: 36.0.0.
- Java/JVM target: 17.
- Android Gradle Plugin: 9.5.3.
- Gradle distribution intended by CI: 9.6.0.
- Compose compiler plugin: 2.2.10.
- Local data: Android SQLiteOpenHelper database `cgpt_home.db`, schema v2.
- Existing v1 `home_tasks` table is retained; v2 adds `research_missions` and `knowledge_notes`.
- Workspace persistence is behind `WorkspaceRepository` / `LocalWorkspaceRepository`; ViewModels expose StateFlow and database work is intended for IO dispatchers.
- Provider preference is stored locally; it is not a provider connection or credential.

### Backend

- Python FastAPI prototype in `backend/cgpt_api/`.
- SQLite mission queue.
- Tests in `backend/tests/`.
- API version: `0.1.0`.
- Current authentication: one process-wide `CGPT_LITE_API_TOKEN` bearer token.
- Mission data is shared; there is no user identity, per-user ownership or tenant isolation.
- Provider endpoints explicitly return `adapter_pending`.
- Mission records can be queued/listed; no worker or BOT executor is implemented.
- **Security boundary:** do not expose this backend as a public multi-user service.

### Main repository paths

- `android/app/src/main/java/com/cgptlite/app/` — Android source.
- `android/app/src/test/` — JVM tests.
- `android/app/src/androidTest/` — Android instrumentation tests.
- `backend/cgpt_api/` — API prototype.
- `backend/tests/` — API tests.
- `.github/workflows/android.yml` — Android CI.
- `.github/workflows/backend-ci.yml` — backend CI.
- `docs/` — architecture, product, audit, acceptance and workflow documentation.
- `AGENTS.md` — repository-level engineering instructions.

## 5. Feature inventory — honest implementation boundary

| Area | Source-level state | Verification state / limitation |
|---|---|---|
| Home | Local task create/list/complete/delete | Android build and current-head tests not confirmed |
| AI Hub | Local preferred-provider selection; provider directory | No live adapters, credentials, model routing or comparison |
| R&D | Local research mission plans, status `PLANNED` | No BOT runtime, scheduler, worker, approval or execution |
| Knowledge | Local notes | No document ingestion, RAG, cloud indexing or knowledge graph |
| Settings | Theme preference, storage/privacy information, JSON export and validated import/restore flow | Backup merge/replace and safety-snapshot test sources exist; execution is pending |
| SQLite | v1→v2 additive schema migration | Migration test source exists; current-head execution not confirmed |
| Backend | Health, provider placeholder endpoint, authenticated mission create/list with bounded pagination | Shared token/no tenancy; no remote Android integration or executor |
| CI | Android and backend workflows exist. Repository Actions are enabled with `allowed_actions: all` | Since 2026-12-18 12:30Z, jobs fail before runner assignment. GitHub check-run annotation: billing/payment or spending limit. No current-head build or test evidence. Historical runner success on `audit/fix` is not current-head evidence |

### Implemented remediation records in source

- **F-051:** malformed Settings navigation source was corrected; Kotlin compile and navigation test still need successful execution.
- **F-052:** backend auth now compares UTF-8 bytes to avoid a non-ASCII credential causing a TypeError; regression test source exists; backend CI execution on the current remediation head remains unverified.
- **F-053 / F-040:** local JSON backup import/restore implementation includes version/format validation, 5 MiB limit, collection limits, duplicate-ID rejection, preview, merge with collision skips, explicitly confirmed replace, app-private safety snapshot and transactional SQLite writes. Test sources exist; emulator/device and recovery verification remain pending.
- **F-017:** Android CI bootstraps a Gradle 9.6.0 wrapper using an official distribution SHA-256 pin and attempts to upload wrapper files. The wrapper is not checked into the source tree at the inspected head.

## 6. Current CI failure — exact evidence

Inspected the GitHub Actions jobs for commit `58ab7cf26fee99d3cb08c15e16f48599856f1057`:

- Android CI run: [50379542179](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50379542179).
- Backend CI run: [50379542321](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50379542321).
- Both jobs completed with conclusion `failure` within seconds.
- Both job records reported an empty `steps` array, `runner_id: 0`, and an empty `runner_name`.
- The failure therefore occurred before any configured workflow step is evidenced as having run.
- Do not change Kotlin, Gradle, Python or app code as a speculative fix for this symptom.
- The check-run annotation that explains these symptoms is recorded in the verified-root-cause subsection below.

The Android workflow currently specifies JDK 17, Gradle 9.6.0, Android SDK setup, SDK packages, wrapper bootstrap, APK/JVM tests and API 35 emulator instrumentation. The backend workflow specifies Python 3.12, dependency installation/check, compileall and pytest. Workflow definitions are configuration, not execution evidence.

### Follow-up CI evidence on the handoff branch

The documentation branch itself also triggered both workflows on commit `0ae320e95bb59a8094f4fdb9f8d409482015686c`:

- Android push run: [50408475855](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50408475855).
- Backend push run: [50408475933](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50408475933).
- Android pull-request run: [50408499709](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50408499709).
- Backend pull-request run: [50408499714](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50408499714).

The inspected jobs for all four runs again completed as failures with empty steps, runner ID 0 and no runner name. This reproduces the pre-step failure on a separate documentation-only branch; it is not evidence of an Android or backend source regression.

A tracking issue was created: [Issue #6 — GitHub Actions jobs fail before runner steps start](https://github.com/casanovad112233-coder/C-GPT-LITE/issues/6). Use that issue to record runner/service diagnostics and close it only after a workflow actually executes and the required checks pass.

### Verified root cause — billing or spending limit (2026-12-19)

**Status: VERIFIED annotation. Sub-cause BLOCKED. Not an application defect.**

GitHub check-run annotations on the failed jobs, including the exact source-head Android job `155521982878` and the latest Backend CI `workflow_dispatch` job `155538793950`, return this failure message:

> The job was not started because recent account payments have failed or your spending limit needs to be increased. Please check the 'Billing & plans' section in your settings

Corroborating job facts, all directly read from the Actions API:

- `runner_id` is `0`, `runner_name` is empty, and `steps` is empty.
- Job log download returns HTTP 404 because no runner produced logs.
- The same annotation is present on the first 2026-12-18 failures (Android run [50294353363](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50294353363), job `155136703907`; Backend run [50294353388](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50294353388), job `155136693315`) and on later empty-step failures sampled the same day, including runs [50324111284](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50324111284) and [50372809273](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50372809273).
- Repository Actions permissions: `enabled: true`, `allowed_actions: all`. This is not an Actions-disabled or allowed-actions policy failure.
- The user billing API (`/users/casanovad112233-coder/settings/billing/actions` and shared storage) returned HTTP 403 `Resource not accessible by integration`. The annotation does not say whether the block is a failed payment, a spending limit of zero, or exhausted included minutes that now require paid usage. That sub-cause remains **UNKNOWN / BLOCKED**.
- Across 505 workflow runs, jobs still acquired GitHub-hosted runners through 2026-12-17. The last observed successful jobs were on `audit/fix`, not on the current source head:
  - Backend CI run [50177310558](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50177310558), job `154740719156`, runner `GitHub Actions 1000000952`, eight steps including `Run tests` concluded `success`. Head `1ac7a580e247`.
  - Android CI run [50154334176](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50154334176), job `154660090145`, runner `GitHub Actions 1000000740`, step `Build debug APK and run unit tests` concluded `success`. Head `28110b8d6b8e`.
- Those historical successes are **not** evidence that `fix/p0-completion` @ `58ab7cf` builds or that its tests pass.
- A Backend CI `workflow_dispatch` on `main` already reran after Issue #6 was opened: run [50411495292](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50411495292), job `155538793950`, same annotation, no steps. Do not dispatch or rerun Android/backend workflows again until the account owner changes billing or the spending limit. Another run will not assign a runner and will not produce build or test evidence.
- No repository setting, workflow YAML edit, Kotlin change, or Python change can clear this annotation. Changing the spending limit or payment method can incur charges and requires explicit account-owner action. It was not attempted.


## 7. Audit and acceptance register

The repository's master audit document is `docs/MASTER_AUDIT_AND_APP_TREE.md`. It records findings F-001 through F-053. Use its finding IDs as stable references; do not renumber them.

Important gaps:

### P0 — trustworthy foundation

- Real AI chat/provider integration, streaming, cancellation, retry and durable conversations are missing.
- Eight-BOT execution, Truth Core, independent verification and safe recovery are missing.
- Backend identity, user ownership and tenant isolation are missing.
- Rate limits, budgets, retention/deletion and audit controls are missing.
- Android-to-backend integration is missing.
- Current-head build/test evidence and real-device QA are missing.
- Authentic Gradle wrapper is not checked into the inspected source tree.
- Network permission/policy must be designed only when actual Android networking is introduced.

### P1 — complete core workflows

- Model selector/router and comparison.
- Citation/provenance UI and project-scoped context.
- User-governed durable memory.
- PDF/text/CSV ingestion and source-linked retrieval.
- Voice/image/camera input.
- Onboarding and provider connection journey.
- Usage/cost/budget transparency.
- Account/session lifecycle.
- Execution approvals, audit history, scheduling, pause/resume and notification workflows.
- Bengali/English localization and accessibility.
- ViewModel failure/retry, process restart and migration/recovery coverage.

### P2 — advanced capability

- RAG quality and retrieval evaluation, knowledge graph.
- Curated learning/skill pipeline and any fine-tuning pipeline.
- BOT-to-BOT collaboration and supervisor protocol.
- Local model runtime with device capability checks.
- Browser/external tools behind allowlists, approvals, audit and revocation.
- Team workspaces/RBAC only after single-user isolation is secure.
- Telemetry only with privacy controls and no prompt/secret leakage.

### P3 — release readiness

Accessibility, localization, low-bandwidth/offline behavior, battery/memory/performance, crash/ANR, device matrix, signing, reproducible builds, SBOM/dependency review, secret scanning, vulnerability checks, backup/restore drill, rollback and release notes.

## 8. Required feature lifecycle and evidence record

Every feature must progress through:

`DESIGNED → IMPLEMENTED → INTEGRATED → AUTOMATED_TESTED → DEVICE_TESTED → RECOVERY_TESTED → VERIFIED`

Do not skip a state. A failed or unrun gate blocks the next state.

For each feature, record:

- Stable finding/feature ID and user problem.
- User-visible behavior and explicit non-goals.
- Design, inputs/outputs, data ownership and acceptance criteria.
- Changed files and commit SHA.
- API/schema/provider versions and dependencies.
- Test names, exact command, CI run URL and actual outcome.
- Device/emulator model, Android version, test journey and result.
- Recovery, offline, timeout, cancellation, retry, process-death and rollback outcomes as applicable.
- Security/privacy/cost review.
- Known limitations, unresolved defects and rollback path.
- Final state and evidence.

## 9. Next work sequence — GitHub-only

### Gate 0 — reconcile repository records

1. Land this handoff through a reviewable documentation PR.
2. Update `README.md`, `docs/SESSION_HANDOFF.md`, `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md` and `docs/ANDROID_LOCAL_WORKFLOWS.md` to reference one consistent current status.
3. Resolve the backup-restore contradiction: source and detailed workflow docs show implementation exists; tests remain unexecuted. Do not say restore is absent.
4. Align the audit count: findings are F-001 through F-053, not an inconsistent 51/53 count.
5. Date all status claims and preserve historical baselines as historical, not current truth.

### Gate 1 — unblock GitHub Actions

1. **Done 2026-12-19.** Check-run annotations were read. The failure message is the billing/spending-limit annotation quoted in section 6.
2. **Done 2026-12-19.** Repository Actions are enabled and `allowed_actions` is `all`. User billing endpoints are not accessible with the current integration (HTTP 403).
3. **Blocked.** A GitHub-hosted runner cannot be provisioned while that annotation is returned. Historical runners on 2026-12-17 do not change the current block.
4. **Do not rerun yet.** A post-diagnosis Backend CI `workflow_dispatch` on `main` ([50411495292](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50411495292)) failed the same way. Rerun Android and backend workflows on `fix/p0-completion` only after the account owner confirms billing or the spending limit has been changed.
5. **Recorded.** Do not claim a current-head build or test pass. Do not edit application code to chase this annotation.

### Gate 2 — Android build reproducibility

1. Obtain the wrapper artifact only from a successful, checksum-verified CI run or generate it from the pinned official Gradle distribution in a functioning GitHub runner.
2. Review wrapper scripts, JAR and properties; do not fabricate or hand-author binaries.
3. Add the authentic wrapper under `android/gradle/wrapper/` and `android/gradlew*` on a review branch.
4. Build from a clean GitHub checkout; run `:app:assembleDebug` and `:app:testDebugUnitTest`.
5. Run API 35 emulator instrumentation tests, including backup restore, migration, theme and navigation tests.
6. Publish APK/artifacts only if artifact storage permits; report build and upload outcomes separately.

### Gate 3 — P0 product/data correctness

1. Execute backend pytest and compile checks on current head.
2. Add and run Android ViewModel error/retry and database reopen/process-restart tests.
3. Run backup merge/replace, collision, invalid input, safety snapshot and rollback tests.
4. Confirm all five tabs retain existing behavior and original local record IDs/schema meaning.
5. Do not claim physical-device verification from emulator tests.

### Gate 4 — first real AI conversation

Before adding broad provider/BOT features, design and implement one real end-to-end conversation:

- provider adapter contract and one initial provider;
- secure BYOK or hosted credential strategy;
- durable threads/messages/drafts;
- streaming, cancellation, timeout, bounded retries and clear provider errors;
- actual usage/cost reporting and configurable budget limits;
- Truth Core metadata: verified facts, assumptions, inferences, unknowns and source citations;
- prompt-injection-resistant tool boundary, deterministic authorization and audit;
- tests for success, invalid credential, rate limit, timeout, cancellation, partial stream, process restart and deletion.

Keep secrets out of APK/source/logs. Do not activate remote tool execution or BOTs until backend identity/tenant boundaries and approval/audit gates are verified.

### Gate 5 — BOT, Knowledge and release expansion

Proceed only after the P0 foundation and first AI journey are verified. Define each BOT's role and authority with the user; implement least privilege, tool allowlists, budget, timeouts, approvals, audit and rollback. Add Knowledge ingestion/RAG with provenance and access filtering. Complete release security/device/performance/privacy gates before a production release.

## 10. Documentation precedence and known reconciliation work

When documents disagree, use this order until they are reconciled:

1. Latest verified source tree and exact commit.
2. Latest successful test/build evidence for that exact commit.
3. `AGENTS.md` repository constraints.
4. This authoritative handoff.
5. Detailed feature docs and audit register.
6. README summaries and older handoffs.

Known inconsistencies at the inspected baseline:

- README says import/restore is not implemented, but `AGENTS.md`, `docs/SESSION_HANDOFF.md`, `docs/MASTER_AUDIT_AND_APP_TREE.md` and `docs/ANDROID_LOCAL_WORKFLOWS.md` describe implemented import/restore code with tests pending.
- Some historical docs say 51 findings while the master register has F-001…F-053.
- Older PR #1 and architecture/audit snapshots describe earlier feature state. Preserve them as history but do not copy their older status into current reports.
- Current source baseline PR #4 is open and not draft; PR #1 is open and draft. Do not describe both as Draft.
- CI run failures are pre-step failures; root cause remains UNKNOWN.

## 11. Documentation change record

- Documentation branch: `docs/authoritative-project-handoff`.
- Documentation PR: [#5](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/5), open, not draft, mergeable, targets `fix/p0-completion`.
- No pull request has been merged. `main` remains unchanged; `main` was integrated into the feature branch through the two-parent commit recorded in section 14.
- Files changed in PR #5: `docs/PROJECT_HANDOFF.md`, `README.md`, `docs/SESSION_HANDOFF.md`, `docs/ANDROID_LOCAL_WORKFLOWS.md`, `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md`.
- These are documentation changes only. They have been read back from GitHub; no build/test success is implied.

## 12. Current completion statement

**PARTIALLY VERIFIED:** source structure, branch head, product intent, feature boundaries, workflow files and CI job metadata were inspected through GitHub.

**NOT VERIFIED:** successful Android build, JVM tests on the current head, emulator instrumentation tests, current-head backend pytest, physical-device behavior, real AI provider connectivity, BOT execution, RAG, tenant isolation, production readiness or release.

**BLOCKER:** GitHub Actions billing/spending-limit runner restriction remains unresolved. The latest Android and backend push runs for the reconciled source head failed; no build or test result is established.

**No merge, release, production deployment or destructive change has been performed as part of this handoff preparation.**

---

## 13. Continuation checklist

- [ ] Re-fetch repository and branch heads before every write.
- [ ] Read `AGENTS.md` and this handoff before broad changes.
- [ ] Work on a dedicated GitHub branch.
- [ ] Inspect existing files and tests before edits.
- [ ] Record finding ID, root cause and acceptance criteria.
- [ ] Make the smallest safe change.
- [ ] Add tests that assert behavior and failure paths.
- [ ] Run checks in GitHub Actions and inspect actual results.
- [ ] Read back changed files and inspect the diff.
- [ ] Update audit, README and handoff in the same change.
- [ ] Verify commit SHA, PR head and CI run association.
- [ ] Keep `main` unchanged unless the user explicitly approves merge.


## 14. Latest GitHub reconciliation — 2026-12-19 21:24 Asia/Dhaka

**Source branch reconciliation: VERIFIED.** The `fix/p0-completion` branch now points to merge commit `37dce52eb1d15b3f5abd82fc7c1601f5461b1c1c`, with parents `58ab7cf26fee99d3cb08c15e16f48599856f1057` and `a4a19efc702b38aa59035469700da7126f44c3ba` (`main` at the time of integration). Its tree is unchanged from the remediation head; the integration commit records both histories without discarding the existing implementation. Review confirmed the branch retains the main-line backend CI additions, UTF-8 bearer-token handling and regression coverage, together with the bounded mission pagination and its tests.

- `main` remains at `a4a19efc702b38aa59035469700da7126f44c3ba`; no write was made to `main`.
- PR #4 remains open, not draft, not merged, and GitHub now reports it as mergeable. It targets `main`.
- PR #5 remains open, not draft, not merged, and GitHub now reports it as mergeable. It targets `fix/p0-completion` and its head includes the updated source baseline as a parent.
- New push-triggered Actions runs for source commit `37dce52eb1d15b3f5abd82fc7c1601f5461b1c1c` failed: Android run [50541497182](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50541497182) and Backend run [50541497198](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50541497198). Job metadata did not provide step results; no build or test pass is established. The previously verified billing/spending-limit runner blocker remains unresolved. Do not dispatch or rerun until the account owner confirms the billing/spending limit is fixed.

**Merge boundary:** conflict/history reconciliation happened only on the feature and documentation branches. PR #4 and PR #5 have not been merged into their base branches. No release or deployment occurred.

---

## 15. Current continuation record — 2026-12-20 (Asia/Dhaka)

This section supersedes earlier branch, PR, CI and completion statements above wherever they conflict. Earlier entries are retained as historical evidence and must not be used as current status.

### Verified repository and PR state

- PR #4 was merged into `main` on 2026-12-19; merge commit: `db9cdd9de3f41eff9cb2c88d97a6e9f243bb1009`.
- PR #2 was merged into `main`; merge commit: `a4a19efc702b38aa59035469700da7126f44c3ba`.
- PR #5 was merged into `fix/p0-completion`; merge commit: `01e466fc40228a73deba100bccc007d976631d7c`.
- PR #1 remains Draft/Open and unmerged.
- PR #7 was closed without merge because its branch diverged after the base handoff changed. Its source was preserved and reapplied on a clean branch.
- PR #8 is the active Draft/Open workflow-engine PR, targeting `fix/p0-completion`: https://github.com/casanovad112233-coder/C-GPT-LITE/pull/8
- Current PR #8 head at this record: `5289162101ed6e7a844a99a1fdd9ea357a336d85`.
- Branch `feat/durable-workflow-engine-current` is based directly on `fix/p0-completion` at `01e466fc40228a73deba100bccc007d976631d7c`. GitHub compare reports it ahead by eight commits and behind by zero.
- No merge of PR #8, force-push, release, production deployment or direct change to `main` was performed.

### Durable workflow engine — implemented, not yet tested

Files:
- `backend/cgpt_api/workflows.py`
- `backend/cgpt_api/main.py`
- `backend/tests/test_api.py`
- `docs/WORKFLOW_ENGINE.md`
- `docs/SESSION_HANDOFF.md`

Implemented:
- SQLite-persisted workflow and step state.
- Dependency graph validation: workflow-local unique step IDs, known dependencies, no self-dependency, duplicate dependency or cycle.
- Authenticated create/read and start/complete/fail/retry endpoints.
- Dependency completion required before a step starts.
- Transactional state transitions.
- Workflow/step composite primary key, fixing a collision where different workflows could not reuse a step ID.
- Tests for dependency gating, completion, invalid graph rejection, fail/retry, auth, workflow-local ID reuse, invalid transitions, missing resources, and persistence after API module reinitialization.

This is a workflow state engine, **not** an AI executor. No provider adapter, live LLM call, BOT runtime, background worker, tenant isolation, distributed locking, scheduling, cancellation, pause/resume, or versioned artifact store is implemented. The shared-token backend remains unsuitable for public multi-user exposure.

### CI and verification

- Earlier PR #8 head `dc34543e88d615c1a5223b532b5165312bc0f711` had Backend CI run [50542578020](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50542578020), job `155953517086`, and Android CI run [50542577995](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50542577995), job `155953517688`. Both failed without exposed step details or downloadable job logs.
- No CI run for the current PR #8 head was returned by the connected GitHub integration at the last check.
- The precise cause for the exact PR #8-head failures is **UNKNOWN**. Earlier historical check-run annotations identified a billing/payment or spending-limit start restriction, but do not attribute the newer failures to that exact cause without their own annotation evidence.
- Backend pytest, compileall, Android build, JVM tests, API 35 emulator tests and physical-device QA are **NOT VERIFIED** on the current PR #8 head. Test sources are not test results.

### CI blocker issue

Issue #6 remains open: https://github.com/casanovad112233-coder/C-GPT-LITE/issues/6

Its acceptance checklist was corrected. Only the historical billing/spending-limit annotation is marked confirmed. Current runner assignment, current-head workflow execution, successful backend tests and Android build/instrumentation remain unchecked. The account-level sub-cause (failed payment, spending limit or quota) is not known from the available integration.

### Next engineering sequence

1. Resolve GitHub Actions runner/account restriction with the account owner; do not repeatedly dispatch while jobs fail before steps.
2. Run backend dependency validation, compileall and pytest on exact PR #8 head.
3. Complete Android clean-checkout build, JVM tests and API 35 emulator tests; physical-device QA remains separate.
4. Add workflow executor leases, idempotency and ownership before background execution.
5. Establish identity/tenant isolation, rate limits, budget enforcement, audit and secret handling before any remote multi-user or BOT execution.
6. Implement one real provider-backed conversation with streaming, cancellation, timeout, bounded retries, usage accounting, durable threads/messages and Truth Core provenance.
7. Integrate Android workflow/chat UI only after API and security contracts pass.

**Current feature status:** workflow engine source and documentation are **IMPLEMENTED / NOT TESTED**. Product goal is not complete. No release or production-readiness claim is made.


---

## 2026-12-20 — live repository reconciliation

**Verified from GitHub during this session:**

- `main` is at `db9cdd9de3f41eff9cb2c88d97a6e9f243bb1009`. Its commit is the merge of PR #4, “perf(settings): validate backup preview off the main thread”.
- `fix/p0-completion` is at `c82f684376064aafd0c953aee6ec12cc0b52f544` at the time of this inspection.
- Comparing `main...fix/p0-completion`: status `diverged`, 27 commits ahead and 1 behind; merge base `37dce52eb1d15b3f5abd82fc7c1601f5461b1c1c`.
- PR #4 is **merged into main**. Earlier statements in this document that PR #4 remained open are stale.
- PR #8 is **merged into fix/p0-completion**, not into main. It added the durable dependency-aware workflow engine. Its merge does not itself establish that the workflow engine is on main.
- PR #1 remains **Draft/Open** and targets main. Preserve this state.
- The current branch still contains work beyond main, including the workflow-engine implementation and its tests. Do not force-push, rewrite history, or merge further changes without the required review/approval.

### Current CI evidence

For commit `c82f684376064aafd0c953aee6ec12cc0b52f544`, GitHub returned Android push run `50548382377` and Backend push run `50548382374`; both concluded `failure`. Their jobs have no exposed steps, and downloading their logs returned `BlobNotFound`. The exact cause of these two latest runs is **UNKNOWN**.

A previous check-run annotation, documented in Issue #6, explicitly reported an account payment/spending-limit restriction on earlier jobs. That historical annotation must not be treated as proof of the cause of the latest runs without a matching annotation. Do not repeatedly dispatch workflows while runner execution is unavailable.

### Next safe actions

1. Inspect the single main-only commit / ancestry difference and verify the branch tree before any reconciliation.
2. Keep PR #1 Draft/Open and do not merge to main.
3. Resume CI only when runner availability is confirmed; then run backend tests, Android build/JVM tests, and API 35 instrumentation on the exact current head.
4. Review and check in authentic Gradle Wrapper files only after obtaining and verifying the official artifact/checksum.
5. Keep physical-device backup/restore and process-restart QA separate from emulator CI.

**No application source code, PR state, billing setting, or deployment was changed. This documentation update advanced only the `fix/p0-completion` branch.**


---

## 2026-12-21 — current continuation and provider adapter branch

This section supersedes older source/feature status above where it conflicts. Historical records are retained.

### Git state
- Integrated source baseline inspected at `aa69bb4b0dc1b17a3c0d7e11ec13ff716c74b4de`, merge commit for PR #9.
- Android API 26 theme lint correction is on draft PR #12: https://github.com/casanovad112233-coder/C-GPT-LITE/pull/12. It targets `fix/p0-completion`; it has not been merged.
- DeepSeek and Z.AI GLM adapter implementation is on `feat/deepseek-zai-provider-adapters`, based on the lint-fix branch. Draft PR #13 is open and targets the lint-fix branch: https://github.com/casanovad112233-coder/C-GPT-LITE/pull/13. Current inspected head: `df011d3d829603364f3c51a21bbb2395c4a98337`.
- `main` was not modified by this work. No release, deployment, force-push or merge was performed.

### Current provider source scope
- Anthropic Messages API remains implemented.
- Added DeepSeek and Z.AI GLM server-side OpenAI-compatible Chat Completions adapters.
- Android sends the selected provider in `X-CGPT-Provider`; available adapter selections are Claude, DeepSeek and Z.AI GLM. Unsupported OpenAI/Gemini/Grok choices remain disabled.
- Provider credentials and model IDs are server environment configuration only. No provider secret is included in Android or Git.
- Provider readiness endpoint reports configured/not-configured status.
- Added backend contract tests for both adapters, provider selection, missing keys, HTTPS base URL validation and readiness.
- Existing local lexical retrieval context is sent as untrusted system context to each adapter.
- Chat history remains session-only; streaming/cancellation, durable persistence, user identity, tenant isolation, budget enforcement and BOT execution are not implemented.

### Verification evidence and limitations
- On the integrated baseline before the API 26 theme fix, a diagnostic Android build completed Kotlin compilation and APK assembly, then failed `:app:lintDebug` because `android:windowLightNavigationBar` was declared in base `values/` resources while minSdk is 26. The correction moves the attribute to `values-v27/`.
- Backend test run on the integrated baseline: 25 passed, 1 warning, in an isolated Python 3.12 environment. This does not verify the subsequent provider branch.
- GitHub Actions push runs for PR #12's head `e691dd02302db4e7b70b6eda7c32dc37f4ef45e2`: Android [50666043547](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666043547) and Backend [50666043656](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666043656), both failed before exposing any steps; job log download returned BlobNotFound.
- GitHub Actions push runs for provider head `df011d3d829603364f3c51a21bbb2395c4a98337`: Android [50666360788](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666360788) and Backend [50666360782](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666360782), both failed with empty step arrays and no downloadable logs. The exact cause is UNKNOWN; do not attribute it to the historical billing annotation without current annotation evidence.
- The provider branch has **NOT VERIFIED** backend tests, Android compilation/JVM tests, emulator instrumentation, or live provider connectivity. Source-level tests were added, but no runner executed them.
- No API keys were supplied or accessed. No live calls to Anthropic, DeepSeek or Z.AI were made.
- The backend remains shared-token and single-user only; do not expose it as a public multi-user service.

### Next actions
1. Review the provider branch diff and run backend tests plus compileall on the exact branch head.
2. Run Android lint, assembleDebug and JVM tests on the exact branch head; confirm the API 26 theme lint is resolved.
3. Add or verify a CI run for the exact provider branch head; do not report tests as passed without result evidence.
4. Add integration tests for selected-provider header routing and no-secret leakage.
5. Only after server-side keys are configured by the account owner, run a controlled live provider smoke test with a low-cost bounded request.
6. Design durable chat history, cancellation/streaming, usage/cost budgets and user/tenant identity before public or multi-user deployment.
7. Keep BOT execution read-only until tool permissions, approvals, audit, idempotency, ownership and recovery are implemented and tested.
