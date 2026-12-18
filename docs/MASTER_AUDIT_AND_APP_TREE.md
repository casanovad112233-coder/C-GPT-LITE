# C~GPT-LITE — Master Need-Fix Register & Complete App Tree

**Audit snapshot:** 2026-12-18 (updated during F-010 implementation)  
**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Audited ref:** `audit/fix`  
**Initial audit baseline commit:** `50f514824a12444602357985b649d95d52227fdf`  
**Live branch head:** tracked by PR #1; this document is updated as fixes land.  
**PR:** #1 — Draft/Open, targets `main`; NOT merged.  
**Purpose:** A reviewable baseline for product scope, missing components, defects, ownership, acceptance criteria and release gates.

> This document records the state found in source files and GitHub Actions. It is not a claim that planned features exist. Items marked NEEDS TEST or UNDECIDED are intentionally not presented as confirmed defects.

---

## 1. Executive status

### Verified current state

- Android project is an early Kotlin/Jetpack Compose scaffold with five navigation tabs.
- `MainActivity.kt` is now a small app host/navigation router. Home, R&D/Knowledge and AI Hub/Settings UI are extracted into feature files. Home task capture, R&D mission planning and Knowledge notes use a local repository backed by versioned SQLite. AI chat is still not implemented.
- AI Hub lists four providers, but all are shown as not connected. Backend provider endpoint reports `adapter_pending`.
- R&D now supports creating and deleting local mission plans; status is explicitly `PLANNED` and no BOT/backend execution occurs. Knowledge supports creating and deleting local notes. Neither is cloud indexed or synchronized.
- Settings URL field is session-only. Its connection-test button is disabled. No secure credential-entry/storage flow exists.
- Backend is a small FastAPI + SQLite mission queue. It can store and list queued missions; it does not execute them.
- Backend uses one process-wide bearer token and one shared missions table. There is no user identity or per-user ownership.
- Backend mission listing now has bounded offset pagination (F-010); CI confirmation is pending. No rate limiting, quotas, retention/deletion policy, or tenant isolation is implemented.
- Four Home input-validation unit tests exist. Compose UI tests now cover all five navigation destinations, Home task capture, R&D mission creation and Knowledge note creation. Emulator execution is wired into Android CI but has not yet been confirmed.
- Gradle Wrapper files are absent. CI installs Gradle 9.6.0 directly; a standard local `./gradlew` build is still unavailable.
- Android manifest currently has no `INTERNET` permission. This must be addressed before Android networking is enabled.
- CI at this commit: Backend CI passed. Android build and unit-test command succeeded, but the unit-test task was NO-SOURCE; APK upload failed because GitHub Actions artifact storage quota was exhausted. Therefore Android CI overall is failed and no artifact was published by that run.
- No emulator/device screenshot or runtime usability test was performed in this audit.

### Not implemented — must not be advertised as live

Live model chat/streaming, provider adapters, model routing, model comparison, 8 BOT execution, autonomous research, Truth Core, independent verification, self-healing, durable memory, RAG, knowledge graph, document ingestion, voice/image/file workflows, approvals, execution audit, billing/usage accounting, user accounts, multi-user authorization and production operations.

### Product decisions preserved

- Five top-level tabs remain: **Home, AI Hub, R&D, Knowledge, Settings**.
- **R&D is the home/department for all 8 BOTs.** Do not create another top-level BOT tab.
- BOT names, exact specializations, communication protocol and authority boundaries have not yet been specified in the available source. Do not invent them.
- Bot creation/creation-by-bots remains undecided. No bot receives automatic authority to create other bots or bypass controls.
- Product principle: useful, real features only; incomplete features must be clearly labelled or hidden from release builds.

---

## 2. Status legend and priority

- **VERIFIED GAP** — directly confirmed by repository source/tree or CI result.
- **NEEDS TEST** — plausible quality/security/runtime risk not yet reproduced or validated.
- **UNDECIDED** — product/architecture decision is still open; not a defect until decided.
- **P0** — blocks a trustworthy first usable release or creates critical security/data-loss risk.
- **P1** — required for a complete and dependable core product.
- **P2** — later capability/polish after core reliability.

---

## 3. Master Need-Fix Register

Each item has an observable acceptance condition. Do not mark DONE until the condition is tested and evidence is recorded.

### P0 — Release credibility, core usability and security

