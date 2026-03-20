"""
Admin/Operator endpoints.

Routes:
  GET    /api/v1/admin/reports
  GET    /api/v1/admin/reports/{id}
  PATCH  /api/v1/admin/reports/{id}/status
  POST   /api/v1/admin/reports/{id}/resolution-images
  POST   /api/v1/admin/reports/{id}/assign
  GET    /api/v1/admin/metrics/overview
"""
from typing import Optional
from fastapi import APIRouter, Depends, File, UploadFile, Query
from app.api.dependencies import require_operator, require_admin
from app.integrations.supabase.auth import AuthenticatedUser
from app.schemas.report import ReportResponse, UpdateStatusRequest, AssignOperatorRequest
from app.services.report_service import ReportService

router = APIRouter(prefix="/admin", tags=["Admin / Operador"])


@router.get("/reports", response_model=list[ReportResponse])
def list_all_reports(
    status: Optional[str] = Query(None, description="Filtrar por status"),
    category_id: Optional[str] = Query(None, description="Filtrar por categoria"),
    limit: int = Query(50, ge=1, le=200),
    offset: int = Query(0, ge=0),
    operator: AuthenticatedUser = Depends(require_operator),
):
    """Lista todas as ocorrências (admin/operador). Suporta filtros por status e categoria."""
    service = ReportService()
    return service.get_admin_reports(status=status, category_id=category_id, limit=limit, offset=offset)


@router.get("/reports/{report_id}", response_model=ReportResponse)
def get_report_admin(
    report_id: str,
    operator: AuthenticatedUser = Depends(require_operator),
):
    """Retorna detalhe de uma ocorrência (admin/operador, sem restrição de dono)."""
    service = ReportService()
    return service.get_report(report_id=report_id, is_operator=True)


@router.patch("/reports/{report_id}/status", response_model=ReportResponse)
def update_status(
    report_id: str,
    body: UpdateStatusRequest,
    operator: AuthenticatedUser = Depends(require_operator),
):
    """
    Atualiza o status de uma ocorrência. Valida a transição.
    Transições válidas: submitted→received→in_analysis→in_progress→resolved
    """
    service = ReportService()
    return service.update_status(
        report_id=report_id,
        new_status=body.status,
        operator_id=operator.user_id,
        note=body.note,
    )


@router.post("/reports/{report_id}/resolution-images", response_model=ReportResponse)
async def upload_resolution_image(
    report_id: str,
    file: UploadFile = File(...),
    operator: AuthenticatedUser = Depends(require_operator),
):
    """Faz upload de uma foto de resolução para uma ocorrência."""
    service = ReportService()
    return await service.add_resolution_image(report_id, file, operator.user_id)


@router.post("/reports/{report_id}/assign", status_code=200)
def assign_operator(
    report_id: str,
    body: AssignOperatorRequest,
    admin: AuthenticatedUser = Depends(require_admin),
):
    """
    Atribui um operador a uma ocorrência.
    Apenas administradores podem fazer a atribuição.
    """
    service = ReportService()
    return service.assign_operator(report_id, body.operator_id)


@router.get("/metrics/overview")
def metrics_overview(admin: AuthenticatedUser = Depends(require_operator)):
    """
    Retorna métricas gerais do sistema:
    - total de ocorrências
    - total por status
    - total por categoria
    - total resolvido / pendente
    """
    service = ReportService()
    return service.get_metrics()
