from pydantic import BaseModel


class StatusHistoryItem(BaseModel):
    status: str
    label: str
    changed_at: str
    note: str | None = None

    model_config = {"from_attributes": True}
