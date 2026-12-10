"""Base model shared by every API model."""

from typing import Any, Self

from pydantic import BaseModel, ConfigDict
from pydantic.alias_generators import to_camel


class ApiModel(BaseModel):
    """Common rules for all models of this API.

    - Python field names are snake_case (first_name), JSON names are camelCase (firstName).
    - Unknown fields are an error: if the API starts sending a field we don't know about,
      the contract changed and the test should fail.
    """

    model_config = ConfigDict(
        alias_generator=to_camel,  # first_name <-> "firstName"
        populate_by_name=True,  # allow Author(first_name=...) in our code
        extra="forbid",  # unknown JSON fields -> validation error
    )

    def to_payload(self) -> dict[str, Any]:
        """Turn the model into a JSON-ready dict with the API's camelCase names."""
        return self.model_dump(by_alias=True, mode="json")

    @classmethod
    def from_list(cls, data: list[dict[str, Any]]) -> list[Self]:
        """Validate a JSON array where every item must be this model."""
        return [cls.model_validate(item) for item in data]
