"""Error body the API returns for 400 and 404 (standard "Problem Details", RFC 7807)."""

from models.base import ApiModel


class ProblemDetails(ApiModel):
    # Every field is optional (= None): the standard allows any of them to be missing.
    type: str | None = None
    title: str | None = None
    status: int | None = None
    detail: str | None = None
    instance: str | None = None
    trace_id: str | None = None
    # Only on 400 validation errors, e.g. {"id": ["The value 'abc' is not valid."]}
    errors: dict[str, list[str]] | None = None
