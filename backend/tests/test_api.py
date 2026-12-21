import importlib

import pytest
from fastapi import HTTPException
from fastapi.testclient import TestClient


def make_client(tmp_path, monkeypatch):
    monkeypatch.setenv("CGPT_LITE_API_TOKEN", "test-token")
    monkeypatch.setenv("CGPT_LITE_DB", str(tmp_path / "test.db"))
    import cgpt_api.main as api
    importlib.reload(api)
    api.init_db()
    api.init_workflow_db()
    return TestClient(api.app)


def test_health_is_public(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_providers_requires_bearer_token(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    assert client.get("/api/v1/providers").status_code == 401
    response = client.get("/api/v1/providers", headers={"Authorization": "Bearer test-token"})
    assert response.status_code == 200
    provider_list = response.json()["providers"]
    assert [provider["id"] for provider in provider_list] == [
        "openai", "google", "anthropic", "xai", "deepseek", "zai"
    ]


def test_mission_create_and_list(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    created = client.post("/api/v1/missions", headers=headers, json={"title": "Source review", "objective": "Compare primary sources."})
    assert created.status_code == 201
    mission = created.json()
    assert mission["status"] == "queued"
    listed = client.get("/api/v1/missions", headers=headers)
    assert listed.status_code == 200
    assert listed.json()[0]["id"] == mission["id"]


def test_mission_rejects_whitespace_only_fields(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    response = client.post("/api/v1/missions", headers=headers, json={"title": "   ", "objective": "A valid objective"})
    assert response.status_code == 422
    response = client.post("/api/v1/missions", headers=headers, json={"title": "A valid title", "objective": "   "})
    assert response.status_code == 422


def test_mission_list_is_paginated_and_stably_ordered(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    ids = []
    for index in range(5):
        response = client.post(
            "/api/v1/missions",
            headers=headers,
            json={"title": f"Mission {index}", "objective": f"Objective {index}"},
        )
        assert response.status_code == 201
        ids.append(response.json()["id"])

    first_page = client.get("/api/v1/missions?limit=2", headers=headers)
    second_page = client.get("/api/v1/missions?limit=2&offset=2", headers=headers)
    final_page = client.get("/api/v1/missions?limit=2&offset=4", headers=headers)

    assert first_page.status_code == second_page.status_code == final_page.status_code == 200
    first_ids = [item["id"] for item in first_page.json()]
    second_ids = [item["id"] for item in second_page.json()]
    final_ids = [item["id"] for item in final_page.json()]
    assert len(first_ids) == len(second_ids) == 2
    assert len(final_ids) == 1
    assert len(set(first_ids + second_ids + final_ids)) == 5


def test_mission_list_rejects_unbounded_page_sizes(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    assert client.get("/api/v1/missions?limit=0", headers=headers).status_code == 422
    assert client.get("/api/v1/missions?limit=101", headers=headers).status_code == 422
    assert client.get("/api/v1/missions?offset=-1", headers=headers).status_code == 422



def test_non_ascii_authorization_is_rejected_cleanly(tmp_path, monkeypatch):
    make_client(tmp_path, monkeypatch)
    import cgpt_api.main as api

    with pytest.raises(HTTPException) as error:
        api.require_auth("Bearer café")

    assert error.value.status_code == 401


def test_missing_api_token_fails_closed(tmp_path, monkeypatch):
    make_client(tmp_path, monkeypatch)
    import cgpt_api.main as api

    original_token = api.API_TOKEN
    api.API_TOKEN = ""
    try:
        with pytest.raises(HTTPException) as error:
            api.require_auth("Bearer test-token")
        assert error.value.status_code == 503
    finally:
        api.API_TOKEN = original_token



def test_workflow_create_and_dependency_gated_execution(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    created = client.post(
        "/api/v1/workflows",
        headers=headers,
        json={
            "title": "Prepare a verified report",
            "objective": "Research, verify, then write.",
            "steps": [
                {"id": "research", "name": "Research sources"},
                {"id": "verify", "name": "Verify evidence", "depends_on": ["research"]},
                {"id": "write", "name": "Write report", "depends_on": ["verify"]},
            ],
        },
    )
    assert created.status_code == 201
    workflow = created.json()
    workflow_id = workflow["id"]
    assert workflow["status"] == "queued"
    assert len(workflow["steps"]) == 3

    blocked = client.post(
        f"/api/v1/workflows/{workflow_id}/steps/verify/start", headers=headers
    )
    assert blocked.status_code == 409

    started = client.post(
        f"/api/v1/workflows/{workflow_id}/steps/research/start", headers=headers
    )
    assert started.status_code == 200
    completed = client.post(
        f"/api/v1/workflows/{workflow_id}/steps/research/complete",
        headers=headers,
        params={"result": "Collected three primary sources."},
    )
    assert completed.status_code == 200
    assert completed.json()["steps"][0]["status"] == "completed"

    assert client.post(
        f"/api/v1/workflows/{workflow_id}/steps/verify/start", headers=headers
    ).status_code == 200
    assert client.post(
        f"/api/v1/workflows/{workflow_id}/steps/verify/complete",
        headers=headers,
        params={"result": "Claims checked."},
    ).status_code == 200
    assert client.post(
        f"/api/v1/workflows/{workflow_id}/steps/write/start", headers=headers
    ).status_code == 200
    finished = client.post(
        f"/api/v1/workflows/{workflow_id}/steps/write/complete",
        headers=headers,
        params={"result": "Report ready."},
    )
    assert finished.status_code == 200
    assert finished.json()["status"] == "completed"


def test_workflow_rejects_cycles_and_unknown_dependencies(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    cyclic = client.post(
        "/api/v1/workflows",
        headers=headers,
        json={
            "title": "Cycle",
            "objective": "Must be rejected",
            "steps": [
                {"id": "a", "name": "A", "depends_on": ["b"]},
                {"id": "b", "name": "B", "depends_on": ["a"]},
            ],
        },
    )
    assert cyclic.status_code == 422

    unknown = client.post(
        "/api/v1/workflows",
        headers=headers,
        json={
            "title": "Unknown dependency",
            "objective": "Must be rejected",
            "steps": [{"id": "a", "name": "A", "depends_on": ["missing"]}],
        },
    )
    assert unknown.status_code == 422


def test_workflow_retry_and_authentication(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    payload = {
        "title": "Recover a failed task",
        "objective": "Retry after failure.",
        "steps": [{"id": "task", "name": "Run task"}],
    }
    assert client.post("/api/v1/workflows", json=payload).status_code == 401
    headers = {"Authorization": "Bearer test-token"}
    created = client.post("/api/v1/workflows", headers=headers, json=payload)
    workflow_id = created.json()["id"]
    assert client.post(
        f"/api/v1/workflows/{workflow_id}/steps/task/start", headers=headers
    ).status_code == 200
    failed = client.post(
        f"/api/v1/workflows/{workflow_id}/steps/task/fail",
        headers=headers,
        params={"error": "Provider timeout"},
    )
    assert failed.status_code == 200
    assert failed.json()["status"] == "failed"
    retried = client.post(
        f"/api/v1/workflows/{workflow_id}/steps/task/retry", headers=headers
    )
    assert retried.status_code == 200
    assert retried.json()["status"] == "queued"
    assert retried.json()["steps"][0]["error"] is None


def test_step_ids_are_scoped_to_each_workflow(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    payload = {
        "title": "Reusable step IDs",
        "objective": "Step identifiers are workflow-local.",
        "steps": [{"id": "research", "name": "Research"}],
    }

    first = client.post("/api/v1/workflows", headers=headers, json=payload)
    second = client.post("/api/v1/workflows", headers=headers, json=payload)

    assert first.status_code == 201
    assert second.status_code == 201
    assert first.json()["id"] != second.json()["id"]
    assert first.json()["steps"][0]["id"] == second.json()["steps"][0]["id"] == "research"

    first_started = client.post(
        f"/api/v1/workflows/{first.json()['id']}/steps/research/start", headers=headers
    )
    second_state = client.get(
        f"/api/v1/workflows/{second.json()['id']}", headers=headers
    )
    assert first_started.status_code == 200
    assert first_started.json()["steps"][0]["status"] == "running"
    assert second_state.status_code == 200
    assert second_state.json()["steps"][0]["status"] == "queued"

def test_workflow_rejects_invalid_transitions_and_missing_resources(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    payload = {
        "title": "Transition guards",
        "objective": "Reject invalid state changes.",
        "steps": [{"id": "task", "name": "Run task"}],
    }
    created = client.post("/api/v1/workflows", headers=headers, json=payload)
    assert created.status_code == 201
    workflow_id = created.json()["id"]

    assert client.get("/api/v1/workflows/missing", headers=headers).status_code == 404
    assert client.post(
        f"/api/v1/workflows/{workflow_id}/steps/missing/start", headers=headers
    ).status_code == 404

    step_url = f"/api/v1/workflows/{workflow_id}/steps/task"
    assert client.post(f"{step_url}/complete", headers=headers).status_code == 409
    assert client.post(
        f"{step_url}/fail", headers=headers, params={"error": "not running"}
    ).status_code == 409
    assert client.post(f"{step_url}/retry", headers=headers).status_code == 409

    started = client.post(f"{step_url}/start", headers=headers)
    assert started.status_code == 200
    assert client.post(f"{step_url}/start", headers=headers).status_code == 409

    completed = client.post(f"{step_url}/complete", headers=headers)
    assert completed.status_code == 200
    assert completed.json()["status"] == "completed"
    assert client.post(
        f"{step_url}/fail", headers=headers, params={"error": "already completed"}
    ).status_code == 409
    assert client.post(f"{step_url}/retry", headers=headers).status_code == 409


def test_workflow_state_survives_api_module_reinitialization(tmp_path, monkeypatch):
    client = make_client(tmp_path, monkeypatch)
    headers = {"Authorization": "Bearer test-token"}
    created = client.post(
        "/api/v1/workflows",
        headers=headers,
        json={
            "title": "Persisted workflow",
            "objective": "Read state after API reinitialization.",
            "steps": [{"id": "persist", "name": "Persist this state"}],
        },
    )
    assert created.status_code == 201
    workflow_id = created.json()["id"]

    import cgpt_api.main as api
    importlib.reload(api)
    api.init_db()
    api.init_workflow_db()
    restarted_client = TestClient(api.app)

    restored = restarted_client.get(
        f"/api/v1/workflows/{workflow_id}", headers=headers
    )
    assert restored.status_code == 200
    assert restored.json()["id"] == workflow_id
    assert restored.json()["steps"][0]["id"] == "persist"
    assert restored.json()["steps"][0]["status"] == "queued"
