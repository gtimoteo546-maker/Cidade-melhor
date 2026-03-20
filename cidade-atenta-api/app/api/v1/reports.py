"""
Citizen-facing report endpoints.

Routes:
  POST   /api/v1/reports
  GET    /api/v1/reports/my
  GET    /api/v1/reports/public-map
  GET    /api/v1/reports/{id}
  GET    /api/v1/reports/{id}/history

Note: "my" and "public-map" must be declared BEFORE {id} to avoid route conflicts.
"""
from typing import Optional
from fastapi import APIRouter, Depends, Form, File, UploadFile, Query
from app.api.dependencies import get_current_user, get_current_user_optional
from app.integrations.supabase.auth import AuthenticatedUser
from app.schemas.report import ReportResponse, PublicMapReport
from app.schemas.status_history import StatusHistoryItem
from app.services.report_service import ReportService
import json

router = APIRouter(prefix="/reports", tags=["Ocorrências"])


@router.post("", response_model=ReportResponse, status_code=201)
async def create_report(
    category_id: str = Form(...),
    description: str = Form(""),
    latitude: float = Form(...),
    longitude: float = Form(...),
    address: Optional[str] = Form(None),
    anonymous: bool = Form(False),
    images: list[UploadFile] = File(default=[]),
    user: Optional[AuthenticatedUser] = Depends(get_current_user_optional),
):
    """
    Cria uma nova ocorrência. Aceita imagens via multipart/form-data.
    Não requer autenticação (denúncia anônima suportada).
    """
    from app.schemas.report import ReportCreate
    payload = ReportCreate(
        category_id=category_id,
        description=description,
        latitude=latitude,
        longitude=longitude,
        address=address,
        anonymous=anonymous,
    )
    service = ReportService()
    user_id = user.user_id if user and not anonymous else None
    return await service.create_report(payload, images, user_id)


@router.get("/my", response_model=list[ReportResponse])
def get_my_reports(user: AuthenticatedUser = Depends(get_current_user)):
    """Lista as ocorrências do usuário autenticado."""
    service = ReportService()
    return service.get_my_reports(user.user_id)


@router.get("/public-map", response_model=list[PublicMapReport])
def get_public_map():
    """Retorna dados mínimos para o mapa público. Sem dados pessoais de usuários."""
    service = ReportService()
    return service.get_public_map()


@router.get("/{report_id}", response_model=ReportResponse)
def get_report(
    report_id: str,
    user: Optional[AuthenticatedUser] = Depends(get_current_user_optional),
):
    """Retorna o detalhe de uma ocorrência. Acesso restrito ao dono ou operadores."""
    service = ReportService()
    return service.get_report(
        report_id=report_id,
        user_id=user.user_id if user else None,
        is_operator=user.is_operator() if user else False,
    )


@router.get("/{report_id}/history", response_model=list[StatusHistoryItem])
def get_report_history(report_id: str):
    """Retorna o histórico de status de uma ocorrência."""
    service = ReportService()
    return service.get_history(report_id)
