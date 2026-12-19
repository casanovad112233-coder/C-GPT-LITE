# C~GPT-LITE — Complete Project Handoff & Completion Plan

**Document purpose:** Single-entry continuation handoff for developers and AI coding agents. This document consolidates the product mission, current implementation boundary, repository state, known blockers, fix order, verification rules and next actions. It supplements (does not replace) the detailed finding evidence in `docs/MASTER_AUDIT_AND_APP_TREE.md` and the acceptance gates in `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md`.

**Prepared:** 2026-12-20 (Asia/Dhaka)  
**Repository:** `casanovad112233-coder/C-GPT-LITE` (private)  
**Default branch:** `main`  
**Working remediation branch:** `fix/p0-completion`  
**Branch head observed before this handoff commit:** `b3318d098e5cc3e8a3c753f54c6e2d07baba906b`  
**PR #8:** merged into `fix/p0-completion`; NOT merged into `main`.  
**Release/deployment:** none authorized or claimed.

---

## 1. Mission — preserve this direction

C~GPT-LITE is a **local-first Android AI workbench** built around:

**Reason → Execute → Audit**

The intended user journey is:

**Ask → Choose → Work → Verify → Keep → Act**

Keep exactly five top-level destinations:

1. **Home** — daily workspace, task capture and eventual AI conversation entry.
2. **AI Hub** — provider/model connections, selection, routing, comparison, usage and cost controls.
3. **R&D** — the department for all eight planned BOTs, research missions, approvals and execution oversight.
4. **Knowledge** — user-governed notes/documents, provenance, retrieval and citations.
5. **Settings** — preferences, privacy, storage, backup/recovery and account/service controls when implemented.

Do not create a sixth top-level BOT destination. Do not reinterpret a feature improvement as a separate project. New requirements should be attached to this mission and the relevant existing module unless the product owner explicitly authorizes a separate project or scope change.

### Non-negotiable product principles

- Truthfulness and evidence before confident presentation.
- User control, consent and transparent permissions.
- Data integrity and recoverability; no silent destructive overwrite.
- Project/context separation and user-governed memory.
- Secure credential handling and least privilege.
- Cost transparency and bounded resource use.
- Auditable execution; plans and queued records are not execution.
- No BOT/agent bypasses deterministic permissions, tool allowlists, approval gates, budgets, audit or cancellation.
- Keep remote execution disabled until security and recovery gates pass.

### Unknown product decisions — do not invent

- The names and exact specializations of the eight BOTs.
- Their communication protocol, tool scope and authority.
- Whether a BOT may create another BOT (must remain disabled until explicitly decided).
- Hosted versus BYOK provider business model and any paid service commitments.
- Supported on-device model/device targets.
- Public launch, team workspace and billing scope.

Record proposals separately as proposals; do not silently convert them into approved requirements.

---

## 2. Current repository and branch state

**Verified from GitHub repository metadata at handoff:**

- Repository is private; default branch is `main`.
- `fix/p0-completion` exists at `b3318d098e5cc3e8a3c753f54c6e2d07baba906b` before this document commit.
- `main` was observed at `db9cdd9de3f41eff9cb2c88d97a6e9f243bb1009` before this document commit.
- PR #8 is closed/merged, base `fix/p0-completion`, merge commit `b3318d098e5cc3e8a3c753f54c6e2d07baba906b`. It is not a merge into `main`.
- Other branches observed include `audit/fix`, `feat/durable-workflow-engine-current`, `fix/android-build-bootstrap`, `fix/backend-auth-ci-hardening`, and documentation/feature branches. Do not delete or rewrite branches as cleanup without explicit approval.
- Repository instructions say PR #1 and PR #2 remain Draft/Open and `main` must remain unchanged absent explicit approval. Re-fetch PR state before any future PR/merge action.

**Important:** This handoff commit will advance `fix/p0-completion`. Re-fetch its resulting head SHA after commit and record it in the next handoff update. Do not use the pre-commit SHA as the new head.

### Git change-control

- Work on `fix/p0-completion` unless an explicit branch plan is agreed.
- Prefer small, focused commits and reviewable PRs.
- Do not merge to `main`, force-push, rewrite history, delete branches, publish a release, deploy production, alter account billing/settings or incur paid charges without explicit authorization.
- Read before edit; read back after edit; verify resulting commit/branch/PR and relevant CI.
- Preserve existing IDs, schemas, history, records and API contracts. Database changes require additive migration where feasible, backup and rollback tests.

