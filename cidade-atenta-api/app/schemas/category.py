from pydantic import BaseModel
from datetime import datetime


class CategoryResponse(BaseModel):
    id: str
    name: str
    icon: str
    active: bool = True

    model_config = {"from_attributes": True}
