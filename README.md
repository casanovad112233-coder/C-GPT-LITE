# C~GPT-LITE

A local-first, multi-model AI workstation for Android, built around **Reason → Execute → Audit**.

> Early engineering scaffold: live provider adapters, AI chat, and BOT execution are not implemented yet.

## Start here

- **Repository rules for developers and AI agents:** [AGENTS.md](AGENTS.md)
- **Contribution workflow and PR checklist:** [CONTRIBUTING.md](CONTRIBUTING.md)
- **Source tree, file ownership and cleanup policy:** [Repository Structure](docs/REPOSITORY_STRUCTURE.md)
- **Architecture:** [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- **Current findings and app tree:** [docs/MASTER_AUDIT_AND_APP_TREE.md](docs/MASTER_AUDIT_AND_APP_TREE.md)
- **Acceptance and verification standard:** [docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md](docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md)
- **Current engineering handoff:** [docs/SESSION_HANDOFF.md](docs/SESSION_HANDOFF.md)
- **Product direction:** [docs/PRODUCT_STRATEGY.md](docs/PRODUCT_STRATEGY.md)

## Repository layout

- `android/` — Kotlin + Jetpack Compose Android client.
- `backend/` — FastAPI mission-queue prototype.
- `.github/workflows/` — Android and backend CI.
- `docs/` — architecture, product decisions, audits, acceptance criteria and handoff records.

See [Repository Structure](docs/REPOSITORY_STRUCTURE.md) for the audited source tree, module responsibilities, file placement rules, and safe deletion policy.

## Current Android local workflows

- **Home:** device-local task capture, completion and deletion.
- **AI Hub:** locally saved preferred provider; no provider is connected.
- **R&D:** local mission planning only; no BOT executes missions.
- **Knowledge:** device-local notes; no cloud indexing or RAG.
- **Settings:** local storage/privacy information and JSON export; import/restore is not implemented.

The local workspace uses versioned SQLite and preserves the existing `cgpt_home.db` Home-task table during the v1→v2 additive migration. See [Android Local Workflows](docs/ANDROID_LOCAL_WORKFLOWS.md).

## Backend quick start

```bash
cd backend
python -m venv .venv
. .venv/bin/activate
pip install -r requirements-dev.txt
export CGPT_LITE_API_TOKEN='replace-with-a-long-random-secret'
uvicorn cgpt_api.main:app --host 127.0.0.1 --port 8000
```

Run tests from `backend/`:

```bash
PYTHONPATH=. pytest -q
```

**Security warning:** the backend is a prototype using a shared bearer token without user identity or tenant isolation. Do not expose it as a public multi-user service.

## Android build and CI

- Android CI: `.github/workflows/android-ci.yml`
- Backend CI: `.github/workflows/backend-ci.yml`
- Android CI currently installs Gradle directly. The checked-in Gradle Wrapper is absent; do not assume `./gradlew` works until the authentic wrapper files are added and verified.
- Check CI for the exact commit being reviewed. An older green run does not verify a newer commit.
- Emulator CI is not a substitute for physical-device QA.

## Development and change policy

1. Read [AGENTS.md](AGENTS.md) before making broad changes.
2. Record each finding with evidence and root cause before fixing it.
3. Preserve existing data, IDs, relationships and behavior.
4. Add and run relevant tests; distinguish NOT RUN from PASS.
5. Record device and recovery evidence where applicable.
6. Keep changes on the working branch and PR until explicitly approved.

PR #1 remains Draft/Open and targets `main`. Do not merge, release, or deploy production without explicit approval.

## Current product boundary

This is not yet a production-ready AI agent. Live AI chat/provider adapters, secure credential management, cloud sync, import/restore, model routing, BOT runtime, RAG/document ingestion, user/tenant authentication, and production operations remain future work. The five-tab structure and planned features must not be presented as implemented until their acceptance criteria are verified.
