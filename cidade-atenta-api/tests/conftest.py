"""
Pytest configuration and fixtures for Cidade Atenta API tests.
Uses the TestClient from FastAPI + mocked Supabase responses.
"""
import pytest
from fastapi.testclient import TestClient
from unittest.mock import MagicMock, patch
from app.main import app


@pytest.fixture(scope="module")
def client():
    with TestClient(app) as c:
        yield c


@pytest.fixture
def mock_supabase_admin():
    """Provides a mocked Supabase admin client for unit tests."""
    with patch("app.integrations.supabase.client.get_supabase_admin") as mock:
        admin = MagicMock()
        mock.return_value = admin
        yield admin


@pytest.fixture
def sample_category():
    return {
        "id": "cat-uuid-0001",
        "name": "Buraco na rua",
        "icon": "ic_hole",
        "active": True,
        "created_at": "2026-01-01T00:00:00Z",
    }


@pytest.fixture
def sample_report():
    return {
        "id": "rep-uuid-0001",
        "protocol": "CA-2026-000001",
        "category_id": "cat-uuid-0001",
        "category_name": "Buraco na rua",
        "description": "Enorme buraco na pista",
        "status": "submitted",
        "latitude": -10.9111,
        "longitude": -37.0717,
        "address": "Rua Teste, 100",
        "anonymous": False,
        "created_at": "2026-03-19T18:00:00Z",
        "updated_at": "2026-03-19T18:00:00Z",
        "image_urls": [],
        "resolution_image_urls": [],
        "status_history": [
            {"status": "submitted", "label": "Enviado", "changed_at": "2026-03-19T18:00:00Z", "note": None}
        ],
    }
