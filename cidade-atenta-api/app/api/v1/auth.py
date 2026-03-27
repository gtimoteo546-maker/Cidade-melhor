"""
Auth endpoints.

Routes:
  POST /api/v1/auth/login    -- email+password login
  POST /api/v1/auth/register -- create account
  GET  /api/v1/auth/me       -- current user profile
"""
from fastapi import APIRouter, Depends, HTTPException, status
from app.schemas.auth import LoginRequest, RegisterRequest, TokenResponse, UserProfile
from app.integrations.supabase.client import get_admin_client
from app.api.dependencies import get_current_user
from app.integrations.supabase.auth import AuthenticatedUser

router = APIRouter(prefix="/auth", tags=["Autenticação"])


@router.post("/login", response_model=TokenResponse)
async def login(payload: LoginRequest):
    """
    Autentica um usuário via email e senha usando Supabase Auth.
    """
    client = get_admin_client()
    try:
        response = client.auth.sign_in_with_password(
            {"email": payload.email, "password": payload.password}
        )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Credenciais inválidas. Verifique seu email e senha."
        )

    session = response.session
    supabase_user = response.user
    if not session or not supabase_user:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Falha na autenticação.")

    # Fetch extended profile from user metadata
    metadata = supabase_user.user_metadata or {}
    
    # Count reports for this user
    reports_resp = client.table("reports").select("id, status").eq("user_id", str(supabase_user.id)).execute()
    reports = reports_resp.data or []
    resolved = [r for r in reports if r.get("status") == "resolved"]

    user_profile = UserProfile(
        id=str(supabase_user.id),
        name=metadata.get("name", supabase_user.email.split("@")[0]),
        email=supabase_user.email,
        avatar_url=metadata.get("avatar_url"),
        verified=metadata.get("verified", False),
        member_since=str(supabase_user.created_at)[:10] if supabase_user.created_at else None,
        total_reports=len(reports),
        resolved_reports=len(resolved),
        impact_score=len(resolved) * 2 + len(reports),
    )

    return TokenResponse(
        access_token=session.access_token,
        token_type="bearer",
        user=user_profile,
    )


@router.post("/register", response_model=TokenResponse, status_code=201)
async def register(payload: RegisterRequest):
    """
    Registra um novo usuário via Supabase Auth.
    """
    client = get_admin_client()
    try:
        response = client.auth.sign_up(
            {
                "email": payload.email,
                "password": payload.password,
                "options": {"data": {"name": payload.name}},
            }
        )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"Erro ao criar conta: {str(e)}"
        )

    session = response.session
    supabase_user = response.user
    if not supabase_user:
        raise HTTPException(status_code=400, detail="Falha ao criar usuário.")

    user_profile = UserProfile(
        id=str(supabase_user.id),
        name=payload.name,
        email=payload.email,
        total_reports=0,
        resolved_reports=0,
        impact_score=0,
    )

    return TokenResponse(
        access_token=session.access_token if session else "",
        token_type="bearer",
        user=user_profile,
    )


@router.post("/logout")
async def logout(user: AuthenticatedUser = Depends(get_current_user)):
    """Invalida o token de sessão atual."""
    client = get_admin_client()
    try:
        client.auth.sign_out()
    except Exception:
        pass
    return {"message": "Sessão encerrada com sucesso."}
