"""
Category repository — all database access for categories.
Uses Supabase admin client (bypasses RLS for read operations).
"""
from app.integrations.supabase.client import get_supabase_admin
from app.core.exceptions import NotFoundError


class CategoryRepository:

    def __init__(self):
        self.db = get_supabase_admin()
        self.table = "categories"

    def list_active(self) -> list[dict]:
        result = self.db.table(self.table).select("*").eq("active", True).order("name").execute()
        return result.data or []

    def get_by_id(self, category_id: str) -> dict:
        result = self.db.table(self.table).select("*").eq("id", category_id).single().execute()
        if not result.data:
            raise NotFoundError("Categoria", category_id)
        return result.data
