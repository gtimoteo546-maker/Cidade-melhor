"""
GET /api/v1/categories
"""
from fastapi import APIRouter, Depends
from app.schemas.category import CategoryResponse
from app.services.category_service import CategoryService

router = APIRouter(prefix="/categories", tags=["Categorias"])


@router.get("", response_model=list[CategoryResponse])
def list_categories():
    """Lista todas as categorias de problemas urbanos ativas."""
    service = CategoryService()
    return service.list_active()