---

## 3. Architecture and technology baseline

### Android client

- Kotlin + Jetpack Compose.
- Android Gradle project root: `android/`; module: `:app`.
- Namespace/application ID: `com.cgptlite.app`.
- Minimum SDK 26; target SDK 37; compile SDK API 37.2.
- Java/JVM 17.
- Android Gradle Plugin 9.5.3; intended Gradle distribution 9.6.0; Compose compiler plugin 2.2.10.
- Main packages under `android/app/src/main/java/com/cgptlite/app/`:
  - `MainActivity.kt`: lifecycle host.
  - `AppNavigation.kt`: five-tab navigation and ViewModel wiring.
  - `CgptLiteTheme.kt`: Compose theme.
  - `home/`: Home screen, ViewModel and workspace models.
  - `workspace/`: R&D and Knowledge screens/ViewModel.
  - `settings/`: AI Hub/Settings and provider preference storage.
  - `data/`: repository boundary.
  - `data/local/`: versioned SQLite implementation.
- Local DB: `cgpt_home.db`; schema v2 retains v1 `home_tasks` and adds `research_missions` and `knowledge_notes`.
- Repository boundary: `WorkspaceRepository` / `LocalWorkspaceRepository`.
- Provider preference is local preference only, not a live connection or credential.

### Backend

- FastAPI + SQLite prototype in `backend/`.
- API module: `backend/cgpt_api/`; tests: `backend/tests/`.
- Backend requirements include FastAPI 0.128.0 and Uvicorn 0.40.0; dev/test requirements are separately defined.
- Authentication currently uses one environment-configured shared bearer token (`CGPT_LITE_API_TOKEN`); there is no user identity or tenant ownership.
- Existing mission APIs queue/list records but do not execute them.
- Workflow engine added in PR #8 persists workflow definitions and steps, validates dependency graphs, gates start on dependencies, and enforces state transitions transactionally.
- Workflow endpoints are authenticated but inherit the shared-token boundary.
- Workflow engine has no provider adapter, BOT runtime, worker, lease/heartbeat, scheduler, cancellation, pause/resume, tenant isolation or artifact store.
- Do not expose the backend as a public multi-user service.

### CI and toolchain

- `.github/workflows/android.yml` and `.github/workflows/backend-ci.yml` exist.
- Android CI is intended to use JDK 17, Gradle 9.6.0, SDK packages, APK build, JVM tests and API 35 emulator instrumentation.
- Authentic Gradle wrapper files are not yet confirmed checked into Git; CI has generated/bootstrap logic. Review authentic wrapper JAR/scripts/properties and checksum before committing.
- Historical GitHub Actions failures have been associated with an account billing/payment or spending-limit annotation and jobs with no runner steps. The owner must resolve the account-side restriction. Do not repeatedly dispatch workflows while the restriction remains.
- Do not claim current-head tests pass until a current-head workflow actually runs the relevant test steps and succeeds.

---

## 4. Honest feature inventory

| Area | Implemented in source | Not yet implemented / not proven |
|---|---|---|
| Home | Local task capture, list, completion and confirmed deletion | Real AI conversation, thread/message history |
| AI Hub | Local preferred-provider selection; provider directory | Live provider adapters, credentials, model selection/routing/comparison |
| R&D | Local mission plans labelled `PLANNED` | Eight-BOT runtime, scheduling, delegation, approval and actual execution |
| Knowledge | Local notes | Document ingestion, RAG, source-linked retrieval, citations, knowledge graph |
| Settings | Theme preference, local privacy/storage info, JSON export, validated local import/restore flow | Account/session, cloud sync, complete privacy controls, usage/budget dashboard |
| Backend | FastAPI prototype, shared-token auth, mission queue/list, durable workflow state engine | Tenant auth, provider execution, worker system, production operations |
| Workflow engine | SQLite persistence, dependency validation, start/complete/fail/retry transitions | Worker ownership, lease/heartbeat, stale-job recovery, cancellation, pause/resume, side-effect idempotency |
| Verification | Test source exists for multiple areas | Current-head successful automated test evidence and real-device QA |

