"""Durable, provider-neutral workflow state and dependency management.

This module deliberately does not pretend to execute AI agents. It persists a
validated task graph and exposes safe state transitions for future executors.
"""
from __future__ import annotations

import json
import os
import sqlite3
from contextlib import closing
from datetime import datetime, timezone
from pathlib import Path
from typing import Literal
from uuid import uuid4

from fastapi import APIRouter, HTTPException, status
from pydantic import BaseModel, Field, field_validator, model_validator

router = APIRouter(prefix="/api/v1/workflows", tags=["workflows"])

WorkflowStatus = Literal["queued", "running", "paused", "completed", "failed"]
StepStatus = Literal["queued", "running", "completed", "failed", "blocked"]


def now() -> str:
    return datetime.now(timezone.utc).isoformat()


def connect() -> sqlite3.Connection:
    db_path = Path(os.environ.get("CGPT_LITE_DB", "./cgpt_lite.db"))
    db_path.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(db_path, timeout=10)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


def init_workflow_db() -> None:
    with closing(connect()) as conn:
        conn.executescript("""
        CREATE TABLE IF NOT EXISTS workflows (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            objective TEXT NOT NULL,
            status TEXT NOT NULL CHECK(status IN ('queued','running','paused','completed','failed')),
            created_at TEXT NOT NULL,
            updated_at TEXT NOT NULL
        );
        CREATE TABLE IF NOT EXISTS workflow_steps (
            id TEXT NOT NULL,
            workflow_id TEXT NOT NULL REFERENCES workflows(id) ON DELETE CASCADE,
            name TEXT NOT NULL,
            description TEXT NOT NULL,
            dependencies_json TEXT NOT NULL,
            status TEXT NOT NULL CHECK(status IN ('queued','running','completed','failed','blocked')),
            result TEXT,
            error TEXT,
            created_at TEXT NOT NULL,
            updated_at TEXT NOT NULL,
            PRIMARY KEY (workflow_id, id)
        );
        CREATE INDEX IF NOT EXISTS idx_workflow_steps_workflow
            ON workflow_steps(workflow_id, created_at, id);
        """)
        conn.commit()


class StepCreate(BaseModel):
    id: str = Field(pattern=r"^[a-zA-Z0-9_-]{1,64}$")
    name: str = Field(min_length=1, max_length=120)
    description: str = Field(default="", max_length=3000)
    depends_on: list[str] = Field(default_factory=list, max_length=30)

    @field_validator("name", "description", mode="before")
    @classmethod
    def strip_text(cls, value: object) -> object:
        return value.strip() if isinstance(value, str) else value


class WorkflowCreate(BaseModel):
    title: str = Field(min_length=1, max_length=160)
    objective: str = Field(min_length=1, max_length=5000)
    steps: list[StepCreate] = Field(min_length=1, max_length=50)

    @field_validator("title", "objective", mode="before")
    @classmethod
    def strip_text(cls, value: object) -> object:
        return value.strip() if isinstance(value, str) else value

    @model_validator(mode="after")
    def validate_graph(self) -> "WorkflowCreate":
        ids = [step.id for step in self.steps]
        if len(ids) != len(set(ids)):
            raise ValueError("Step IDs must be unique.")
        known = set(ids)
        for step in self.steps:
            if step.id in step.depends_on:
                raise ValueError(f"Step {step.id} cannot depend on itself.")
            if len(step.depends_on) != len(set(step.depends_on)):
                raise ValueError(f"Step {step.id} has duplicate dependencies.")
            missing = set(step.depends_on) - known
            if missing:
                raise ValueError(f"Step {step.id} has unknown dependencies: {sorted(missing)}")
        # Kahn's algorithm rejects cycles before anything is persisted.
        pending = {step.id: set(step.depends_on) for step in self.steps}
        ready = [key for key, deps in pending.items() if not deps]
        visited: set[str] = set()
        while ready:
            current = ready.pop()
            if current in visited:
                continue
            visited.add(current)
            for key, deps in pending.items():
                if current in deps:
                    deps.remove(current)
                    if not deps:
                        ready.append(key)
        if len(visited) != len(pending):
            raise ValueError("Workflow dependencies contain a cycle.")
        return self


