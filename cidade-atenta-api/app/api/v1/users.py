"""
User profile endpoints.

Routes:
  GET /api/v1/users/me    -- current authenticated user profile
"""
from fastapi import APIRouter, Depends
from app.api.dependencies import get_current_user
from app.integrations.supabase.auth import AuthenticatedUser
from app.integrations.supabase.client import get_admin_client
from app.schemas.auth import UserProfile

router = APIRouter(prefix="/users", tags=["Usuários"])


@router.get("/me", response_model=UserProfile)
def get_my_profile(user: AuthenticatedUser = Depends(get_current_user)):
    """Retorna o perfil completo do usuário autenticado, incluindo estatísticas de reports."""
    client = get_admin_client()

    # Get user from Supabase auth admin
    admin_user = client.auth.admin.get_user_by_id(user.user_id)
    supabase_user = admin_user.user
    metadata = supabase_user.user_metadata or {}

    # Aggregate report stats
    reports_resp = client.table("reports").select("id, status").eq("user_id", user.user_id).execute()
    reports = reports_resp.data or []
    resolved = [r for r in reports if r.get("status") == "resolved"]

    return UserProfile(
        id=user.user_id,
        name=metadata.get("name", supabase_user.email.split("@")[0] if supabase_user.email else "Cidadão"),
        email=supabase_user.email or "",
        avatar_url=metadata.get("avatar_url"),
        verified=metadata.get("verified", len(reports) >= 3),
        member_since=str(supabase_user.created_at)[:10] if supabase_user.created_at else None,
        total_reports=len(reports),
        resolved_reports=len(resolved),
        impact_score=len(resolved) * 2 + len(reports),
    )
