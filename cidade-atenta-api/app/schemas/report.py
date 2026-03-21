"""
Pydantic schemas for Report entities.
Follows exactly the contract expected by the Android frontend.
"""
from pydantic import BaseModel, field_validator
from typing import Optional
from app.schemas.status_history import StatusHistoryItem


class ReportCreate(BaseModel):
    category_id: str
    description: str = ""
    latitude: float
    longitude: float
    address: Optional[str] = None
    anonymous: bool = False

    @field_validator("latitude")
    @classmethod
    def validate_lat(cls, v: float) -> float:
        if not (-90 <= v <= 90):
            raise ValueError("Latitude deve estar entre -90 e 90")
        return v

    @field_validator("longitude")
    @classmethod
    def validate_lng(cls, v: float) -> float:
        if not (-180 <= v <= 180):
            raise ValueError("Longitude deve estar entre -180 e 180")
        return v


class ReportResponse(BaseModel):
    id: str
    protocol: str
    category_id: str
    category_name: str
    description: str
    status: str
    latitude: float
    longitude: float
    address: Optional[str] = None
    anonymous: bool
    created_at: str
    updated_at: str
    image_urls: list[str] = []
    resolution_image_urls: list[str] = []
    status_history: list[StatusHistoryItem] = []

    model_config = {"from_attributes": True}


class PublicMapReport(BaseModel):
    """Minimal report data for the public map endpoint."""
    id: str
    category_name: str
    status: str
    latitude: float
    longitude: float
    description: str = ""
    author_name: Optional[str] = None
    image_urls: list[str] = []
    created_at: str


class UpdateStatusRequest(BaseModel):
    status: str
    note: Optional[str] = None


class AssignOperatorRequest(BaseModel):
    operator_id: str
