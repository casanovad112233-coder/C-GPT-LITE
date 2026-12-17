# C~GPT-LITE

A local-first, multi-model AI workstation for Android, built around **Reason → Execute → Audit**.

> Early scaffold: provider adapters, live model calls, and agent execution are not implemented yet.

## Repository layout

- `android/` — Android application (Kotlin + Jetpack Compose)
- `backend/` — FastAPI mission-queue prototype
- `docs/` — architecture and security decisions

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

This repository is an early engineering scaffold, not a production-ready AI agent. Provider integrations, secure Android credential storage, local model runtime, and actual mission execution remain future work. See [Architecture](docs/ARCHITECTURE.md) and the [Product Strategy & Market Review](docs/PRODUCT_STRATEGY.md).