| ID | Status | Problem / missing part | User impact | Acceptance / proof required |
|---|---|---|---|---|
| F-001 | PARTIAL — HOME TASK INBOX IMPLEMENTED; AI CHAT MISSING | Home previously had no actionable workflow; it now supports local task capture, listing, completion and confirmed deletion. Real AI chat is still absent. | User can organize work locally but cannot yet ask an AI model | Home task persistence and actions must pass Android tests; chat acceptance remains send/stream/stop/retry/resume with a real provider |
| F-002 | VERIFIED GAP | No provider adapters or real provider connection | AI Hub is only a directory | At least one provider works end-to-end; connection errors and invalid keys are handled safely |
| F-003 | VERIFIED GAP | No response streaming/cancel/retry path | Slow or failed requests feel broken | Streaming, cancel, timeout, retry and partial-response behavior pass tests |
| F-004 | VERIFIED GAP | No persistent conversation store | Work can be lost after app restart | Conversations/drafts survive restart; migration and deletion tests pass |
| F-005 | VERIFIED GAP | No real 8-BOT runtime or orchestration | R&D is currently informational only | Eight registered BOT identities can be inspected, assigned bounded tasks, run, stop, and report status with audit |
| F-006 | VERIFIED GAP | No Truth Core / evidence-verification implementation | Trust promise has no enforcement layer yet | Claims can be labelled sourced/verified, inferred, assumed or unknown; unsupported claims are not presented as verified |
| F-007 | VERIFIED GAP | No independent verification or contradiction checks | A model can approve its own unsupported output | High-impact outputs go through a separate verifier or defined fallback; disagreement is surfaced |
| F-008 | VERIFIED GAP | No self-healing/error-intelligence engine | Errors cannot be diagnosed and safely recovered by the product | Failure is classified, root cause/evidence recorded, safe retry/rollback offered; no silent policy/code changes |
| F-009 | VERIFIED GAP | Backend has one shared bearer token and no user/tenant ownership | Not safe for public multi-user use; users could share access to the same mission store | Per-user identity, authorization and ownership tests prove cross-user isolation |
| F-010 | IMPLEMENTED — LOCAL TEST PASS; CI PENDING | Backend mission list now accepts bounded `limit` (1–100) and `offset` (0–1,000,000), with deterministic timestamp+ID ordering | Prevents unbounded result sets; offset pagination still has deep-page cost and is not a tenant boundary | Six backend tests passed locally against the updated implementation, including multi-page uniqueness and bounds; GitHub CI confirmation still required |
| F-011 | VERIFIED GAP | No backend rate limits, quotas or request budgets | Abuse and unexpected cost/resource use are uncontrolled | Per-user/IP limits, payload limits, concurrency controls and budget behavior are tested |
| F-012 | VERIFIED GAP | No retention, export and deletion controls for backend data | Users cannot govern stored mission data | Documented retention; authenticated export/delete; deletion verification and audit |
| F-013 | VERIFIED GAP | No Android secure credential flow; Settings field is session-only | Provider/backend credentials cannot be safely managed | Secrets never enter logs/source/plain preferences; storage threat model and encryption tests pass |
| F-014 | VERIFIED GAP | No real Android-to-backend integration | Backend queue and Android UI are disconnected | Authenticated API contract integration test creates, lists, cancels/updates supported mission states |
| F-015 | PARTIAL — UNIT/COMPOSE/DB/THEME TEST SOURCES PRESENT; CI PENDING | Four input-validation unit tests, Compose workflow tests, database migration/export tests, and new theme persistence/fallback tests are present in source. | Coverage exists but has not been verified on this remediation head. | Android CI must execute JVM and emulator tests; add ViewModel failure/retry, DB restart, and recovery tests |
| F-016 | VERIFIED GAP | Android CI artifact upload failed due GitHub storage quota | Reviewers cannot download that run's APK | Artifact path works after quota is available, or a verified alternate distribution path is documented; build and upload outcomes reported separately |
| F-017 | PARTIAL — CI WRAPPER BOOTSTRAP ADDED; CHECKED-IN WRAPPER PENDING | Android CI now generates the authentic Gradle 9.6.0 wrapper from the pinned official distribution checksum and uploads wrapper files as an artifact. | Standard local `android/gradlew` is not available until artifact review and commit. | Review wrapper scripts/JAR/properties, commit them under `android/`, then prove a clean checkout build |
| F-018 | VERIFIED GAP | No real device/emulator visual or functional QA evidence | Layout, navigation, keyboard, scrolling and lifecycle issues remain unknown | Evidence from at least one supported phone emulator/device; screenshots plus test checklist |
| F-019 | VERIFIED GAP | No explicit network permission in Android manifest | Remote networking cannot work as currently configured | Permission and secure network policy added only with actual network feature; cleartext traffic disabled by default |
| F-020 | NEEDS TEST | Production deployment boundary and backend exposure controls | Prototype could be exposed prematurely | Confirm no public deployment; threat model, TLS, auth, tenant isolation and ops gates pass before exposure |

