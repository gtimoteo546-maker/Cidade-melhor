"""
FastAPI dependency injection guards.
Centralizes all auth extraction and role enforcement here.
"""
from typing import Optional
from fastapi import Depends, Security
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from app.integrations.supabase.auth import AuthenticatedUser, get_user_from_token
from app.core.exceptions import UnauthorizedError, ForbiddenError

security = HTTPBearer(auto_error=False)


def get_current_user_optional(
    credentials: Optional[HTTPAuthorizationCredentials] = Security(security),
) -> Optional[AuthenticatedUser]:
    """Returns the current user if a valid JWT is provided, else None."""
    if not credentials:
        return None
    return get_user_from_token(credentials.credentials)


def get_current_user(
    user: Optional[AuthenticatedUser] = Depends(get_current_user_optional),
) -> AuthenticatedUser:
    """Requires an authenticated user. Raises 401 if not authenticated."""
    if not user:
        raise UnauthorizedError()
    return user


def require_operator(
    user: AuthenticatedUser = Depends(get_current_user),
) -> AuthenticatedUser:
    """Requires operator or admin role."""
    if not user.is_operator():
        raise ForbiddenError("Acesso restrito a operadores e administradores")
    return user


def require_admin(
    user: AuthenticatedUser = Depends(get_current_user),
) -> AuthenticatedUser:
    """Requires admin role."""
    if not user.is_admin():
        raise ForbiddenError("Acesso restrito a administradores")
    return user
