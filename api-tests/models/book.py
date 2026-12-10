"""Book resource, as described in Swagger (components/schemas/Book)."""

from datetime import datetime

from models.base import ApiModel


class Book(ApiModel):
    id: int
    # Swagger marks these as "nullable": the API may send null.
    title: str | None
    description: str | None
    page_count: int
    excerpt: str | None
    # JSON has text like "2026-12-03T10:00:00Z"; pydantic turns it into a real datetime.
    publish_date: datetime
