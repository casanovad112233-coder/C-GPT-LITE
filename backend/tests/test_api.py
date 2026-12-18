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
    assert len(response.json()["providers"]) == 4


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


def test_non_ascii_authorization_is_rejected_cleanly(tmp_path, monkeypatch):
    make_client(tmp_path, monkeypatch)
    import cgpt_api.main as api

    with pytest.raises(HTTPException) as error:
        api.require_auth("Bearer café")

    assert error.value.status_code == 401
