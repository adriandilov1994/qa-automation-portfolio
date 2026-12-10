"""Author resource, as described in Swagger (components/schemas/Author)."""

from models.base import ApiModel


class Author(ApiModel):
    id: int
    id_book: int
    # Swagger marks these as "nullable": the API may send null.
    first_name: str | None
    last_name: str | None
