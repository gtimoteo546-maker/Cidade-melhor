"""
Tests for report-related endpoints and status transition validation.
"""
import pytest
from fastapi.testclient import TestClient
from unittest.mock import MagicMock, patch
from app.services.report_service import VALID_TRANSITIONS
from app.core.exceptions import InvalidStatusTransitionError


# ─── Unit Tests: Status Transitions ────────────────────────────

class TestStatusTransitions:

    def test_valid_transitions(self):
        """Each forward transition must be in the allowed list."""
        assert "received" in VALID_TRANSITIONS["submitted"]
        assert "in_analysis" in VALID_TRANSITIONS["received"]
        assert "in_progress" in VALID_TRANSITIONS["in_analysis"]
        assert "resolved" in VALID_TRANSITIONS["in_progress"]

    def test_cannot_skip_status(self):
        """Skipping a status (e.g., submitted → in_analysis) must fail."""
        assert "in_analysis" not in VALID_TRANSITIONS["submitted"]
        assert "resolved" not in VALID_TRANSITIONS["received"]

    def test_cannot_reverse_status(self):
        """Going backward must fail."""
        assert "submitted" not in VALID_TRANSITIONS["received"]
        assert "received" not in VALID_TRANSITIONS["in_analysis"]

    def test_resolved_has_no_transitions(self):
        """A resolved report cannot change status."""
        assert VALID_TRANSITIONS["resolved"] == []


# ─── Integration Tests: API Endpoints ──────────────────────────

@pytest.mark.usefixtures("client")
class TestCategoriesEndpoint:

    def test_get_categories_returns_list(self, client: TestClient, mock_supabase_admin, sample_category):
        # Setup mock
        table_mock = MagicMock()
        mock_supabase_admin.table.return_value = table_mock
        table_mock.select.return_value = table_mock
        table_mock.eq.return_value = table_mock
        table_mock.order.return_value = table_mock
        table_mock.execute.return_value = MagicMock(data=[sample_category])

        with patch("app.repositories.category_repository.get_supabase_admin", return_value=mock_supabase_admin):
            response = client.get("/api/v1/categories")

        assert response.status_code == 200
        data = response.json()
        assert isinstance(data, list)
        assert data[0]["name"] == "Buraco na rua"
        assert "icon" in data[0]


class TestPublicMapEndpoint:

    def test_public_map_does_not_expose_user_info(self, client: TestClient, mock_supabase_admin):
        """Ensure no user_id or personal info is leaked via the map endpoint."""
        map_row = {
            "id": "rep-uuid",
            "status": "received",
            "latitude": -10.9,
            "longitude": -37.0,
            "created_at": "2026-03-19T18:00:00Z",
            "categories": {"name": "Buraco na rua"},
        }
        table_mock = MagicMock()
        mock_supabase_admin.table.return_value = table_mock
        table_mock.select.return_value = table_mock
        table_mock.neq.return_value = table_mock
        table_mock.order.return_value = table_mock
        table_mock.limit.return_value = table_mock
        table_mock.execute.return_value = MagicMock(data=[map_row])

        with patch("app.repositories.report_repository.get_supabase_admin", return_value=mock_supabase_admin):
            response = client.get("/api/v1/reports/public-map")

        assert response.status_code == 200
        data = response.json()
        if data:
            item = data[0]
            assert "user_id" not in item
            assert "email" not in item
            assert "anonymous" not in item


class TestHealthEndpoint:
    def test_health_check(self, client: TestClient):
        response = client.get("/health")
        assert response.status_code == 200
        assert response.json()["status"] == "healthy"


class TestAdminRequiresAuth:
    def test_admin_reports_without_token_returns_401(self, client: TestClient):
        response = client.get("/api/v1/admin/reports")
        assert response.status_code == 401

    def test_patch_status_without_token_returns_401(self, client: TestClient):
        response = client.patch("/api/v1/admin/reports/any-id/status", json={"status": "received"})
        assert response.status_code == 401