class StepView(BaseModel):
    id: str
    name: str
    description: str
    depends_on: list[str]
    status: StepStatus
    result: str | None
    error: str | None


class WorkflowView(BaseModel):
    id: str
    title: str
    objective: str
    status: WorkflowStatus
    created_at: str
    updated_at: str
    steps: list[StepView]


def _workflow(conn: sqlite3.Connection, workflow_id: str) -> WorkflowView:
    row = conn.execute("SELECT * FROM workflows WHERE id = ?", (workflow_id,)).fetchone()
    if row is None:
        raise HTTPException(status_code=404, detail="Workflow not found.")
    steps = conn.execute(
        "SELECT * FROM workflow_steps WHERE workflow_id = ? ORDER BY created_at, rowid",
        (workflow_id,),
    ).fetchall()
    return WorkflowView(
        **dict(row),
        steps=[
            StepView(
                id=s["id"], name=s["name"], description=s["description"],
                depends_on=json.loads(s["dependencies_json"]), status=s["status"],
                result=s["result"], error=s["error"],
            )
            for s in steps
        ],
    )


def _refresh_status(conn: sqlite3.Connection, workflow_id: str) -> None:
    states = [row["status"] for row in conn.execute(
        "SELECT status FROM workflow_steps WHERE workflow_id = ?", (workflow_id,)
    ).fetchall()]
    if states and all(value == "completed" for value in states):
        state = "completed"
    elif any(value == "failed" for value in states):
        state = "failed"
    elif any(value == "running" for value in states):
        state = "running"
    elif any(value == "completed" for value in states):
        state = "running"
    else:
        state = "queued"
    conn.execute("UPDATE workflows SET status = ?, updated_at = ? WHERE id = ?", (state, now(), workflow_id))


@router.post("", response_model=WorkflowView, status_code=status.HTTP_201_CREATED)
def create_workflow(payload: WorkflowCreate) -> WorkflowView:
    workflow_id = str(uuid4())
    timestamp = now()
    with closing(connect()) as conn:
        try:
            conn.execute("BEGIN IMMEDIATE")
            conn.execute(
                "INSERT INTO workflows VALUES (?, ?, ?, 'queued', ?, ?)",
                (workflow_id, payload.title, payload.objective, timestamp, timestamp),
            )
            for step in payload.steps:
                conn.execute(
                    """INSERT INTO workflow_steps
                    (id, workflow_id, name, description, dependencies_json, status, result, error, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, 'queued', NULL, NULL, ?, ?)""",
                    (step.id, workflow_id, step.name, step.description,
                     json.dumps(step.depends_on), timestamp, timestamp),
                )
            conn.commit()
        except Exception:
            conn.rollback()
            raise
        return _workflow(conn, workflow_id)


@router.get("/{workflow_id}", response_model=WorkflowView)
def get_workflow(workflow_id: str) -> WorkflowView:
    with closing(connect()) as conn:
        return _workflow(conn, workflow_id)