### P1 — Architecture and complete core workflows

| ID | Status | Problem / missing part | User impact | Acceptance / proof required |
|---|---|---|---|---|
| F-021 | PARTIAL — ACTIVITY AND FEATURE UI DECOMPOSED | MainActivity is a lifecycle host only; AppNavigation owns tab routing; Home, Workspace and Settings screens live in feature files. | UI and Activity responsibilities are separated; domain/use-case organization and theme extraction remain | Keep Activity thin; test navigation and feature boundaries; continue separating domain and presentation packages |
| F-022 | PARTIAL — REPOSITORY BOUNDARY ADDED | WorkspaceRepository and LocalWorkspaceRepository isolate SQLite from ViewModels; factories still provide manual dependency construction. | Storage can be replaced/tested without UI knowing SQLite, but no DI framework/use-case layer yet | Add fake repository ViewModel tests and introduce DI only when provider/network graph needs it |
| F-023 | PARTIAL — VERSIONED SQLITE WORKSPACE | Existing `cgpt_home.db` upgraded from schema v1 to v2 without rebuilding `home_tasks`; new `research_missions` and `knowledge_notes` tables added. Provider preference uses app-private SharedPreferences. | Home tasks are preserved; R&D plans and Knowledge notes persist locally. No backup/export/restore or cloud sync yet. | Verify v1→v2 migration with instrumentation tests, restart persistence, export/restore policy and failure recovery |
| F-024 | VERIFIED GAP | No model selector/router or capability registry | Users cannot choose models or understand task routing | Visible model/provider choice; routing decision and fallback are explainable |
| F-025 | VERIFIED GAP | No model comparison workflow | Planned AI Hub capability is absent | Same prompt can be compared across selected models with provider/model metadata |
| F-026 | VERIFIED GAP | No source/citation display or source verification UI | Research evidence cannot be inspected | Citations open source, show excerpt/date and map claims to evidence |
| F-027 | VERIFIED GAP | No projects/scoped context | Work cannot be separated by task or client | Create/rename/archive/delete project; context isolation tests |
| F-028 | VERIFIED GAP | No inspect/edit/disable/export/delete memory controls | User has no control over durable AI context | User can review and govern each stored memory item |
| F-029 | VERIFIED GAP | No document ingestion (PDF/text/CSV) | Knowledge tab cannot deliver document work | Upload/index/ask/export with page/row citations and safe file handling |
| F-030 | VERIFIED GAP | No voice, image or camera input | Multimodal workflow is absent | Permission-on-demand; capture/import, process, cancel and error paths tested |
| F-031 | VERIFIED GAP | No onboarding/demo/provider setup journey | New user may not reach first successful task | Guided demo without key; explain BYOK/hosted; connect one provider and complete task |
| F-032 | VERIFIED GAP | No explicit usage/cost/budget transparency | Users cannot predict or control provider spend | Display actual provider usage when available; mark estimates; enforce configurable limits |
| F-033 | VERIFIED GAP | No account/session lifecycle or token refresh/revocation design | Secure multi-device service use is not ready | Auth lifecycle, expiry, revoke, sign-out and recovery tested |
| F-034 | PARTIAL — LOCAL PLANNING ONLY | R&D can create/list/delete local `PLANNED` mission records; there is no remote submission, scheduler, executor, cancellation or approval. | Users can preserve research intentions without a false claim that a BOT is running | Implement execution only after authenticated backend, permission engine, lifecycle and audit are ready |
| F-035 | VERIFIED GAP | No immutable/auditable action history | User cannot reconstruct what BOTs did | Record actor, task, tool, input/output references, approval, timestamps and outcome |
| F-036 | VERIFIED GAP | No prompt-injection/tool policy enforcement in an execution layer | Future bots/tools could follow hostile retrieved content | Untrusted-content boundary, allowlists, schema validation and permission checks tested outside prompts |
| F-037 | VERIFIED GAP | No notification/scheduling/resume workflow | Long-running work cannot reliably notify or resume | User-controlled notifications, schedules, pause/resume and missed-run handling |
| F-038 | VERIFIED GAP | No localization/accessibility implementation evidence | Bengali/English use and accessible operation are unproven | Localization, dynamic text, TalkBack labels, scalable text, contrast and keyboard tests |
| F-039 | NEEDS TEST | App startup, crash/ANR, memory, battery, low-bandwidth and offline behavior | User experience may degrade on real Android devices | Baseline performance tests on defined minimum/target devices and network profiles |
| F-040 | PARTIAL — LOCAL IMPORT/RESTORE IMPLEMENTED; TESTS PENDING | Local export, strict versioned import validation, restore preview, merge with ID-conflict skips, and explicitly confirmed replace with private safety copy and one SQLite transaction are implemented. | Backup/recovery code and test sources exist, but runtime execution/restart/recovery evidence is not yet available. Cloud sync conflicts and account deletion remain out of scope. | Run instrumentation tests on emulator/device; add restart/rollback coverage; define cloud sync and account deletion only when those services exist |

