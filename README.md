# C~GPT-LITE

A local-first, multi-model AI workstation for Android, built around **Reason → Execute → Audit**.

> Early scaffold: provider adapters, live model calls, and agent execution are not implemented yet.

## Repository layout

- `android/` — Android application (Kotlin + Jetpack Compose)
- `backend/` — FastAPI mission-queue prototype
- `docs/` — architecture, security decisions and implementation records

## Android local workflows

- **Home:** device-local task capture, completion and deletion.
- **AI Hub:** locally saved preferred provider; no provider is connected yet.
- **R&D:** local mission planning only; no BOT executes missions.
- **Knowledge:** device-local notes; no cloud indexing or RAG.
- **Settings:** local storage, privacy and network limitations.

The local workspace uses versioned SQLite and preserves the existing `cgpt_home.db` Home-task table during the v1→v2 additive migration. See [Android Local Workflows](docs/ANDROID_LOCAL_WORKFLOWS.md) for the data contract, recovery limits and test plan.

## Backend quick start

```bash
cd backend
python -m venv .venv
. .venv/bin/activate
pip install -r requirements-dev.txt
export CGPT_LITE_API_TOKEN='replace-with-a-long-random-secret'
uvicorn cgpt_api.main:app --host 127.0.0.1 --port 8000
```

Run tests with `PYTHONPATH=. pytest -q` from `backend/`.

## Current status

This repository is an early engineering scaffold, not a production-ready AI agent. Live AI chat/provider adapters, secure credential storage, cloud sync, export/restore, local model runtime, and actual mission execution remain future work. Android CI is configured for JVM unit tests and emulator-based Compose interaction/migration tests; check the latest workflow result before treating a change as verified. See [Architecture](docs/ARCHITECTURE.md), [Android Local Workflows](docs/ANDROID_LOCAL_WORKFLOWS.md), and the [Product Strategy & Market Review](docs/PRODUCT_STRATEGY.md).
