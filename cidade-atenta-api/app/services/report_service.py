"""
ReportService — orchestrates all business logic for reports.
Protocol generation, status transition validation, image linking.
"""
from typing import Optional
from fastapi import UploadFile
from app.schemas.report import ReportCreate
from app.repositories.report_repository import ReportRepository
from app.repositories.category_repository import CategoryRepository
from app.repositories.status_history_repository import StatusHistoryRepository
from app.integrations.supabase.storage import upload_report_image, upload_resolution_image
from app.core.exceptions import NotFoundError, InvalidStatusTransitionError, ValidationError
from app.utils.protocol import generate_protocol
import time

# Valid transitions: key → allowed next statuses
VALID_TRANSITIONS: dict[str, list[str]] = {
    "submitted":   ["received"],
    "received":    ["in_analysis"],
    "in_analysis": ["in_progress"],
    "in_progress": ["resolved"],
    "resolved":    [],
}


def _build_report_response(raw: dict, report_repo: ReportRepository, history_repo: StatusHistoryRepository) -> dict:
    """Assembles the full ReportResponse dict from DB raw data."""
    report_id = raw["id"]
    images = report_repo.get_images(report_id)
    history = history_repo.list_for_report(report_id)

    cat_name = ""
    if raw.get("categories"):
        cat_name = raw["categories"].get("name", "") if isinstance(raw["categories"], dict) else ""

    return {
        "id": report_id,
        "protocol": raw["protocol"],
        "category_id": raw["category_id"],
        "category_name": cat_name,
        "description": raw.get("description", ""),
        "status": raw["status"],
        "latitude": raw["latitude"],
        "longitude": raw["longitude"],
        "address": raw.get("address"),
        "anonymous": raw.get("anonymous", False),
        "created_at": raw["created_at"],
        "updated_at": raw["updated_at"],
        "image_urls": [img["file_url"] for img in images if img["image_type"] == "report"],
        "resolution_image_urls": [img["file_url"] for img in images if img["image_type"] == "resolution"],
        "status_history": [{
            "status": h["status"],
            "label": h["label"],
            "changed_at": h["changed_at"],
            "note": h.get("note"),
        } for h in history],
    }


class ReportService:

    def __init__(self):
        self.report_repo = ReportRepository()
        self.category_repo = CategoryRepository()
        self.history_repo = StatusHistoryRepository()

    async def create_report(
        self,
        payload: ReportCreate,
        images: list[UploadFile],
        user_id: Optional[str],
    ) -> dict:
        # Validate category exists
        self.category_repo.get_by_id(payload.category_id)

        protocol = generate_protocol()
        data = {
            "protocol": protocol,
            "user_id": user_id if not payload.anonymous else None,
            "category_id": payload.category_id,
            "description": payload.description,
            "status": "submitted",
            "latitude": payload.latitude,
            "longitude": payload.longitude,
            "address": payload.address,
            "anonymous": payload.anonymous,
        }

        report = self.report_repo.create(data)
        report_id = report["id"]

        # Upload images
        for img_file in images:
            url, path = await upload_report_image(img_file, report_id)
            self.report_repo.add_image(report_id, "report", url, path)

        # Record initial status in history
        self.history_repo.add_entry(report_id, "submitted", user_id, "Ocorrência registrada pelo cidadão")

        # Reload with all relations
        full_report = self.report_repo.get_by_id(report_id)
        return _build_report_response(full_report, self.report_repo, self.history_repo)

    def get_report(self, report_id: str, user_id: Optional[str] = None, is_operator: bool = False) -> dict:
        if is_operator:
            raw = self.report_repo.get_by_id(report_id)
        elif user_id:
            raw = self.report_repo.get_by_id_and_user(report_id, user_id)
        else:
            raw = self.report_repo.get_by_id(report_id)
        return _build_report_response(raw, self.report_repo, self.history_repo)

    def get_my_reports(self, user_id: str) -> list[dict]:
        rows = self.report_repo.list_by_user(user_id)
        return [_build_report_response(r, self.report_repo, self.history_repo) for r in rows]

    def get_public_map(self) -> list[dict]:
        """Fetch all reports for public map pins."""
        res = self.report_repo.db.table("reports").select("*, categories(name), app_users(name)").execute()
        
        result = []
        for r in (res.data or []):
            cat_name = r.get("categories", {}).get("name", "Geral") if r.get("categories") else "Geral"
            author_name = r.get("app_users", {}).get("name", "Cidadão") if r.get("app_users") else None
            
            result.append({
                "id": r["id"],
                "category_name": cat_name,
                "author_name": author_name if not r.get("anonymous") else None,
                "status": r["status"],
                "latitude": r["latitude"],
                "longitude": r["longitude"],
                "description": r.get("description", ""),
                "image_urls": [img["file_url"] for img in self.report_repo.get_images(r["id"]) if img["image_type"] == "report"],
                "created_at": r["created_at"],
            })
        return result

    def get_history(self, report_id: str) -> list[dict]:
        # Verify report exists
        self.report_repo.get_by_id(report_id)
        return self.history_repo.list_for_report(report_id)

    def update_status(self, report_id: str, new_status: str, operator_id: str, note: Optional[str]) -> dict:
        raw = self.report_repo.get_by_id(report_id)
        current = raw["status"]

        allowed = VALID_TRANSITIONS.get(current, [])
        if new_status not in allowed:
            raise InvalidStatusTransitionError(current, new_status)

        self.report_repo.update_status(report_id, new_status)
        self.history_repo.add_entry(report_id, new_status, operator_id, note)

        full_report = self.report_repo.get_by_id(report_id)
        return _build_report_response(full_report, self.report_repo, self.history_repo)

    async def add_resolution_image(self, report_id: str, file: UploadFile, operator_id: str) -> dict:
        # Confirm report exists
        self.report_repo.get_by_id(report_id)
        url, path = await upload_resolution_image(file, report_id)
        self.report_repo.add_image(report_id, "resolution", url, path)
        full = self.report_repo.get_by_id(report_id)
        return _build_report_response(full, self.report_repo, self.history_repo)

    def assign_operator(self, report_id: str, operator_id: str) -> dict:
        self.report_repo.get_by_id(report_id)
        return self.report_repo.assign_operator(report_id, operator_id)

    def get_admin_reports(
        self,
        status: Optional[str] = None,
        category_id: Optional[str] = None,
        limit: int = 50,
        offset: int = 0,
    ) -> list[dict]:
        rows = self.report_repo.list_all_admin(status, category_id, limit, offset)
        return [_build_report_response(r, self.report_repo, self.history_repo) for r in rows]

    def get_metrics(self) -> dict:
        return self.report_repo.get_metrics()
