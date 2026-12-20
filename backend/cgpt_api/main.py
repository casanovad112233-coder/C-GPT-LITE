from __future__ import annotations

import os
import secrets
import sqlite3
from contextlib import asynccontextmanager, closing
from datetime import datetime, timezone
from pathlib import Path
from typing import Literal
from uuid import uuid4

from fastapi import Depends, FastAPI, Header, HTTPException, Query, status
from pydantic import BaseModel, Field, field_validator

from cgpt_api.chat import router as chat_router
from cgpt_api.workflows import init_workflow_db, router as workflow_router

APP_VERSION = "0.2.0"
DB_PATH = Path(os.environ.get("CGPT_LITE_DB", "./cgpt_lite.db"))
API_TOKEN = os.environ.get("CGPT_LITE_API_TOKEN", "")
DEFAULT_MISSION_PAGE_SIZE = 20
MAX_MISSION_PAGE_SIZE = 100

@asynccontextmanager
async def lifespan(_: FastAPI):
    init_db()
    init_workflow_db()
    yield

app = FastAPI(title="C~GPT-LITE API", version=APP_VERSION, lifespan=lifespan)

def connect_db() -> sqlite3.Connection:
    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn

def init_db() -> None:
    with closing(connect_db()) as conn:
        conn.execute(
            """CREATE TABLE IF NOT EXISTS missions (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                objective TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at TEXT NOT NULL
            )"""
        )
        conn.commit()

class MissionCreate(BaseModel):
    title: str = Field(min_length=1, max_length=160)
    objective: str = Field(min_length=1, max_length=5000)

    @field_validator("title", "objective", mode="before")
    @classmethod
    def strip_required_text(cls, value: object) -> object:
        if isinstance(value, str):
            return value.strip()
        return value

class Mission(BaseModel):
    id: str
    title: str
    objective: str
    status: Literal["queued", "running", "paused", "completed", "failed"]
    created_at: str

def require_auth(authorization: str | None = Header(default=None)) -> None:
    if not API_TOKEN:
        raise HTTPException(status_code=status.HTTP_503_SERVICE_UNAVAILABLE, detail="Backend authentication is not configured.")
    expected = f"Bearer {API_TOKEN}"
    # compare_digest(str, str) only accepts ASCII. Compare UTF-8 bytes so
    # malformed non-ASCII credentials are rejected with 401 rather than 500.
    supplied = authorization.encode("utf-8") if authorization is not None else b""
    if not secrets.compare_digest(supplied, expected.encode("utf-8")):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid bearer token.")

@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok", "service": "cgpt-lite-api", "version": APP_VERSION}

def _provider_configured(prefix: str) -> bool:
    has_key = bool(os.environ.get(f"{prefix}_API_KEY", "").strip())
    has_model = bool(
        os.environ.get(f"{prefix}_MODEL", "").strip()
        or all(os.environ.get(f"{prefix}_MODEL_{tier}", "").strip() for tier in ("QUICK", "DEFAULT", "COMPLEX"))
    )
    return has_key and has_model


@app.get("/api/v1/providers", dependencies=[Depends(require_auth)])
def providers() -> dict[str, list[dict[str, str]]]:
    return {"providers": [
        {"id": "openai", "name": "OpenAI", "status": "adapter_pending"},
        {"id": "google", "name": "Google Gemini", "status": "adapter_pending"},
        {"id": "anthropic", "name": "Anthropic Claude", "status": "ready" if _provider_configured("ANTHROPIC") else "needs_server_configuration"},
        {"id": "xai", "name": "xAI Grok", "status": "adapter_pending"},
        {"id": "deepseek", "name": "DeepSeek", "status": "ready" if _provider_configured("DEEPSEEK") else "needs_server_configuration"},
        {"id": "zai", "name": "Z.AI GLM", "status": "ready" if _provider_configured("ZAI") else "needs_server_configuration"},
    ]}

@app.post("/api/v1/missions", response_model=Mission, status_code=201, dependencies=[Depends(require_auth)])
def create_mission(payload: MissionCreate) -> Mission:
    mission = Mission(id=str(uuid4()), title=payload.title.strip(), objective=payload.objective.strip(), status="queued", created_at=datetime.now(timezone.utc).isoformat())
    with closing(connect_db()) as conn:
        conn.execute("INSERT INTO missions (id, title, objective, status, created_at) VALUES (?, ?, ?, ?, ?)", (mission.id, mission.title, mission.objective, mission.status, mission.created_at))
        conn.commit()
    return mission

@app.get("/api/v1/missions", response_model=list[Mission], dependencies=[Depends(require_auth)])
def list_missions(
    limit: int = Query(default=DEFAULT_MISSION_PAGE_SIZE, ge=1, le=MAX_MISSION_PAGE_SIZE),
    offset: int = Query(default=0, ge=0, le=1_000_000),
) -> list[Mission]:
    """Return a bounded page; ordering is stable when timestamps are equal."""
    with closing(connect_db()) as conn:
        rows = conn.execute(
            "SELECT * FROM missions ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?",
            (limit, offset),
        ).fetchall()
    return [Mission(**dict(row)) for row in rows]


# Chat and workflow endpoints inherit the same fail-closed bearer authentication.
app.include_router(chat_router, dependencies=[Depends(require_auth)])
app.include_router(workflow_router, dependencies=[Depends(require_auth)])
