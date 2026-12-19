# Durable Workflow Engine

## Scope

The first backend workflow slice provides persistent workflow definitions and safe task-state transitions. It is provider-neutral: it does **not** claim to run an LLM, invoke external tools, or execute agents. A future executor can consume the persisted graph through a controlled adapter.

## API

All endpoints require the configured bearer token (`CGPT_LITE_API_TOKEN`).

- `POST /api/v1/workflows` — create a workflow with 1–50 steps.
- `GET /api/v1/workflows/{workflow_id}` — retrieve workflow and ordered step state.
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/start` — start a queued step after all dependencies complete.
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/complete?result=...` — complete a running step.
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/fail?error=...` — record a failure.
- `POST /api/v1/workflows/{workflow_id}/steps/{step_id}/retry` — reset a failed step to queued.

## Guarantees in this slice

- Workflow and step records are persisted in SQLite.
- Step IDs are unique within a workflow and may be reused by other workflows (database identity is the workflow/step pair).
- Unknown dependencies, self-dependencies, duplicate dependencies and cycles are rejected before persistence.
- State changes use SQLite write transactions.
- A step cannot start until all declared dependencies are completed.
- Only running steps can complete or fail; only failed steps can retry.
- Every endpoint inherits fail-closed API bearer authentication.

## Explicit limitations

- No LLM provider adapter or agent execution is connected yet.
- No worker queue, lease/heartbeat, scheduling, cancellation, pause/resume, tenant isolation or distributed locking is implemented.
- Results and errors are bounded text fields, not a versioned artifact store.
- The backend currently uses a single configured bearer token and is not ready for public multi-user exposure.
- Current CI is blocked by the repository's GitHub Actions billing/spending-limit issue; tests added in this branch have not yet been executed in CI.

## Next steps

1. Run backend tests in an environment with dependencies installed.
2. Add durable executor leases and idempotency before introducing background workers.
3. Add provider adapters behind explicit interfaces and timeouts.
4. Add user/tenant ownership before multi-user deployment.
5. Connect Android workflow creation, progress and result screens to these endpoints.
