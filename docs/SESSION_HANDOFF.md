# C~GPT-LITE — Session Handoff Pointer

**Updated:** 2026-12-19 21:24 (Asia/Dhaka)  
**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Canonical handoff:** [docs/PROJECT_HANDOFF.md](PROJECT_HANDOFF.md)

## Verified GitHub state

- Source branch: `fix/p0-completion`
- Latest source branch head: `37dce52eb1d15b3f5abd82fc7c1601f5461b1c1c`
- Source PR #4: open, not draft, mergeable, not merged; targets `main`.
- Documentation PR #5: open, not draft, mergeable, not merged; targets `fix/p0-completion`.
- `main` remains at `a4a19efc702b38aa59035469700da7126f44c3ba`; no write or PR merge into `main` was performed.
- The source branch now contains a two-parent integration commit that records both the prior remediation head and the then-current `main` head. The source tree was preserved.

## Product goal

Build the intelligent C~GPT-LITE AI workflow application in the supplied six-screen visual direction, retaining five top-level destinations: Home, AI Hub, R&D (home for eight planned BOTs), Knowledge and Settings. The product must understand goals, plan work, coordinate approved models/tools/agents, verify outputs, preserve user-governed knowledge and deliver completed work. Current source does not yet provide live provider adapters, BOT execution or RAG.

## Verification and blocker

Push-triggered Android run [50541497182](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50541497182) and Backend run [50541497198](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50541497198) for the latest source integration commit failed. Job metadata did not expose executed steps; no current-head build or test pass is established. The previously verified GitHub Actions billing/spending-limit blocker remains unresolved. Do not dispatch or rerun workflows until the account owner confirms the billing/spending limit has been fixed.

## Safety boundary

No PR was merged into `main`; no force-push, history rewrite, release or production deployment was performed. The backend remains a shared-token prototype without tenant isolation and must not be exposed as a public multi-user service. Tests not run remain NOT RUN.

**Continue from:** [the authoritative project handoff](PROJECT_HANDOFF.md). Re-fetch branch heads before every write.

---

## Current continuation record — 2026-12-20 (Asia/Dhaka)

This section supersedes earlier branch, PR and CI status statements above where they conflict. Earlier entries are retained as historical evidence.

### Verified GitHub state
- PR #4 was merged into `main` on 2026-12-19; merge commit `db9cdd9de3f41eff9cb2c88d97a6e9f243bb1009`.
- PR #5 was merged into `fix/p0-completion` on 2026-12-19; merge commit `01e466fc40228a73deba100bccc007d976631d7c`.
- PR #2 was merged into `main`; merge commit `a4a19efc702b38aa59035469700da7126f44c3ba`.
- PR #1 remains Draft/Open and unmerged.
- PR #7 was closed without merge because it had diverged from its base after handoff changes.
- PR #8 is the active Draft/Open workflow-engine review, targeting `fix/p0-completion`; its current head at this record is `67c26f74be40e77f76648ad2767c2f715652fe1c`.
- PR #8 branch `feat/durable-workflow-engine-current` is based directly on `01e466fc40228a73deba100bccc007d976631d7c`; compare reports it ahead by six commits and behind by zero.

### Durable workflow engine slice
- Adds SQLite-persisted workflow and step state.
- Validates dependency graphs (workflow-local unique step IDs, known dependencies, no self-dependency, duplicate dependency or cycle).
- Adds authenticated create/read and start/complete/fail/retry endpoints.
- Requires dependencies to complete before a step can start.
- Uses SQLite write transactions.
- Regression test creates two workflows with the same step ID and checks their state remains isolated.
- Regression tests cover invalid state transitions, missing workflow/step IDs, and persistence across API module reinitialization.
- Additional tests reject invalid transitions and missing workflow/step IDs, and verify persisted workflow state remains readable after API module reinitialization (a process-restart approximation, not an OS-process test).
- This is a state engine, not an LLM or BOT executor. No provider adapter, worker, scheduling, cancellation, pause/resume, tenant isolation or artifact store is claimed.

