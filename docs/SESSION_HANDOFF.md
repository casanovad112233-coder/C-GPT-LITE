# C~GPT-LITE — Session Handoff Pointer

**Updated:** 2026-12-19 05:52 (Asia/Dhaka)  
**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Canonical handoff:** [docs/PROJECT_HANDOFF.md](PROJECT_HANDOFF.md)

This file is intentionally a short pointer. The complete, reconciled project state, product intent, architecture, feature inventory, exact GitHub branch/PR state, CI evidence, security boundaries, acceptance lifecycle and next-step plan are maintained in **[PROJECT_HANDOFF.md](PROJECT_HANDOFF.md)**.

## Last inspected source baseline

- Branch: `fix/p0-completion`
- Commit: `58ab7cf26fee99d3cb08c15e16f48599856f1057`
- Current source PR: [#4](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/4), open, not draft, targets `main`.
- Earlier broad implementation PR: [#1](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/1), open, draft, targets `main`.
- Documentation handoff PR: [#5](https://github.com/casanovad112233-coder/C-GPT-LITE/pull/5), open, not draft, targets `fix/p0-completion`.
- GitHub Actions runner blocker: [Issue #6](https://github.com/casanovad112233-coder/C-GPT-LITE/issues/6).
- Default branch: `main`; do not merge or release without explicit approval.

## Product goal

A local-first Android AI workbench built around **Reason → Execute → Audit**, preserving five top-level destinations: Home, AI Hub, R&D (home for all eight planned BOTs), Knowledge and Settings. The intended workflow is Ask → Choose → Work → Verify → Keep → Act. Do not invent unspecified BOT names or authorities.

## Current source-level boundary

- Home: local task workflows.
- AI Hub: local preferred-provider setting only; no live provider adapter.
- R&D: local `PLANNED` missions; no BOT execution.
- Knowledge: local notes; no RAG or cloud indexing.
- Settings: local theme/privacy/storage information, JSON export and implemented local JSON import/restore. Restore test sources exist but are not yet executed on the inspected source head.
- Backend: FastAPI/SQLite prototype with shared bearer token and no tenant isolation; not safe for public multi-user exposure.

## Current verification and blocker

The Android and backend Actions jobs associated with source commit `58ab7cf26fee99d3cb08c15e16f48599856f1057` failed within seconds before any workflow steps were recorded. Both job records had empty steps, runner ID 0 and no runner name. **Root cause (verified 2026-12-19): GitHub did not start the jobs because recent account payments have failed or the Actions spending limit needs to be increased.** Repository Actions are enabled. The billing API is not readable with the current token (HTTP 403), so the payment-versus-spending-limit sub-cause is still blocked. Do not rerun workflows or change application code until the account owner changes billing. See [Issue #6](https://github.com/casanovad112233-coder/C-GPT-LITE/issues/6) and the authoritative handoff.

No current-head Android APK build, JVM test, emulator instrumentation, backend pytest, physical-device QA, live provider connection or BOT execution is claimed as passing.

## GitHub-only continuation rule

All future project work should be performed through GitHub branches, commits, pull requests, repository files and GitHub Actions. Do not require Termux/local Git/local Gradle as the normal workflow. Re-fetch the current branch head before writes, inspect before edits, read back changes, verify commit/PR heads and report test results only when Actions provides evidence.

**Continue from:** [the authoritative project handoff](PROJECT_HANDOFF.md), not from older status summaries in this file.