### P2 — Advanced capabilities after P0/P1 are stable

| ID | Status | Missing capability | Acceptance / proof required |
|---|---|---|---|
| F-041 | VERIFIED GAP | RAG retrieval pipeline | Indexed chunks retain source provenance; retrieval quality is evaluated |
| F-042 | VERIFIED GAP | Knowledge graph | Entities/relations are inspectable, sourced, editable and removable |
| F-043 | VERIFIED GAP | Curated learning/skill pipeline | Proposed skill changes are versioned, evaluated, approved and rollbackable |
| F-044 | VERIFIED GAP | Fine-tuning pipeline | Dataset governance, privacy filtering, evaluation and model/version rollback exist; never imply RAG changes weights |
| F-045 | VERIFIED GAP | BOT-to-BOT collaboration and supervisor protocol | Delegation, message schema, task boundaries, timeouts and conflict resolution are tested |
| F-046 | UNDECIDED | Whether BOTs may create other BOTs | Must remain disabled until explicit product/security decision |
| F-047 | VERIFIED GAP | Local model runtime and device capability detection | Benchmark supported devices; no blanket claim all Android devices can run large models |
| F-048 | VERIFIED GAP | Browser/external tool integrations | Allowlisted connectors, preview, approval, audit and revocation |
| F-049 | VERIFIED GAP | Team workspaces/RBAC/organization billing | Build only after single-user tenant isolation and security are proven |
| F-050 | NEEDS TEST | Analytics/telemetry and crash reporting privacy | Opt-in/minimized telemetry, no prompt/secret leakage, retention controls |
| F-051 | FIX IMPLEMENTED — BUILD PENDING | `AppNavigation.kt` contained literal `\\n` sequences in the Settings branch rather than line breaks; replaced with valid Kotlin navigation wiring. | The malformed source was a compile blocker. | Kotlin compilation and five-destination navigation test pass on the remediation branch |
| F-052 | FIX IMPLEMENTED — BACKEND TEST PENDING | `secrets.compare_digest(str, str)` raises `TypeError` for non-ASCII credential strings; backend auth now compares UTF-8 byte strings and returns 401. | Malformed Authorization input could become an unhandled 500 instead of a safe rejection. | Regression tests prove non-ASCII bearer values return 401 and missing server token fails closed with 503; backend CI passes |
| F-053 | IMPLEMENTED — ANDROID TESTS PENDING | Local JSON backup restore was missing. Added bounded/versioned parser, preview, merge with ID conflict reporting, explicit replace confirmation, pre-restore internal safety snapshot, and atomic SQLite transaction. | Users can restore tasks, local research plans, and notes while preserving existing IDs and avoiding silent overwrite. | Emulator tests prove merge, replace, backup preservation, invalid-version rejection, duplicate-ID rejection, size bound, and post-restore data; physical device/recovery drill still required |

---

## 4. Complete App Tree — target product structure

This is the intended product/engineering map, not a claim that these directories or features already exist in the repository.

