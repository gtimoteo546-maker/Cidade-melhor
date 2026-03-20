"""
Status history repository — all DB access for report status history.
"""
from app.integrations.supabase.client import get_supabase_admin
from datetime import datetime, timezone


STATUS_LABELS = {
    "submitted":   "Enviado",
    "received":    "Recebido",
    "in_analysis": "Em análise",
    "in_progress": "Em andamento",
    "resolved":    "Resolvido",
}


class StatusHistoryRepository:

    def __init__(self):
        self.db = get_supabase_admin()
        self.table = "report_status_history"

    def list_for_report(self, report_id: str) -> list[dict]:
        result = (
            self.db.table(self.table)
            .select("status, label, changed_at, note")
            .eq("report_id", report_id)
            .order("changed_at")
            .execute()
        )
        return result.data or []

    def add_entry(
        self,
        report_id: str,
        status: str,
        changed_by: str | None = None,
        note: str | None = None,
    ) -> dict:
        entry = {
            "report_id": report_id,
            "status": status,
            "label": STATUS_LABELS.get(status, status),
            "note": note,
            "changed_by": changed_by,
            "changed_at": datetime.now(timezone.utc).isoformat(),
        }
        result = self.db.table(self.table).insert(entry).execute()
        return result.data[0] if result.data else entry