Never label `PLANNED`, `queued`, `adapter_pending`, mock or placeholder states as live execution.

---

## 5. Existing implementation and remediation history

### Local workspace

- Home local task inbox implemented.
- R&D local mission plans implemented with explicit `PLANNED` status.
- Knowledge local notes implemented.
- Workspace data stored in versioned SQLite; v1 task table preserved in v2 migration.
- Repository abstraction separates ViewModels from local SQLite.
- JSON export implemented.
- Local JSON import/restore implementation includes strict version/format validation, 5 MiB maximum input, collection limits, duplicate-ID rejection, preview, merge with collision reporting, explicitly confirmed replace, app-private safety snapshot and transactional SQLite writes.
- Provider preferences are not credentials and are not proof of provider connectivity.

### Remediation findings

- **F-051:** malformed Settings navigation Kotlin source fixed; compilation/instrumentation remains pending.
- **F-052:** backend bearer comparison changed to UTF-8 bytes to avoid non-ASCII `compare_digest` TypeError; regression test source added; execution pending.
- **F-053 / F-040:** local backup import/restore source and tests added; execution and recovery verification pending.
- **F-017:** standalone Android Gradle root and CI wrapper bootstrap added; authentic wrapper files still need review/check-in and clean-build proof.
- **PR #8:** durable dependency-aware workflow engine merged into `fix/p0-completion`; it is a state engine, not an AI/BOT executor.

Detailed evidence and original finding IDs are maintained in `docs/MASTER_AUDIT_AND_APP_TREE.md`. Do not renumber findings or discard historical notes. If the current status differs, inspect source and update the register with dated evidence.

---

## 6. Complete fix register and work packages

The canonical detailed register is **F-001 through F-053** in `docs/MASTER_AUDIT_AND_APP_TREE.md`. Preserve those IDs. This section groups the work into executable packages so contributors can sequence it without losing the original audit references.

### WP-00 — Establish trustworthy build/test foundation (P0)

Related findings: F-015, F-016, F-017, F-018, F-020, F-023, F-039, F-040, F-051, F-052, F-053.

1. Resolve GitHub Actions billing/payment/spending-limit restriction through account owner; do not make paid changes without approval.
2. Re-run Android and backend CI on the exact current remediation head after runner access is restored.
3. Inspect and commit authentic checksum-verified Gradle wrapper scripts/JAR/properties; prove clean-checkout wrapper build.
4. Execute backend `PYTHONPATH=. pytest -q` from `backend/` after installing `requirements-dev.txt`.
5. Execute Android debug APK build and JVM tests; execute API 35 emulator instrumentation.
6. Verify all local workspace CRUD, migration, theme persistence, export, import/merge/replace, rollback and restart tests.
7. Add ViewModel failure/retry, process-restart, migration rollback, DB corruption/recovery and concurrency tests where missing.
8. Perform real-device QA separately from emulator CI; capture device/OS, journey and evidence.
9. Verify manifest/network policy before enabling networking; cleartext traffic disabled by default.
10. Record test names, commands, exact commit, CI run, results and remaining limitations.

Acceptance: reproducible clean checkout build; relevant backend and Android suites actually execute and pass; migration/backup recovery evidence retained; device test evidence recorded. CI infrastructure failure is a blocker distinct from an application defect.

### WP-01 — First real end-to-end AI conversation (P0)

Related findings: F-001, F-002, F-003, F-004, F-013, F-014, F-019, F-024, F-031, F-032, F-033.

1. Define provider adapter interface, request/response schema and provider error mapping.
2. Select and document the first provider; do not assume all listed providers are connected.
3. Choose explicit BYOK or hosted-secret architecture. Never embed provider keys in APK, source, logs or analytics.
4. Implement credential entry, secure storage/mediation, validation, revoke/delete and connection status.
5. Implement actual chat send/receive, bounded request sizes, timeouts, cancellation and safe retries.
6. Implement token streaming and partial-response/error semantics.
7. Persist conversations, messages, drafts and provider/model metadata; support history, resume, retry and regenerate.
8. Keep unsent drafts usable offline; handle process death and provider/network interruption.
9. Display actual usage/cost when supplied by provider; label estimates; enforce budgets/limits.
10. Add Android/backend API contract and controlled live-provider integration tests without exposing secrets.
11. Add Android internet permission and network security configuration only as part of the real networking change.
12. Make Home and AI Hub UI accurately represent connected/disconnected/error/limited states.

