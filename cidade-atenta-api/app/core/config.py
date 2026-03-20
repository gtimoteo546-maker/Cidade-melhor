"""
Centralized configuration using Pydantic BaseSettings.
All settings are read from environment variables or .env file.
"""
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8")

    # Supabase
    supabase_url: str
    supabase_anon_key: str
    supabase_service_role_key: str
    supabase_jwt_secret: str

    # Direct Postgres (optional, for raw queries)
    database_url: str = ""

    # App
    app_env: str = "development"
    debug: bool = False
    app_version: str = "1.0.0"

    # Storage
    max_image_size_bytes: int = 10 * 1024 * 1024  # 10MB
    allowed_image_types: list[str] = ["image/jpeg", "image/jpg", "image/png", "image/webp"]

    @property
    def is_development(self) -> bool:
        return self.app_env == "development"


settings = Settings()