```text
C~GPT-LITE/
|
+-- ANDROID APP
|   |
|   +-- 1. HOME (daily user workspace)
|   |   +-- Chat composer (text / voice / image / file)
|   |   +-- New chat / recent conversations / search
|   |   +-- Quick actions (Ask / Research / Write / Explain / Analyze)
|   |   +-- Projects and pinned work
|   |   +-- Recent task status / notifications
|   |   +-- Provider, connectivity and usage status
|   |
|   +-- 2. AI HUB (model and provider control)
|   |   +-- Provider registry (OpenAI / Gemini / Claude / Grok / future)
|   |   +-- Secure connect / disconnect / key status
|   |   +-- Model catalogue and capability metadata
|   |   +-- Model selector and transparent router
|   |   +-- Compare Models
|   |   +-- Usage, latency and price metadata (only sourced values)
|   |
|   +-- 3. R&D (the department for ALL EIGHT BOTS)
|   |   +-- R&D dashboard
|   |   +-- BOT registry: BOT-01 ... BOT-08
|   |   |   +-- Name / specialization / owner (TBD)
|   |   |   +-- Allowed inputs, tools and data scopes
|   |   |   +-- Permission level / approval requirements
|   |   |   +-- Status / health / version
|   |   |   +-- Task history / evidence / evaluation
|   |   +-- Research modes: Quick / Deep
|   |   +-- Mission creation / queue / scheduler
|   |   +-- Orchestrator / supervisor
|   |   +-- BOT collaboration and handoff
|   |   +-- Approval inbox (human-in-the-loop)
|   |   +-- Execution timeline / logs / cancellation
|   |   +-- Evaluation / failure diagnosis / recovery
|   |   +-- Skill proposal and controlled learning
|   |
|   +-- 4. KNOWLEDGE (user-owned information)
|   |   +-- Projects and scoped context
|   |   +-- Source library (web / PDF / text / CSV / images)
|   |   +-- Indexing and retrieval (RAG)
|   |   +-- Saved answers / reports / exports
|   |   +-- Memory manager (view / edit / disable / delete)
|   |   +-- Knowledge graph (sourced and inspectable)
|   |   +-- Provenance / version history
|   |
|   +-- 5. SETTINGS (control plane)
|       +-- Account / sessions / sign-out
|       +-- Privacy / local vs cloud / consent
|       +-- Permissions / connected apps / revocation
|       +-- Provider credentials / secure storage
|       +-- Usage / budget / rate limits
|       +-- Notifications / schedules
|       +-- Accessibility / language / appearance
|       +-- Diagnostics / logs / export / delete account
|
+-- CENTRAL AI BRAIN (shared intelligence services)
|   +-- Truth Core (evidence, provenance, uncertainty)
|   +-- Reasoning Engine (task decomposition and planning)
|   +-- Context & Memory Engine (scoped, user-governed)
|   +-- Verification Engine (independent checks / contradictions)
|   +-- Error Intelligence (detect / classify / root cause)
|   +-- Healing Engine (safe retry / recovery / rollback)
|   +-- Learning & Skill Governance (propose / evaluate / approve)
|   +-- Honest Output (verified / inference / assumption / unknown)
|
+-- BACKEND / ORCHESTRATION
|   +-- API gateway / versioned API contracts
|   +-- Identity / authentication / authorization
|   +-- User and tenant isolation
|   +-- Provider adapters / secret management
|   +-- Model routing / usage metering
|   +-- Mission queue / scheduler / worker runtime
|   +-- 8-BOT orchestrator / supervisor
|   +-- Approval service / policy engine
|   +-- Knowledge ingestion / retrieval services
|   +-- Audit event store
|   +-- Rate limits / quotas / cost controls
|   +-- Retention / export / deletion
|
+-- SECURITY & GOVERNANCE (cross-cutting)
|   +-- Least privilege / tool allowlists
|   +-- Schema validation / input size limits
|   +-- Prompt-injection and untrusted-data boundaries
|   +-- Human approval for consequential actions
|   +-- Secret handling / encryption / TLS
|   +-- Auditability / rollback / incident response
|   +-- Data lifecycle / consent / privacy
|
+-- QUALITY ENGINEERING
    +-- Unit tests / contract tests
    +-- Android UI / navigation / accessibility tests
    +-- Backend integration / auth / tenant-isolation tests
    +-- BOT evaluation and adversarial tests
    +-- Security / privacy tests
    +-- Performance / offline / low-bandwidth tests
    +-- CI build / test / artifact / release gates
    +-- Device matrix / visual regression / crash monitoring
```

---

## 5. The 8 BOT register — no invented roles

**Confirmed:** R&D owns all eight BOTs.  
**Unknown:** Their approved names, exact specializations, tools and authority boundaries are not present in the currently inspected repository. This register intentionally leaves them open.

| BOT | Name / specialization | Scope & allowed tools | Approval level | State |
|---|---|---|---|---|
| BOT-01 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-02 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-03 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-04 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-05 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-06 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-07 | To be confirmed | To be defined | To be defined | UNDECIDED |
| BOT-08 | To be confirmed | To be defined | To be defined | UNDECIDED |

Every BOT must eventually have: purpose, non-goals, input/output schema, model/provider policy, tools allowlist, data scope, permission level, budget, timeout, retry policy, memory scope, evidence requirements, evaluator, audit format, failure/recovery behavior and version/rollback procedure.

---

## 6. Shared responsibility / partnership review

This table is a proposed working agreement so progress can be checked. It does not transfer account ownership or approve risky actions.