Acceptance: user can connect one provider securely, send a prompt, receive a real streamed response, stop/retry, reopen history after restart and see truthful usage/status. No mock can satisfy live-provider acceptance.

### WP-02 — Backend identity and security boundary (P0, before remote execution)

Related findings: F-009, F-011, F-012, F-013, F-020, F-033, F-035, F-036.

1. Define identity/session lifecycle and authentication mechanism.
2. Add authorization and per-user ownership to every user resource and query.
3. Add tenant isolation and cross-user negative tests for read/write/update/delete.
4. Design credential storage, encryption, rotation, revocation and secret redaction.
5. Enforce TLS at deployment boundary; define CORS and network policy.
6. Add rate limits, quotas, concurrency controls, payload/file limits and abuse protections.
7. Define retention, export, deletion and deletion verification.
8. Add immutable/auditable action events with actor, resource, action, approval, timestamps and outcome.
9. Add deterministic permission engine, tool allowlists, approval gates and untrusted-content/prompt-injection defenses.
10. Add health/readiness, monitoring, safe diagnostics and incident response.
11. Keep remote execution disabled until all relevant controls and tests pass.

Acceptance: authorization tests prove no cross-user data access; credentials never leak; limits, deletion, audit and failure behavior are tested; public exposure remains blocked until security review.

### WP-03 — Truth Core and independent verification (P0)

Related findings: F-006, F-007, F-008, F-026, F-035, F-036.

1. Define structured claim/evidence metadata: verified fact, sourced claim, inference, assumption, unknown and contradiction.
2. Preserve citations, source URI, publication/access date, excerpts and claim-to-source mapping.
3. Require independent verification for high-impact claims/actions; define fallback if verifier unavailable.
4. Surface disagreement and uncertainty rather than forcing false consensus.
5. Add source freshness and provenance checks.
6. Implement safe error classification, diagnostics, recovery suggestions and rollback; no silent self-modification.
7. Add adversarial prompt-injection and untrusted-document tests.
8. Ensure user can inspect why a result is marked verified and correct/remove retained evidence.

Acceptance: unsupported claims are never silently labelled verified; citations resolve to evidence; verifier disagreement is visible; recovery is bounded and audited.

### WP-04 — Durable workflow engine hardening (P0/P1)

Related findings: F-005, F-008, F-034, F-035, F-037 plus PR #8 workflow implementation.

1. Add schema versioning/migration mechanism for workflow tables.
2. Define workflow and step status semantics, including whether `paused` and `blocked` are actionable states.
3. Add worker identity, leases, heartbeat and atomic lease acquisition.
4. Recover stale `running` steps safely after worker/process crash.
5. Add idempotency keys and deduplication for state changes and external side effects.
6. Add cancellation and pause/resume with explicit transition rules.
7. Add concurrency, transaction rollback, crash/restart and lease-expiry tests.
8. Add workflow list/filter/pagination and bounded result/artifact handling.
9. Define artifact references and provenance rather than storing unbounded result text.
10. Add worker health/readiness, queue limits and operational diagnostics.
11. Preserve existing API compatibility; if request/response shapes change, version/document and test them.

Acceptance: no duplicate consequential side effects on retry; crashed work is recoverable; only authorized workers own leases; all state transitions are atomic, documented and tested. Do not add a background worker until lease/recovery/idempotency semantics are proven.

### WP-05 — R&D eight-BOT execution (P1/P2 after WP-01 through WP-04)

Related findings: F-005, F-034, F-035, F-036, F-037, F-045, F-046.

1. Obtain product-owner-approved definitions for all eight BOTs: name, mission, scope, inputs/outputs, tools, memory, model policy, budget and authority.
2. Define a shared BOT contract and versioned execution interface.
3. Implement scheduler/queue/worker lifecycle on hardened workflow engine.
4. Implement supervisor coordination and bounded task delegation.
5. Implement approval inbox and user-visible execution timeline.
6. Support pause, resume, cancel, timeout, retry and crash recovery.
7. Add independent evaluator and quality/security scoring.
8. Preserve evidence, citations, logs and handoff artifacts per run.
9. Start with read-only tools; require explicit user approval for consequential external writes.
10. Keep BOT-created-BOT disabled until explicit policy and security approval.
11. Add prompt-injection, cross-project data isolation, permission bypass, budget and adversarial tests.

