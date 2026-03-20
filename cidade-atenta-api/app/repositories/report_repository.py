"""
Report repository — all database access for reports and report_images.
"""
from typing import Optional
from app.integrations.supabase.client import get_supabase_admin
from app.core.exceptions import NotFoundError, ForbiddenError


class ReportRepository:

    def __init__(self):
        self.db = get_supabase_admin()

    def create(self, data: dict) -> dict:
        result = self.db.table("reports").insert(data).execute()
        return result.data[0]

    def get_by_id(self, report_id: str) -> dict:
        result = (
            self.db.table("reports")
            .select("*, categories(name)")
            .eq("id", report_id)
            .single()
            .execute()
        )
        if not result.data:
            raise NotFoundError("Ocorrência", report_id)
        return result.data

    def get_by_id_and_user(self, report_id: str, user_id: str) -> dict:
        report = self.get_by_id(report_id)
        if report.get("user_id") != user_id and not report.get("anonymous"):
            raise ForbiddenError("Você não tem acesso a esta ocorrência")
        return report

    def list_by_user(self, user_id: str) -> list[dict]:
        result = (
            self.db.table("reports")
            .select("*, categories(name)")
            .eq("user_id", user_id)
            .order("created_at", desc=True)
            .execute()
        )
        return result.data or []

    def list_public_map(self) -> list[dict]:
        """Returns minimal data for the public map — no user info exposed."""
        result = (
            self.db.table("reports")
            .select("id, status, latitude, longitude, created_at, categories(name)")
            .neq("status", "submitted")   # Don't show unconfirmed reports on map
            .order("created_at", desc=True)
            .limit(500)
            .execute()
        )
        return result.data or []

    def list_all_admin(
        self,
        status: Optional[str] = None,
        category_id: Optional[str] = None,
        limit: int = 50,
        offset: int = 0,
    ) -> list[dict]:
        query = self.db.table("reports").select("*, categories(name)")
        if status:
            query = query.eq("status", status)
        if category_id:
            query = query.eq("category_id", category_id)
        result = query.order("created_at", desc=True).range(offset, offset + limit - 1).execute()
        return result.data or []

    def update_status(self, report_id: str, status: str) -> dict:
        result = (
            self.db.table("reports")
            .update({"status": status})
            .eq("id", report_id)
            .execute()
        )
        return result.data[0] if result.data else {}

    def get_images(self, report_id: str) -> list[dict]:
        result = (
            self.db.table("report_images")
            .select("image_type, file_url")
            .eq("report_id", report_id)
            .execute()
        )
        return result.data or []

    def add_image(self, report_id: str, image_type: str, file_url: str, storage_path: str) -> dict:
        data = {
            "report_id": report_id,
            "image_type": image_type,
            "file_url": file_url,
            "storage_path": storage_path,
        }
        result = self.db.table("report_images").insert(data).execute()
        return result.data[0] if result.data else data

    def assign_operator(self, report_id: str, operator_id: str) -> dict:
        data = {"report_id": report_id, "operator_id": operator_id}
        result = self.db.table("operator_assignments").upsert(data, on_conflict="report_id,operator_id").execute()
        return result.data[0] if result.data else data

    def get_metrics(self) -> dict:
        """Fetch overview metrics aggregated by status and category."""
        # Total
        total_res = self.db.table("reports").select("id", count="exact").execute()
        total = total_res.count or 0

        # By status
        statuses = ["submitted", "received", "in_analysis", "in_progress", "resolved"]
        by_status = {}
        for s in statuses:
            res = self.db.table("reports").select("id", count="exact").eq("status", s).execute()
            by_status[s] = res.count or 0

        # By category
        cats_res = self.db.table("reports").select("category_id, categories(name)", count="exact").execute()
        category_counts: dict[str, int] = {}
        for row in (cats_res.data or []):
            cat_name = row.get("categories", {}).get("name", "Desconhecida") if row.get("categories") else "Desconhecida"
            category_counts[cat_name] = category_counts.get(cat_name, 0) + 1

        return {
            "total": total,
            "by_status": by_status,
            "by_category": category_counts,
            "total_resolved": by_status.get("resolved", 0),
            "total_pending": total - by_status.get("resolved", 0),
        }