| Work area | User / Product Owner | Assistant / Engineering | Evidence required |
|---|---|---|---|
| Product goals and priorities | Final decision | Analyze options and document trade-offs | Approved decision log |
| 8 BOT names and roles | Confirm intended roles | Design role contracts and safe architecture; do not invent roles | Approved BOT register |
| UX and visual acceptance | Test and report friction | Implement, inspect and fix | Device screenshots + checklist |
| Architecture and code | Approve product-impacting decisions | Inspect, implement and explain | PR diff + tests |
| Truth Core / AI behavior | Set acceptable product behavior | Design measurable evidence and verification controls | Evaluation dataset/results |
| Security and permissions | Approve consequential access/actions | Enforce least privilege and test boundaries | Threat model + security tests |
| GitHub changes | Own repo and approve merges | Work on audit/fix branch; preserve main | Commit/PR links + CI |
| Release/deployment/spend | Explicit approval required | Prepare and verify; never assume approval | Release checklist + rollback plan |
| Final acceptance | User decides whether it meets expectations | Report facts, gaps and known limitations | Signed-off acceptance checklist |

### Change-control rules

1. Keep work on `audit/fix` or another explicitly agreed feature branch; do not silently change `main`.
2. No merge, production deployment, destructive data change or paid external action without explicit approval.
3. Before replacing data/files: preserve current version and record the source SHA.
4. Every fix records: issue ID, root cause, changed files, test commands/results, residual risks and commit SHA.
5. A green build alone does not mean feature complete. Test the user journey.
6. No feature is marked DONE if it is only a mock, disabled control, static card or hard-coded status.
7. When a feature is not ready, hide it from the normal user flow or label it honestly as unavailable.

---

## 7. Current repository structure — what actually exists

```text
C-GPT-LITE/                         [VERIFIED at audited commit]
+-- .github/workflows/
|   +-- android-ci.yml
|   +-- backend-ci.yml
+-- android/
|   +-- app/
|       +-- build.gradle.kts
|       +-- src/main/
|           +-- AndroidManifest.xml
|           +-- java/com/cgptlite/app/
|               +-- MainActivity.kt
|               +-- CgptLiteTheme.kt
|           +-- res/values/styles.xml
+-- backend/
|   +-- cgpt_api/
|   |   +-- __init__.py
|   |   +-- main.py
|   +-- tests/test_api.py
|   +-- requirements.txt
|   +-- requirements-dev.txt
+-- docs/
|   +-- ARCHITECTURE.md
|   +-- PRODUCT_STRATEGY.md
+-- build.gradle.kts
+-- settings.gradle.kts
+-- gradle.properties
+-- README.md

Missing from current tree: Gradle Wrapper; Android test source sets; navigation/domain/data/feature packages; ViewModels/repositories/DI; Room/DataStore; provider adapters; BOT runtime; Truth Core/verification/healing modules; local model runtime; API client; auth/tenant modules; database migrations; observability/release documentation.
```

---

## 8. CI and build evidence at the initial audit baseline

**F-010 follow-up:** The updated backend implementation and six-test suite were executed in an isolated local test directory using the same implementation/test contents committed to this branch: `6 passed`. This is a local verification, not yet a GitHub Actions run. The full CI result remains pending.

| Check | Observed result | Interpretation |
|---|---|---|
| Backend CI run 50154395761 | Passed | Existing four backend tests passed in that run; does not prove production security |
| Android CI run 50154395768 | Overall failed | Build/test command passed; artifact upload failed |
| Android unit tests | `NO-SOURCE` | No Android unit tests actually ran |
| Debug APK assembly | Build successful | APK was assembled in CI |
| Artifact upload | Failed | GitHub Actions storage quota exhausted; no artifact from this run |
| Emulator/device QA | Not run in this audit | Runtime visual and usability quality unknown |

---

## 9. Recommended fix order

1. **F-017 + F-015:** reproducible build and real Android test foundation.
2. **F-021 + F-022 + F-023:** modular Android architecture and persistence foundation.
3. **F-001 + F-002 + F-003 + F-004:** one complete, reliable chat journey with one provider.
4. **F-006 + F-007:** evidence/Truth Core and independent verification before adding autonomous research.
5. **F-009 to F-014 + F-036:** backend identity, tenant isolation, secrets, API controls and action governance before remote BOT execution.
6. **F-005 + F-034 + F-035:** R&D orchestration, eight BOT registry/runtime, approval and audit.
7. **F-026 to F-032 + F-037 + F-038:** Knowledge, files, multimodal, onboarding, usage and accessibility.
8. **P2 capabilities:** RAG, graph, learning, local models and external integrations only after measurable core quality.

