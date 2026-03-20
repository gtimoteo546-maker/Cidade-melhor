"""
Category service — thin layer between routes and repository.
"""
from app.repositories.category_repository import CategoryRepository
from app.schemas.category import CategoryResponse


class CategoryService:

    def __init__(self):
        self.repo = CategoryRepository()

    def list_active(self) -> list[dict]:
        return self.repo.list_active()