### Verification and CI
- Earlier PR #7 head `32cccd4980f465558e7551d0b3a1fb5cb55583f5` had Backend CI run `50542453134` and Android CI run `50542453124`; both failed without step details or downloadable logs. Job IDs: `155953125544` and `155953126292`.
- Earlier PR #8 head `dc34543e88d615c1a5223b532b5165312bc0f711` had Backend CI run `50542578020` and Android CI run `50542577995`; both failed without step details or downloadable logs. Job IDs: `155953517086` and `155953517688`.
- GitHub Issue #6 was corrected: only the historical billing/spending-limit annotation is marked confirmed; current-run runner assignment and successful test criteria remain unchecked. The annotation for the exact PR #7/#8 runs was not independently retrieved; their precise cause is therefore **UNKNOWN**.
- No CI run for the latest PR #8 head was returned by the connected integration at the last check.
- Backend pytest, compileall, Android build, emulator tests and physical-device QA are **NOT VERIFIED** on the latest source. No local test run is claimed.

### Next steps
1. Resolve the GitHub Actions runner/account blocker with the account owner; avoid repeated workflow dispatches while pre-runner failures persist.
2. Run backend dependency check, compileall and pytest on exact PR #8 head `67c26f74be40e77f76648ad2767c2f715652fe1c` once a runner is available.
3. Review the new invalid-transition, missing-resource and persistence tests when CI can execute them.
4. Add executor leases, ownership and idempotency before background execution.
5. Implement one real provider-backed conversation only after credential handling, request limits, cancellation, usage accounting, audit and tenant boundaries are defined.
6. Keep Android workflow integration and BOT execution disabled until API/security contracts are tested.



## AI conversation foundation — 2026-12-20

- Work branch: `feat/ai-conversation-foundation-p0`, based on `fix/p0-completion`; `main` and existing draft PRs are unchanged.
- Added a bearer-authenticated `POST /api/v1/chat` endpoint and a server-side Anthropic Messages adapter. Provider credentials and model identifiers are environment-configured on the backend; no provider key is shipped in the Android app.
- Added bounded request validation, explicit provider configuration readiness, timeout/rate-limit/upstream error mapping, and a Truth Core system instruction against invented evidence or actions.
- Android Home conversation panel, AI Hub HTTPS backend settings, Android Keystore token encryption, and authenticated API client have been added. Android compilation/device tests and live backend/provider connectivity are still NOT VERIFIED.
- Backend tests for this slice: local isolated tests are reported in the session record; GitHub CI is still required for repository-level verification.
- Remaining: Android connection/client/UI integration, persistent chat history, Knowledge retrieval, provider live test, tenant isolation, BOT executor, and device/recovery QA.


### Integrated AI and Knowledge work — 2026-12-20
- Feature branch `feat/ai-conversation-foundation-p0`; draft PR #9 targets `fix/p0-completion`. No merge or main-branch changes.
- Android Home conversation sends requests through the authenticated FastAPI backend. Backend uses Anthropic Messages API with server-side `ANTHROPIC_API_KEY` and environment-configured model IDs.
- Android backend bearer token is encrypted at rest with AES-GCM and Android Keystore. HTTPS-only connection URL validation is in place; client redirects are disabled to avoid forwarding auth headers.
- Added bounded local lexical retrieval from SQLite Knowledge notes (max five, max 4,000 chars each) and backend context validation (max 12,000 aggregate chars). UI lists note titles used. Notes are framed as untrusted reference material.
- Unsupported OpenAI/Gemini/Grok provider choices are disabled in AI Hub; Anthropic remains the first adapter.
- Added backend Knowledge-context tests and Android retrieval unit tests.
- GitHub Actions still cannot start jobs: latest runs 50578037397 (Android) and 50578037300 (Backend) both have runner_id=0, blank runner_name, zero steps. A rerun attempt did not resolve this. No Android compilation, backend CI, emulator test, or live provider test has been verified.
- Remaining critical gaps: durable chat history, streaming/cancel/retry, live backend/provider readiness check, real workflow worker with explicit approval and bounded tools, per-user auth/tenant isolation, semantic/vector RAG, multi-provider adapters, accessibility/performance and device QA.
- Do not describe this as superintelligence or a production-ready autonomous agent. It is an early AI workbench vertical slice pending runtime verification and infrastructure.

- Provider base URL is now validated as HTTPS with no embedded credentials/query/fragment; a regression test rejects HTTP provider endpoints.
- Failed AI requests now remove the unanswered prompt from session history while retaining the Compose draft for retry; Knowledge-load cancellation is rethrown rather than swallowed.


## 2026-12-21 continuation — AI foundation and Android API 26 lint