Acceptance: each approved BOT can execute only its assigned bounded tasks through permission-checked tools; user can inspect, stop and audit; no plan/queue state is misrepresented as running.

### WP-06 — Knowledge, project context and memory (P1/P2)

Related findings: F-027, F-028, F-029, F-038, F-041, F-042, F-043, F-044.

1. Implement project create/rename/archive/delete and scoped context boundaries.
2. Define user-governed memory lifecycle: inspect, edit, disable, export and delete with provenance.
3. Add safe document ingestion for PDF/text/CSV with MIME, size, parser and malware/sandbox considerations.
4. Preserve source metadata, page/row locations, version, owner and deletion propagation.
5. Implement indexing and RAG retrieval with project scopes, source-linked chunks and freshness.
6. Add citation correctness and retrieval-quality evaluation.
7. Add knowledge graph only after entity/relationship provenance and user correction/deletion exist.
8. Add curated skill/learning pipeline with proposals, versioning, evaluation, explicit approval and rollback.
9. Treat fine-tuning as separate from RAG; require dataset governance, privacy filtering, evaluation and model rollback.
10. Add multimodal image/voice/camera/file input only with permission-on-demand, limits, cancellation and clear processing boundaries.

Acceptance: retrieved answers cite exact source locations; deleted sources are no longer retrievable; projects cannot leak context; users govern retained memory.

### WP-07 — AI Hub advanced capability (P1)

Related findings: F-024, F-025, F-032.

1. Add model/provider capability registry with source/version metadata.
2. Add model selector and explainable routing/fallback.
3. Add same-prompt comparison with model/provider metadata.
4. Show actual provider connectivity and errors; never infer connection from preference.
5. Add usage/cost/budget view and enforcement.
6. Add privacy/data-routing disclosure per provider.

Acceptance: selected model and routing are explicit, explainable and reflected in conversation metadata; comparison results are reproducible and clearly labelled.

### WP-08 — Product usability, accessibility and operations (P1/P3)

Related findings: F-018, F-031, F-038, F-039, F-050.

1. Complete first-run onboarding and provider setup journey.
2. Add accessible labels, TalkBack semantics, scalable text, contrast and keyboard navigation.
3. Localize UI for Bengali and English; test long strings and dynamic text.
4. Test offline/low-bandwidth behavior, startup, memory, battery and long-running tasks.
5. Add opt-in/minimized telemetry and crash reporting without prompts, secrets or personal content leakage.
6. Add diagnostics/export for support without sensitive data.
7. Define supported Android device/OS matrix and document exclusions.

Acceptance: complete key journeys on supported devices; accessibility/localization and privacy checks pass; telemetry is consented and minimized.

### WP-09 — Release readiness (P3)

1. Release signing and secure key custody.
2. Versioning, changelog and release notes.
3. Reproducible release build and artifact provenance.
4. SBOM, dependency review, vulnerability and secret scanning.
5. Security review and backend deployment threat model.
6. Privacy/retention and user-data export/deletion review.
7. Backup/restore drill and rollback plan.
8. Crash/ANR and performance review.
9. Final device matrix and acceptance evidence.
10. Explicit product-owner approval before merge to `main`, release or production deployment.

Acceptance: all release-critical features have reached `VERIFIED` under the lifecycle below; no unresolved P0 security/data-loss blocker.

---

## 7. Detailed audit finding index (stable IDs)

The full row-level evidence and acceptance criteria remain in `docs/MASTER_AUDIT_AND_APP_TREE.md`. Preserve these identifiers and update their status there as work progresses.