@router.post("/{workflow_id}/steps/{step_id}/start", response_model=WorkflowView)
def start_step(workflow_id: str, step_id: str) -> WorkflowView:
    with closing(connect()) as conn:
        conn.execute("BEGIN IMMEDIATE")
        row = conn.execute(
            "SELECT * FROM workflow_steps WHERE workflow_id = ? AND id = ?", (workflow_id, step_id)
        ).fetchone()
        if row is None:
            raise HTTPException(status_code=404, detail="Workflow step not found.")
        if row["status"] != "queued":
            raise HTTPException(status_code=409, detail=f"Step is {row['status']}; only queued steps can start.")
        deps = json.loads(row["dependencies_json"])
        if deps:
            marks = ",".join("?" for _ in deps)
            completed = conn.execute(
                f"SELECT COUNT(*) FROM workflow_steps WHERE workflow_id = ? AND id IN ({marks}) AND status = 'completed'",
                (workflow_id, *deps),
            ).fetchone()[0]
            if completed != len(deps):
                raise HTTPException(status_code=409, detail="Step dependencies are not all completed.")
        timestamp = now()
        conn.execute("UPDATE workflow_steps SET status='running', updated_at=? WHERE workflow_id=? AND id=?",
                     (timestamp, workflow_id, step_id))
        _refresh_status(conn, workflow_id)
        conn.commit()
        return _workflow(conn, workflow_id)


@router.post("/{workflow_id}/steps/{step_id}/complete", response_model=WorkflowView)
def complete_step(workflow_id: str, step_id: str, result: str = "") -> WorkflowView:
    if len(result) > 10000:
        raise HTTPException(status_code=422, detail="Step result exceeds 10000 characters.")
    with closing(connect()) as conn:
        conn.execute("BEGIN IMMEDIATE")
        row = conn.execute(
            "SELECT status FROM workflow_steps WHERE workflow_id=? AND id=?", (workflow_id, step_id)
        ).fetchone()
        if row is None:
            raise HTTPException(status_code=404, detail="Workflow step not found.")
        if row["status"] != "running":
            raise HTTPException(status_code=409, detail="Only a running step can be completed.")
        conn.execute(
            "UPDATE workflow_steps SET status='completed', result=?, error=NULL, updated_at=? WHERE workflow_id=? AND id=?",
            (result, now(), workflow_id, step_id),
        )
        _refresh_status(conn, workflow_id)
        conn.commit()
        return _workflow(conn, workflow_id)


@router.post("/{workflow_id}/steps/{step_id}/fail", response_model=WorkflowView)
def fail_step(workflow_id: str, step_id: str, error: str) -> WorkflowView:
    if not error.strip() or len(error) > 3000:
        raise HTTPException(status_code=422, detail="A non-empty error up to 3000 characters is required.")
    with closing(connect()) as conn:
        conn.execute("BEGIN IMMEDIATE")
        row = conn.execute(
            "SELECT status FROM workflow_steps WHERE workflow_id=? AND id=?", (workflow_id, step_id)
        ).fetchone()
        if row is None:
            raise HTTPException(status_code=404, detail="Workflow step not found.")
        if row["status"] != "running":
            raise HTTPException(status_code=409, detail="Only a running step can fail.")
        conn.execute(
            "UPDATE workflow_steps SET status='failed', error=?, updated_at=? WHERE workflow_id=? AND id=?",
            (error.strip(), now(), workflow_id, step_id),
        )
        _refresh_status(conn, workflow_id)
        conn.commit()
        return _workflow(conn, workflow_id)


@router.post("/{workflow_id}/steps/{step_id}/retry", response_model=WorkflowView)
def retry_step(workflow_id: str, step_id: str) -> WorkflowView:
    with closing(connect()) as conn:
        conn.execute("BEGIN IMMEDIATE")
        row = conn.execute(
            "SELECT status FROM workflow_steps WHERE workflow_id=? AND id=?", (workflow_id, step_id)
        ).fetchone()
        if row is None:
            raise HTTPException(status_code=404, detail="Workflow step not found.")
        if row["status"] != "failed":
            raise HTTPException(status_code=409, detail="Only a failed step can be retried.")
        conn.execute(
            "UPDATE workflow_steps SET status='queued', error=NULL, result=NULL, updated_at=? WHERE workflow_id=? AND id=?",
            (now(), workflow_id, step_id),
        )
        _refresh_status(conn, workflow_id)
        conn.commit()
        return _workflow(conn, workflow_id)
