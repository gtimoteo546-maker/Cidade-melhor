"""
Centralized error handling for the Cidade Atenta API.
"""
from fastapi import HTTPException, status


class AppError(HTTPException):
    """Base application error with consistent structure."""
    def __init__(self, status_code: int, detail: str, code: str = "APP_ERROR"):
        super().__init__(status_code=status_code, detail={"code": code, "message": detail})


class NotFoundError(AppError):
    def __init__(self, resource: str, resource_id: str = ""):
        msg = f"{resource} não encontrado" + (f": {resource_id}" if resource_id else "")
        super().__init__(status.HTTP_404_NOT_FOUND, msg, "NOT_FOUND")


class ForbiddenError(AppError):
    def __init__(self, detail: str = "Acesso negado"):
        super().__init__(status.HTTP_403_FORBIDDEN, detail, "FORBIDDEN")


class UnauthorizedError(AppError):
    def __init__(self, detail: str = "Token inválido ou ausente"):
        super().__init__(status.HTTP_401_UNAUTHORIZED, detail, "UNAUTHORIZED")


class ValidationError(AppError):
    def __init__(self, detail: str):
        super().__init__(status.HTTP_422_UNPROCESSABLE_ENTITY, detail, "VALIDATION_ERROR")


class InvalidStatusTransitionError(AppError):
    def __init__(self, current: str, target: str):
        super().__init__(
            status.HTTP_400_BAD_REQUEST,
            f"Transição de status inválida: '{current}' → '{target}'",
            "INVALID_STATUS_TRANSITION"
        )


class StorageError(AppError):
    def __init__(self, detail: str):
        super().__init__(status.HTTP_500_INTERNAL_SERVER_ERROR, detail, "STORAGE_ERROR")