- **F-001** Home task inbox / real AI chat.
- **F-002** Provider adapters and real provider connection.
- **F-003** Streaming, cancellation, timeout and retry.
- **F-004** Durable conversation/thread/message store.
- **F-005** Eight-BOT runtime and orchestration.
- **F-006** Truth Core and evidence labels.
- **F-007** Independent verification and contradiction checks.
- **F-008** Safe error intelligence and recovery.
- **F-009** User identity, authorization and tenant isolation.
- **F-010** Bounded backend mission pagination (implemented; CI evidence to verify).
- **F-011** Rate limits, quotas and request budgets.
- **F-012** Backend retention, export and deletion.
- **F-013** Secure credential flow.
- **F-014** Android/backend integration.
- **F-015** Automated tests and current-head CI evidence.
- **F-016** CI artifact storage/publication.
- **F-017** Reproducible Gradle wrapper/build.
- **F-018** Real emulator/device QA.
- **F-019** Android network permission/security policy.
- **F-020** Production exposure controls.
- **F-021** UI/activity/navigation architecture boundaries.
- **F-022** Repository boundary and dependency injection strategy.
- **F-023** Versioned SQLite workspace and migration.
- **F-024** Model selector/router/capability registry.
- **F-025** Model comparison.
- **F-026** Source/citation display and verification.
- **F-027** Project-scoped context.
- **F-028** User-governed memory controls.
- **F-029** Document ingestion.
- **F-030** Voice/image/camera input.
- **F-031** Onboarding and provider setup.
- **F-032** Usage/cost/budget transparency.
- **F-033** Account/session lifecycle.
- **F-034** R&D execution (currently local planning only).
- **F-035** Immutable/auditable action history.
- **F-036** Prompt-injection and tool-policy enforcement.
- **F-037** Notification/scheduling/resume workflow.
- **F-038** Localization/accessibility.
- **F-039** Performance, offline and low-bandwidth testing.
- **F-040** Local backup import/restore (implemented; runtime tests pending).
- **F-041** RAG retrieval pipeline.
- **F-042** Knowledge graph.
- **F-043** Curated learning/skill pipeline.
- **F-044** Fine-tuning pipeline governance.
- **F-045** BOT-to-BOT collaboration/supervisor protocol.
- **F-046** BOT-created-BOT authority (UNDECIDED; disabled).
- **F-047** Local model runtime/device capability detection.
- **F-048** Browser/external tool integrations.
- **F-049** Team workspaces/RBAC/organization billing.
- **F-050** Analytics/telemetry and crash-reporting privacy.
- **F-051** Malformed Settings navigation source (fix implemented; build pending).
- **F-052** Non-ASCII bearer-token auth failure (fix implemented; tests pending).
- **F-053** Safe local backup import/restore (implementation and test sources added; execution pending).

Do not mark a finding complete solely because source code or test source exists. Record current status and evidence against the original detailed acceptance condition.

---

## 8. Workflow engine — current API and limitations

Added in PR #8, merged into `fix/p0-completion`:

- `POST /api/v1/workflows`
- `GET /api/v1/workflows/{workflow_id}`
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/start`
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/complete?result=...`
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/fail?error=...`
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/retry`

Implemented behavior:
- SQLite-persisted workflow and step records.
- Unique step IDs per workflow.
- Reject unknown dependencies, self-dependencies, duplicate dependencies and cycles.
- Dependency completion required before start.
- Only running steps can complete/fail; only failed steps can retry.
- SQLite write transactions.
- Workflow endpoints use existing shared bearer auth.

Not implemented:
- LLM/provider/BOT execution.
- Worker queue, worker ownership, leases or heartbeat.
- Stale-running recovery.
- Cancellation, pause/resume and complete blocked-state lifecycle.
- Tenant isolation.
- Idempotency for external side effects.
- Versioned artifact storage.
- Scheduler, notification or worker monitoring.

Workflow tests have been added but were not successfully executed in the recorded handoff. Treat test status as **NOT RUN / UNVERIFIED**, not PASS.

---

## 9. Mandatory feature lifecycle and status vocabulary

Every feature, service, API, BOT, data workflow and cross-cutting system must pass:

**Design → Implementation → Integration → Automated Tests → Real Device Tests → Recovery Tests → Verified**

Use only these statuses:

- `NOT_STARTED`
- `DESIGNED`
- `IMPLEMENTED`
- `INTEGRATED`
- `AUTOMATED_TESTED`
- `DEVICE_TESTED`
- `RECOVERY_TESTED`
- `VERIFIED`

