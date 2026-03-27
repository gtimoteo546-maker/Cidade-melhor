"""
Pydantic schemas for Auth and User entities.
"""
from pydantic import BaseModel, EmailStr
from typing import Optional


class LoginRequest(BaseModel):
    email: str
    password: str


class RegisterRequest(BaseModel):
    name: str
    email: str
    password: str


class UserProfile(BaseModel):
    id: str
    name: str
    email: str
    avatar_url: Optional[str] = None
    verified: bool = False
    member_since: Optional[str] = None
    total_reports: int = 0
    resolved_reports: int = 0
    impact_score: int = 0


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: UserProfile


class CommentAuthor(BaseModel):
    id: str
    name: str
    avatar_url: Optional[str] = None
    is_official: bool = False


class ReportComment(BaseModel):
    id: str
    report_id: str
    author: CommentAuthor
    body: str
    created_at: str
