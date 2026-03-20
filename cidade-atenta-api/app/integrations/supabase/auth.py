"""
Supabase Auth integration: JWT validation and user extraction.
All auth logic is centralized here — never inline jwt decode in routes.
"""
from typing import Optional
from jose import jwt, JWTError
from app.core.config import settings
from app.core.exceptions import UnauthorizedError


class AuthenticatedUser:
    def __init__(self, user_id: str, email: str, role: str):
        self.user_id = user_id
        self.email = email
        self.role = role

    def is_operator(self) -> bool:
        return self.role in ("operator", "admin")

    def is_admin(self) -> bool:
        return self.role == "admin"


def decode_supabase_jwt(token: str) -> dict:
    """
    Validates a Supabase JWT and returns the payload.
    Raises UnauthorizedError on failure.
    """
    try:
        payload = jwt.decode(
            token,
            settings.supabase_jwt_secret,
            algorithms=["HS256"],
            options={"verify_aud": False},
        )
        return payload
    except JWTError as e:
        raise UnauthorizedError(f"Token inválido: {str(e)}")


def get_user_from_token(token: str) -> Optional[AuthenticatedUser]:
    """
    Decodes the JWT and fetches the user's role from app_users.
    Returns None if the token is invalid.
    """
    try:
        payload = decode_supabase_jwt(token)
        user_id = payload.get("sub")
        email = payload.get("email", "")

        if not user_id:
            raise UnauthorizedError("Token sem user_id")

        # Fetch role from the app_users table
        from app.integrations.supabase.client import get_supabase_admin
        admin = get_supabase_admin()
        result = admin.table("app_users").select("role").eq("id", user_id).single().execute()

        role = result.data.get("role", "citizen") if result.data else "citizen"
        return AuthenticatedUser(user_id=user_id, email=email, role=role)

    except UnauthorizedError:
        raise
    except Exception:
        raise UnauthorizedError()
