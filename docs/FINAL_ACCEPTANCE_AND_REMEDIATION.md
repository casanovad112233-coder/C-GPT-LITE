# C~GPT-LITE — Final Acceptance & Remediation Standard

**Status:** Governing engineering standard; implementation remains incomplete.  
**Historical baseline:** `audit/fix` at `36857538568c6dbcfa8b8a603aeb8cd58b300564` (this document's original audit snapshot, not the current source head).  
**Current source/handoff state:** see [docs/PROJECT_HANDOFF.md](PROJECT_HANDOFF.md).  
**Merge boundary:** open PRs must remain unmerged unless the user explicitly approves.

## Non-negotiable completion lifecycle

Every feature, sub-feature, service, API, BOT, data workflow, and cross-cutting system must pass:

`Design → Implementation → Integration → Automated Tests → Real Device Tests → Recovery Tests → Verified`

A feature is not complete because a screen, button, model, endpoint, table, mock, or code path exists.

### Stage gates

1. **Design**
   - Define user problem, user-visible outcome, workflow, inputs/outputs, data ownership, dependencies, security/privacy, cost, failure modes, and acceptance criteria.
   - Define what the feature explicitly does not do.
2. **Implementation**
   - Implement production-intended behavior, validation, persistence, permissions, cancellation, loading/empty/error states, and diagnostics.
   - No dead controls, fake provider states, hard-coded success, or placeholder behavior presented as live.
3. **Integration**
   - Verify actual interaction with the UI, repositories, database, backend, provider, permission engine, audit log, and other required modules.
   - Verify API contracts and version compatibility.
4. **Automated Tests**
   - Add and execute relevant unit, repository, database migration, API contract, integration, UI, security, and regression tests.
   - Tests must fail when the feature is broken; assertions must verify outcomes, not merely screen presence.
5. **Real Device Tests**
   - Verify the complete user journey on a real Android device and supported emulator(s).
   - Include lifecycle/process recreation, keyboard/insets, accessibility, font scaling, low bandwidth, supported Android versions, and performance where relevant.
6. **Recovery Tests**
   - Test offline/online transitions, timeout, cancellation, process death, retry, duplicate submission/idempotency, partial writes, invalid/corrupt input, migration failure, backup/restore, rollback, and recovery from service/provider failure as applicable.
7. **Verified**
   - All applicable criteria pass with retained evidence: commit, CI run, test report, device/OS details, logs with secrets removed, and known limitations.
   - Any failed or untested gate blocks Verified status.

## Status vocabulary

- `NOT_STARTED`
- `DESIGNED`
- `IMPLEMENTED`
- `INTEGRATED`
- `AUTOMATED_TESTED`
- `DEVICE_TESTED`
- `RECOVERY_TESTED`
- `VERIFIED`

Never skip a state or infer a later state from an earlier one. A failed stage returns the feature to the relevant remediation state. Report partial progress honestly.

## Historical audited baseline — preserved for traceability

The following section records the earlier audit snapshot. It is not a current-state declaration. Use [PROJECT_HANDOFF.md](PROJECT_HANDOFF.md) for current implementation and verification status.

- Private repository: `casanovad112233-coder/C-GPT-LITE`.
- Default branch: `main`; active work branch: `audit/fix`.
- PR #1 is Draft/Open and not merged.
- Android app currently has five-tab navigation and local SQLite workflows:
  - Home: local task capture/completion/deletion.
  - AI Hub: local preferred-provider setting only.
  - R&D: local mission plans with `PLANNED` status only.
  - Knowledge: local notes only.
  - Settings: JSON export only at this historical baseline; local import/restore was added later and is described in the current handoff.
- At this historical baseline, live AI chat/provider adapters, secure provider credential connection, cloud sync, real BOT runtime/scheduler, RAG/document ingestion, account/tenant authentication, import/restore, and production-grade backend controls were not implemented. Local import/restore was implemented later; current test status is recorded in the project handoff.
- Backend uses one environment-configured shared bearer token and has no user identity or tenant isolation. It is a prototype and must not be exposed as a public multi-user service.
- Existing local DB is `cgpt_home.db`; schema v1 `home_tasks` is preserved and schema v2 adds mission/note tables.
- Gradle Wrapper was absent at this historical baseline; check the current source tree and CI artifacts before relying on this statement.
- No physical-device QA has been evidenced in the repository handoff.
- At the reviewed head, Android CI run `50173913485` and Backend CI run `50173913539` were queued. No current-head CI pass is claimed.

## Selected remediation order

### P0 — establish a trustworthy build and data foundation

1. Resolve current Android and Backend CI runs; inspect failing job logs, fix root causes only, rerun, and retain evidence.
2. Add a reproducible Gradle Wrapper and pin compatible toolchain/dependency versions; verify clean checkout build.
3. Add repository/ViewModel/database failure-path tests, process-restart persistence tests, migration rollback tests, and real-device QA.
4. Add robust local backup import/restore:
   - strict format/schema/version validation and size limits;
   - preview before applying;
   - explicit merge vs replace choice;
   - backup current data before restore;
   - transaction/rollback and post-restore integrity check;
   - preserve identifiers/relationships; never silently overwrite.
5. Fix any UI dead ends, state races, lifecycle bugs, accessibility issues, and data consistency defects found by tests.

### P1 — complete one real end-to-end AI conversation before expanding providers

1. Define provider adapter contract and one initial provider integration.
2. Design BYOK/hosted mode honestly; never ship provider secrets in source, APK constants, logs, analytics, or crash reports.
3. Implement secure credential handling, consent, revoke/delete, request timeouts, cancellation, bounded retries, streaming, usage/cost display, and provider error mapping.
4. Implement durable conversation/thread/message persistence, history/search, attachments with explicit supported formats/limits, retry/regenerate, and offline draft preservation.
5. Add mocked contract tests plus controlled live-provider integration tests; never represent mocks as live connectivity.
6. Add Truth Core output metadata: verified facts, assumptions, inferences, unknowns, citations/provenance, contradictions, and correction history. Do not claim factual verification without evidence.

### P1 — backend security before any remote mission or BOT execution

1. Replace shared-token-only access with real identity, authorization, user ownership, and tenant isolation.
2. Add per-user secret handling, key rotation/revocation, TLS deployment requirements, rate limits, quotas, request limits, audit events, retention/deletion, and abuse controls.
3. Add authorization-negative tests proving one user cannot read or mutate another user's records.
4. Add database migration/backup/restore, concurrency handling, idempotency, worker health/readiness, and operational monitoring.
5. Keep remote execution disabled until permission enforcement and audit evidence are verified.

### P2 — R&D and eight BOTs

1. Define each BOT's approved role, inputs/outputs, tools allowlist, data scope, model policy, budget, timeout, memory scope, approval threshold, evaluator, audit schema, recovery policy, and version/rollback.
2. Implement scheduler/queue/worker lifecycle with queued/running/paused/completed/failed states grounded in actual execution.
3. Implement supervisor, task delegation, approval inbox, cancellation, resumability, execution logs, evidence handoff, and safe recovery.
4. Start read-only. Consequential external writes require explicit user approval.
5. Evaluate BOT quality and security with adversarial, prompt-injection, data-boundary, and regression suites.

### P2 — Knowledge and research

1. Implement file ingestion with MIME/type/size validation, safe parsing, progress, cancellation, and durable source metadata.
2. Implement indexing/retrieval with project scopes, provenance, chunk/source links, freshness, deletion propagation, and citation correctness tests.
3. Implement research missions only after identity, provider, Truth Core, permission, audit, and recovery layers are ready.
4. Knowledge graph and autonomous learning remain gated until source traceability, evaluation, versioning, and rollback exist.

### P3 — release readiness

- Accessibility, localization (including Bengali/English), low-bandwidth behavior, battery/memory/performance, privacy, security, crash/ANR, and device matrix checks.
- Release signing, versioning, reproducible build, SBOM/dependency review, secret scanning, vulnerability checks, backup/restore drill, rollback plan, and release notes.
- Production deployment, merging to `main`, paid services, and destructive migrations require explicit user approval.

## Per-feature evidence record

For each feature, maintain:
- Feature ID and user problem.
- Design/acceptance criteria.
- Changed files and commit SHA.
- Integration dependencies and API/schema versions.
- Automated test names, command, result, and CI run URL.
- Real device/emulator model, Android version, test journey, and result.
- Recovery scenarios tested and outcomes.
- Security/privacy/cost review.
- Known limitations, unresolved defects, and rollback method.
- Final status and evidence supporting that status.

## Release rule

**Built ≠ Integrated ≠ Tested ≠ Verified.**

The app must not be described as fully functional or production-ready until every release-critical feature has passed its complete lifecycle and the overall release gates have passed. Keep `main` unchanged until explicit approval. Consult the current project handoff for live PR state.
