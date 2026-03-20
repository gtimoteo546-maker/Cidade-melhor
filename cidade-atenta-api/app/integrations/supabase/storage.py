"""
Supabase Storage integration: all upload/delete/URL logic isolated here.
"""
import uuid
from datetime import datetime
from fastapi import UploadFile
from app.core.config import settings
from app.core.exceptions import StorageError, ValidationError
from app.integrations.supabase.client import get_supabase_admin

BUCKET_REPORTS = "report-images"
BUCKET_RESOLUTIONS = "resolution-images"


def _validate_image(file: UploadFile) -> None:
    if file.content_type not in settings.allowed_image_types:
        raise ValidationError(f"Tipo de arquivo não permitido: {file.content_type}")


async def upload_report_image(file: UploadFile, report_id: str) -> tuple[str, str]:
    """
    Uploads a report image to Supabase Storage.
    Returns (public_url, storage_path).
    """
    return await _upload(file, BUCKET_REPORTS, report_id)


async def upload_resolution_image(file: UploadFile, report_id: str) -> tuple[str, str]:
    """
    Uploads a resolution image to Supabase Storage.
    Returns (public_url, storage_path).
    """
    return await _upload(file, BUCKET_RESOLUTIONS, report_id)


async def _upload(file: UploadFile, bucket: str, report_id: str) -> tuple[str, str]:
    _validate_image(file)

    content = await file.read()
    if len(content) > settings.max_image_size_bytes:
        raise ValidationError(f"Arquivo muito grande. Máximo: {settings.max_image_size_bytes // (1024*1024)}MB")

    ext = file.filename.rsplit(".", 1)[-1] if file.filename else "jpg"
    timestamp = datetime.utcnow().strftime("%Y%m%d_%H%M%S")
    unique_name = f"{uuid.uuid4().hex[:8]}"
    path = f"{report_id}/{timestamp}_{unique_name}.{ext}"

    admin = get_supabase_admin()
    try:
        admin.storage.from_(bucket).upload(
            path=path,
            file=content,
            file_options={"content-type": file.content_type or "image/jpeg"}
        )
    except Exception as e:
        raise StorageError(f"Falha no upload: {str(e)}")

    public_url = admin.storage.from_(bucket).get_public_url(path)
    return public_url, path
