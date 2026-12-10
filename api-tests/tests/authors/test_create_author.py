"""POST /api/v1/Authors

Note: this fake API does not save anything, so we check the response only.
A GET after the POST would not find the author.
"""

import allure
import pytest

from clients import AuthorsClient
from data.edge_cases import EDGE_CASE_NAMES
from data.factories import INT32_MAX
from helpers import assert_status, known_bug
from models import Author

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Authors"),
    allure.story("Create author"),
]


@pytest.mark.smoke
def test_create_author(authors_client: AuthorsClient, new_author: Author):
    response = authors_client.create_author(new_author.to_payload())

    assert_status(response, 200)  # Swagger documents 200 for POST
    created = Author.model_validate(response.json())
    assert created == new_author  # every field comes back exactly as sent


@pytest.mark.parametrize("name", EDGE_CASE_NAMES.values(), ids=EDGE_CASE_NAMES.keys())
def test_create_author_with_unusual_first_name(
    authors_client: AuthorsClient, new_author: Author, name: str
):
    author = new_author.model_copy(update={"first_name": name})

    response = authors_client.create_author(author.to_payload())

    assert_status(response, 200)
    assert Author.model_validate(response.json()).first_name == name


def test_create_author_without_names(authors_client: AuthorsClient, new_author: Author):
    """Swagger marks firstName and lastName as nullable, so null is allowed."""
    author = new_author.model_copy(update={"first_name": None, "last_name": None})

    response = authors_client.create_author(author.to_payload())

    assert_status(response, 200)
    created = Author.model_validate(response.json())
    assert created.first_name is None
    assert created.last_name is None


# ---------- Negative ----------
# These send raw dicts, not models: the model would not even let us build wrong data.


@pytest.mark.negative
@pytest.mark.parametrize("bad_id", ["abc", INT32_MAX + 1])
def test_create_author_with_invalid_id_type(
    authors_client: AuthorsClient, new_author: Author, bad_id: str | int
):
    payload = new_author.to_payload() | {"id": bad_id}

    response = authors_client.create_author(payload)

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for a duplicate id, expected 409")
def test_create_author_with_existing_id(authors_client: AuthorsClient, existing_author: Author):
    """Expected: 409 Conflict, ids must be unique.
    Assumption: REST convention, not written in Swagger.
    BUG: the API returns 200 and accepts the duplicate."""
    payload = existing_author.to_payload()

    response = authors_client.create_author(payload)

    assert_status(response, 409)


@pytest.mark.negative
@known_bug("returns 200 for an empty body, expected 400")
def test_create_author_with_empty_body(authors_client: AuthorsClient):
    """Expected: 400, id and idBook are required.
    Source: Swagger marks them as not nullable (it does not list "required" fields).
    BUG: the API returns 200 and fills in id=0, idBook=0."""
    response = authors_client.create_author({})

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for an unknown field, expected 400")
def test_create_author_with_unknown_field(authors_client: AuthorsClient, new_author: Author):
    """Expected: 400, unknown fields are not allowed.
    Source: Swagger says additionalProperties: false.
    BUG: the API returns 200 and silently drops the field."""
    payload = new_author.to_payload() | {"nickname": "unknown field"}

    response = authors_client.create_author(payload)

    assert_status(response, 400)