A failed or untested gate blocks `VERIFIED`. Source existence is not test success. A workflow definition is not a running job. An APK build is not device QA. A mock is not a provider integration.

For every finding, retain:
- Stable ID, evidence and severity.
- User impact and root cause.
- Scope, dependencies and acceptance criteria.
- Changed files and commit SHA.
- Migration/rollback and data-preservation plan.
- Test names, command, actual result and CI run.
- Device/emulator model, OS and user journey.
- Security/privacy/cost review.
- Known limitations and next action.

---

## 10. Immediate next actions (ordered)

1. Re-fetch current branch heads, PR #1/#2 state and latest CI evidence before source edits.
2. Confirm the owner has resolved GitHub Actions billing/spending restriction. Do not trigger more no-runner workflows until then.
3. Inspect Android/backend workflow definitions and exact latest check annotations.
4. Review authentic Gradle wrapper artifact, verify distribution checksum and commit wrapper only after integrity review.
5. Once runners are available, run backend pytest and Android build/JVM/emulator suites on the exact current head.
6. Fix any reproduced test/build failures by root cause; do not speculate.
7. Execute backup/restore, migration, process restart, concurrency and rollback tests.
8. Complete first real provider integration only after credential, privacy, cancellation, persistence and cost boundaries are designed.
9. Complete backend identity/tenant isolation before remote user data or mission execution.
10. Implement Truth Core and independent verification.
11. Harden workflow lease/recovery/idempotency before adding workers.
12. Define eight BOT roles with product owner, then implement controlled execution.
13. Complete Knowledge ingestion/RAG/project-scoped memory and citations.
14. Complete accessibility, localization, performance, privacy and release gates.
15. Update this handoff and the master finding register in every material change.

**Do not start all work packages simultaneously.** Sequence dependencies. The recommended near-term path is WP-00 → WP-01 → WP-02/WP-03 → WP-04 → WP-05/WP-06 → WP-08/WP-09.

---

## 11. Current blockers, risks and unknowns

### Confirmed / documented blockers

- Real provider-backed AI conversation is absent.
- No secure credential lifecycle or real provider adapter.
- No real BOT execution.
- Backend has shared-token authentication and no tenant isolation; unsafe for public multi-user use.
- No current-head successful test evidence in the recorded handoff.
- GitHub Actions runner startup has been blocked by account billing/payment/spending-limit annotation; exact billing sub-cause was not accessible to integration.
- Authentic Gradle wrapper is not confirmed checked into Git.
- No real-device QA evidence.
- Truth Core, independent verification and full audit system are absent.

### Risks requiring tests

- Workflow stale-running states after process/worker crash.
- Workflow concurrent transitions and idempotency.
- SQLite migration rollback and corrupted DB recovery.
- Backup import/restore recovery after process death.
- UI lifecycle, keyboard/insets, accessibility, low-bandwidth and performance.
- Provider timeout/cancellation/partial-stream behavior once implemented.

### Unknowns / decisions

- Eight BOT definitions and authority.
- BOT-created-BOT policy.
- Hosted vs BYOK provider strategy and cost model.
- Local model hardware targets.
- Team/RBAC and organization billing scope.
- Whether a future cloud sync service is desired.

---

## 12. Handoff continuation rules

When a developer or AI agent resumes:

1. Read this document, `AGENTS.md`, `docs/MASTER_AUDIT_AND_APP_TREE.md`, `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md`, `docs/REPOSITORY_STRUCTURE.md`, `docs/WORKFLOW_ENGINE.md` and the latest `docs/SESSION_HANDOFF.md`.
2. Re-fetch branch head and relevant PR/CI state; never assume this document's SHA is still current.
3. Select the highest-priority unblocked finding; inspect its source and tests before editing.
4. Keep changes within the existing C~GPT-LITE mission. Do not create a separate project or sixth top-level tab without explicit approval.
5. Update the detailed finding status and this handoff in the same scoped change.
6. Read back changed files; verify commit, branch, PR and test evidence.
7. If blocked, record the exact blocker and continue safe independent tasks.
8. Never claim completion without the complete acceptance lifecycle.

**North-star reminder:** Improve the existing application continuously. New conversations and requirements should enrich the current mission and its handoff—not reset the mission, erase prior decisions or silently create a new project.