- Current integrated source baseline inspected: `aa69bb4b0dc1b17a3c0d7e11ec13ff716c74b4de` (merge of PR #9, AI conversation foundation).
- PR #9's source adds an Anthropic-backed chat endpoint, Android Home chat panel, HTTPS backend connection settings, Android Keystore encryption for the backend bearer token, and bounded lexical retrieval from local Knowledge notes. It does **not** provide durable chat history, streaming, cancellation, multi-provider routing, BOT execution, or tenant isolation.
- Created review branch `fix/android-theme-api26-lint` from the exact integrated source baseline.
- Finding F-054: Android lint flagged `android:windowLightNavigationBar` in the unqualified `values/styles.xml` while `minSdk=26`. Root cause: API 27-only theme attribute was placed in the base resource set.
- Fix committed on the review branch: base API 26 theme now uses a dark navigation bar without the API 27 attribute; `values-v27/styles.xml` adds the light navigation bar configuration for API 27+.
- Diagnostic build of the pre-fix source completed Kotlin compilation and APK assembly, but `:app:lintDebug` failed with the F-054 error. No post-fix CI result is available yet; Android JVM test status for the integrated commit remains NOT VERIFIED.
- Backend tests on the integrated source baseline were executed in an isolated Python 3.12 environment: `25 passed, 1 warning`; `compileall` is pending confirmation in the process output. This local result does not replace GitHub CI.
- No provider credentials were accessed or changed. No external provider request was made. The existing Anthropic backend configuration remains the only implemented provider adapter at this point.
- Official provider documentation was inspected for a future multi-provider slice: [DeepSeek Chat Completions](https://api-docs.deepseek.com/api/create-chat-completion.md) and [Z.AI Chat Completion](https://docs.z.ai/api-reference/llm/chat-completion). These sources confirm OpenAI-compatible chat-completions interfaces; implementation and contract tests are still pending.
- The backend remains a shared-token, single-user prototype. Do not expose it as a public multi-user service. Live provider connectivity, tenant isolation, durable chat history, streaming/cancellation, BOT runtime, emulator instrumentation, and physical-device QA remain NOT VERIFIED / NOT IMPLEMENTED as appropriate.


## 2026-12-21 provider adapter continuation

- Provider branch: `feat/deepseek-zai-provider-adapters`, based on the reviewed AI foundation and Android API 26 lint-fix branch.
- Added backend adapter selection via the authenticated `X-CGPT-Provider` header. Supported provider IDs on this branch: `anthropic`, `deepseek`, and `zai`.
- Anthropic continues to use its Messages API. DeepSeek and Z.AI GLM use their official OpenAI-compatible Chat Completions API shapes. Their API keys remain server-side; Android stores only the backend bearer token.
- Server configuration is environment-only: `DEEPSEEK_API_KEY` / `DEEPSEEK_MODEL` (or tier-specific model variables) and `ZAI_API_KEY` / `ZAI_MODEL` (or tier-specific model variables). Defaults for the documented HTTPS base URLs are in the adapter. Model IDs are not hard-coded.
- Added provider readiness reporting, Android provider selection/routing, and tests for adapter request/response mapping, missing credentials, insecure base URLs, routing and readiness.
- Fixed provider preference fallback: an older unsupported saved selection no longer causes the first chat to target an unavailable adapter; default is Claude, and DeepSeek/Z.AI can be selected.
- Official docs inspected: [DeepSeek Chat Completions](https://api-docs.deepseek.com/api/create-chat-completion.md) and [Z.AI Chat Completion](https://docs.z.ai/api-reference/llm/chat-completion). These confirm endpoint shapes and bearer authentication.
- **NOT VERIFIED:** this provider branch has not yet passed backend pytest, Android compilation/JVM tests, GitHub Actions, emulator tests, or live provider requests. No provider API key was supplied or accessed. Do not claim live provider connectivity.
- Security remains limited by the shared bearer token and absent tenant identity/ownership. No public multi-user deployment is safe. Streaming, durable chat history, cancellation, usage budgets, executor workers, eight BOT roles/runtime, and physical-device QA remain outstanding.


### GitHub Actions evidence — 2026-12-21
- PR #12 (lint fix) head `e691dd02302db4e7b70b6eda7c32dc37f4ef45e2`: Android run [50666043547](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666043547), Backend run [50666043656](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666043656). Both jobs failed before exposing steps; logs were unavailable.
- PR #13 (provider adapters) latest inspected head before this handoff update: `df011d3d829603364f3c51a21bbb2395c4a98337`: Android run [50666360788](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666360788), Backend run [50666360782](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50666360782). Both jobs exposed empty step arrays; logs were unavailable. Exact failure cause is UNKNOWN.
- No backend or Android test pass is established for the provider branch. Do not rerun repeatedly until runner provisioning is restored or a current diagnostic explains the failure.
- TinyFish's authenticated GitHub browser inspection could not start because its wallet balance was negative; no browser-side inspection or account changes occurred.

## 2026-12-21 provider registry test correction

- Continuation branch: `fix/provider-registry-test-sync`, created from PR #14 head `5e3387dd242c300e5721cf49b1648f06cfe0e6b5`; PR #14 and all earlier draft PRs remain unchanged.
- Finding F-059 (confirmed): `backend/cgpt_api/main.py` returns six provider catalog entries (OpenAI, Google Gemini, Anthropic, xAI, DeepSeek, Z.AI GLM), while `backend/tests/test_api.py::test_providers_requires_bearer_token` still expected four. This assertion would fail once Backend CI reaches pytest.
- Fix: the test now asserts the exact six provider IDs in API order. This checks the public registry contract without depending on machine-specific provider credentials.
- GitHub commit: `e1ba439ac727670c3ac6a8ef4afd6fb20929b2c9`. The updated test file was read back from the branch; the new assertion is present.
- **NOT RUN:** backend pytest, Android tests/build, emulator/device QA. GitHub Actions currently fails before runner assignment (runner_id=0, no steps), and the connected desktop device is offline. Do not describe this test fix as runtime-verified.
- Next: restore a runnable test environment; run `cd backend && PYTHONPATH=. pytest -q`; then continue WP-01 acceptance work (streaming, cancellation, durable conversation history and retry) before treating AI chat as complete.
- Release boundaries: keep `main` unchanged; do not merge draft PRs, expose the shared-token backend publicly, or enable BOT execution.

- Finding F-060 (confirmed): `MainNavigationTest` asserted obsolete AI Hub copy ("Provider preferences and connection readiness.") that is absent from the current screen. Updated it to assert the existing "Secure backend connection" heading.
- Finding F-061 (confirmed): the same Compose test attempted to select Gemini even though AI Hub deliberately disables providers without adapters. Updated the persistence test to select the implemented DeepSeek adapter instead.
- The updated Compose test file was read back from the branch. These are source/test consistency corrections only; Compose instrumentation remains **NOT RUN** because GitHub Actions cannot obtain a runner and the connected desktop is offline.


## 2026-12-22 Actions billing annotation reconfirmed

- Inspection time: 2026-12-22 05:52 Asia/Dhaka. No workflow was dispatched or rerun.
- Newest jobs on `fix/provider-registry-test-sync` @ `d9ac9f07cff0727ead47ea29e772a6f0f14c7562`:
  - Backend CI run [50845117947](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50845117947), job `156927209806`: `runner_id` 0, empty runner name, zero steps, log download HTTP 404.
  - Android CI run [50845117886](https://github.com/casanovad112233-coder/C-GPT-LITE/actions/runs/50845117886), job `156927208551`: same runner and step facts, log download HTTP 404.
- Check-run annotations on both jobs, read directly on 2026-12-22: "The job was not started because recent account payments have failed or your spending limit needs to be increased. Please check the 'Billing & plans' section in your settings".
- This supersedes the earlier 2026-12-21 note that the exact cause of the then-latest empty-step jobs was UNKNOWN. The verified cause of these jobs is the billing/spending-limit annotation. It is not an application defect.
- Actions permissions remain `enabled: true` and `allowed_actions: all`. `GET /users/casanovad112233-coder/settings/billing/actions` still returns HTTP 403 to this integration, so the sub-cause (failed payment, spending limit, or exhausted included minutes) remains UNKNOWN / BLOCKED.
- **NOT RUN:** backend pytest, Android build, JVM tests, emulator instrumentation and device QA. Do not rerun workflows until the account owner changes billing or the spending limit.
- The same evidence is recorded in section 15 of `docs/PROJECT_HANDOFF.md` on `docs/authoritative-project-handoff`.
