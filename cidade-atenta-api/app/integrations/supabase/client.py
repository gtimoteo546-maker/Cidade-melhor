"""
Isolated Supabase client singleton.
Never call supabase directly from routes or services — import this client.
"""
from supabase import create_client, Client
from app.core.config import settings

_client: Client | None = None
_admin_client: Client | None = None


def get_supabase_client() -> Client:
    """Returns the public anon-key client (for user-scoped operations)."""
    global _client
    if _client is None:
        _client = create_client(settings.supabase_url, settings.supabase_anon_key)
    return _client


def get_supabase_admin() -> Client:
    """Returns the service-role client (bypasses RLS, for backend-only operations)."""
    global _admin_client
    if _admin_client is None:
        _admin_client = create_client(settings.supabase_url, settings.supabase_service_role_key)
    return _admin_client
