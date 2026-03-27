"""
FastAPI application entrypoint.
"""
from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
from fastapi.middleware.cors import CORSMiddleware
from app.api.v1 import categories, reports, admin, auth, users
from app.core.config import settings
from app.core.exceptions import AppError

app = FastAPI(
    title="Cidade Atenta API",
    description="Backend do aplicativo Cidade Atenta — registro e acompanhamento de problemas urbanos.",
    version=settings.app_version,
    docs_url="/docs" if settings.debug else None,
    redoc_url="/redoc" if settings.debug else None,
)

# CORS — adapt origins for production
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Global error handler for AppError (consistent JSON error format)
@app.exception_handler(AppError)
async def app_error_handler(request: Request, exc: AppError):
    return JSONResponse(status_code=exc.status_code, content=exc.detail)


# Routers
PREFIX = "/api/v1"
app.include_router(categories.router, prefix=PREFIX)
app.include_router(reports.router, prefix=PREFIX)
app.include_router(admin.router, prefix=PREFIX)
app.include_router(auth.router, prefix=PREFIX)
app.include_router(users.router, prefix=PREFIX)


@app.get("/", include_in_schema=False)
async def root():
    return {"status": "ok", "version": settings.app_version, "app": "Cidade Atenta API"}


@app.get("/health", tags=["Health"])
async def health():
    return {"status": "healthy"}