This order is a recommendation based on dependencies and risk, not a claim that implementation has begun.

---

## 10. Definition of Done — per feature

A feature can be marked **DONE** only when all are true:

- [ ] User problem and expected result are defined.
- [ ] UI is connected to real behavior; no dead buttons or fake status.
- [ ] Loading, empty, offline, error, retry and cancellation states are designed where relevant.
- [ ] Permissions, privacy, data storage and cost implications are documented.
- [ ] Unit/contract/integration/UI tests exist and execute.
- [ ] Manual user journey is verified on a real emulator/device.
- [ ] Accessibility and localization impact is checked.
- [ ] Logs contain enough diagnostic context without leaking secrets or private prompts.
- [ ] Rollback/recovery is possible for state-changing behavior.
- [ ] Commit/PR, CI evidence and known limitations are recorded.

---

## 11. Audit limitations and next decisions

- The initial audit used the repository tree, source files, PR metadata and GitHub Actions logs at the baseline commit above. Subsequent implementation entries are recorded separately in this document.
- No physical-device/emulator session, screenshot inspection, penetration test, provider account test or load test was performed.
- The precise eight BOT roles are unknown in the inspected source and require the product owner's approved definitions.
- Public release, hosted billing, local model target devices and bot-created-bot authority remain undecided.
- The current backend is a prototype; do not expose it as a public multi-user service.

**Next action:** Treat this document as the baseline register. Resolve one P0 issue at a time, update the status/evidence here, and do not mark a fix complete until the relevant tests and user journey pass.


## 9. Implementation log — one root cause at a time

### H-001 — Home had no meaningful user action

- **Root cause:** Home was a static dashboard made of status/roadmap cards. There was no real user task flow, persistence layer, or state owner.
- **Implemented:** Replaced the static Home dashboard with a local task inbox. Users can capture a task/idea, see open/completed counts, mark tasks complete, refresh, and delete only after a confirmation dialog.
- **Architecture:** Added an app-private SQLite store and a Home ViewModel. Database operations run on `Dispatchers.IO`; UI observes a `StateFlow`. Input is trimmed and limited to 200 characters. Empty/whitespace-only input is rejected.
- **Privacy/claims:** Tasks stay in the app's local database. Home explicitly says this is a task inbox, not an AI response. No provider/network call is implied.
- **Files:** `HomeTaskStore.kt`, `HomeViewModel.kt`, `HomeTaskValidationTest.kt`, and updated `MainActivity.kt`.
- **Tests added:** Four JUnit tests cover trimming, blank input, maximum length and over-limit input.
- **Verification:** Source has been committed to `audit/fix`. Android build, JUnit execution and device/emulator interaction are **PENDING** GitHub Actions/device verification. Do not mark H-001 fully verified until those checks pass.
- **Remaining:** Add database CRUD instrumentation tests, ViewModel tests, Compose interaction tests, keyboard/insets checks, and accessibility checks. Real AI chat remains F-001's remaining scope.

### F-010 — Mission list pagination

- Bounded `limit`/ `offset` and stable ordering implemented.
- Six backend tests passed in a prior isolated local execution; GitHub CI for the current branch head remains the authoritative follow-up.


---

## 6. Implementation log — 2026-12-18 workspace architecture pass

- **H-002 — Activity/navigation decomposition:** MainActivity is now lifecycle-only; five-tab routing lives in `AppNavigation.kt`; Home UI is in `home/HomeScreen.kt`, R&D/Knowledge in `workspace/WorkspaceScreens.kt`, and AI Hub/Settings in `settings/ControlScreens.kt`.
- **H-003 — Local repository boundary:** added `WorkspaceRepository` and `LocalWorkspaceRepository`; SQLite calls run on `Dispatchers.IO`. HomeViewModel now depends on the interface rather than SQLite directly.
- **H-004 — Versioned local workspace storage:** kept the existing database filename `cgpt_home.db`; increased schema version 1→2; retained `home_tasks`; added `research_missions` and `knowledge_notes` using additive migration. Existing task data is not intentionally dropped or rebuilt.
- **H-005 — Real local workflows:** R&D can save/delete local mission plans (always labelled PLANNED, not executed); Knowledge can save/delete local notes; AI Hub can save a preferred provider locally (not a connection); Settings explains local-only/offline and data-loss boundaries and exports tasks/missions/notes to a versioned JSON file via the Android document picker. Draft fields clear only after successful writes.
- **H-006 — Compose interaction tests:** added emulator tests for all five destinations, Home task capture/completion, R&D mission creation, Knowledge note creation and provider preference persistence. Added v1→v2 SQLite migration and JSON export instrumentation tests. Android CI now includes an emulator step for `connectedDebugAndroidTest`; both workflows use per-branch concurrency to cancel stale validation runs.
- **Verification status at authoring:** GitHub Actions has not yet reported the new Android build + unit + emulator test chain. Source changes are committed to `audit/fix`; do not mark H-002–H-006 fully verified until CI passes and a real device/emulator review is completed.
- **Known gaps:** no AI chat/provider adapter, no BOT executor, no cloud sync, no account deletion flow, no Gradle Wrapper committed yet, and no real device visual QA. Local backup import/restore source is now implemented but its tests are pending. SQLite is intentionally used for this incremental migration because the app already stores user tasks in that database; introducing Room now would add a second schema migration risk before the current data has migration tests.


## 12. Implementation log — 2026-12-19 P0 remediation branch

### F-051 — malformed Settings navigation source

- **Evidence:** `android/app/src/main/java/com/cgptlite/app/AppNavigation.kt` line 79 contained literal backslash-n sequences in Kotlin source. Direct read from the `audit/fix` branch confirmed the malformed line.
- **Root cause:** source was written with escaped newline text rather than actual newlines in the Settings branch.
- **Fix:** replaced that branch with normal Kotlin syntax while preserving the selected-theme state, persistence call, error message, and Settings screen parameters.
- **Regression coverage:** added `ThemePreferenceStoreTest` for persisted theme read-back and fallback to `SYSTEM` on an unknown stored value.
- **Verification:** source update and test-file commit are confirmed on `fix/p0-completion`; Android compilation and emulator tests are NOT RUN yet.

### F-017 — standalone Android Gradle project and wrapper bootstrap

- **Fix:** moved Gradle settings, plugin declarations, and Gradle properties to `android/`; the Android app module is now `:app`. Removed obsolete root Android Gradle files.
- **CI:** Android workflow runs from `android/`, pins Gradle 9.6.0 and a SHA-256 distribution checksum, generates a wrapper if absent, builds the APK, runs JVM tests and API 35 emulator tests, and attempts to publish the authentic wrapper as an artifact.
- **Verification:** workflow source has been committed and read-back is pending. Wrapper binary is not yet checked into the repository; CI result and artifact are pending.

### Branching / preservation

- Created `fix/p0-completion` from `audit/fix` so the 99-commit application implementation remains the base.
- `main`, `audit/fix`, PR #1 and PR #2 have not been merged or force-pushed.
- `fix/android-build-bootstrap` is retained as a separate earlier branch; it is not the base for this remediation.

### F-052 — non-ASCII bearer token could raise TypeError

- **Evidence:** the previous `require_auth` passed Python `str` values directly to `secrets.compare_digest`; its string overload accepts ASCII only.
- **Fix:** both supplied and expected bearer values are encoded as UTF-8 bytes before constant-time comparison. Missing credentials compare against an empty byte string and return 401; missing server configuration remains 503.
- **Regression coverage:** added direct tests for non-ASCII supplied credentials (401) and missing configured token (503).
- **Verification:** code and tests committed on `fix/p0-completion`; backend test command has NOT RUN yet on this head.

### F-053 — safe local backup import/restore

- **Scope:** `cgpt-lite-local-workspace` schema version 1 JSON only; tasks, research plans and notes. Provider settings, AI conversations, credentials and cloud data are intentionally not included.
- **Validation:** 5 MiB maximum input, maximum 10,000 records per collection, exact format/schema version, required typed fields, positive unique IDs per collection, bounded trimmed titles/note body, non-negative timestamps, boolean task completion and `PLANNED` mission status.
- **Merge:** keeps local data; imports original IDs where available and skips/report counts on primary-key collisions.
- **Replace:** requires a second explicit confirmation; saves an app-private `filesDir/workspace-backups` safety snapshot first and replaces only the three local workspace tables inside one SQLite transaction. A failure inside the transaction rolls back the table changes.
- **UI:** user selects JSON through Android's document picker, sees a record-count preview, then chooses Merge, Replace or Cancel. Settings is vertically scrollable.
- **Tests added:** merge/collision handling, replace/original-ID preservation, private safety backup content, invalid version leaves existing records untouched, duplicate IDs and size cap. The Settings navigation test also checks the restore entry point.
- **Verification:** code and tests committed on `fix/p0-completion`; Android build and instrumentation tests have NOT RUN because GitHub Actions jobs on this branch fail before creating runner steps. Physical-device QA remains NOT RUN.