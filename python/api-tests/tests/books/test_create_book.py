"""POST /api/v1/Books

Note: this fake API does not save anything, so we check the response only.
A GET after the POST would not find the book.
"""

import allure
import pytest

from clients import BooksClient
from helpers import assert_status, known_bug
from models import Book

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Books"),
    allure.story("Create book"),
]


@pytest.mark.smoke
def test_create_book(books_client: BooksClient, new_book: Book):
    response = books_client.create_book(new_book.to_payload())

    assert_status(response, 200)  # Swagger documents 200 for POST
    created = Book.model_validate(response.json())
    assert created == new_book  # every field comes back exactly as sent


def test_create_book_without_optional_texts(books_client: BooksClient, new_book: Book):
    """Swagger marks title, description and excerpt as nullable, so null is allowed."""
    book = new_book.model_copy(update={"title": None, "description": None, "excerpt": None})

    response = books_client.create_book(book.to_payload())

    assert_status(response, 200)
    assert Book.model_validate(response.json()) == book


# ---------- Negative ----------
# These send raw dicts, not models: the model would not even let us build wrong data.


@pytest.mark.negative
@pytest.mark.parametrize(
    ("field", "bad_value"),
    [
        ("id", "abc"),
        ("pageCount", "many"),
        ("publishDate", "not-a-date"),
    ],
    ids=["id_not_a_number", "page_count_not_a_number", "publish_date_not_a_date"],
)
def test_create_book_with_wrong_field_type(
    books_client: BooksClient, new_book: Book, field: str, bad_value: str
):
    payload = new_book.to_payload() | {field: bad_value}

    response = books_client.create_book(payload)

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for a duplicate id, expected 409")
def test_create_book_with_existing_id(books_client: BooksClient, existing_book: Book):
    """Expected: 409 Conflict, ids must be unique.
    Assumption: REST convention, not written in Swagger.
    BUG: the API returns 200 and accepts the duplicate."""
    response = books_client.create_book(existing_book.to_payload())

    assert_status(response, 409)


@pytest.mark.negative
@known_bug("returns 200 for an empty body, expected 400")
def test_create_book_with_empty_body(books_client: BooksClient):
    """Expected: 400, id, pageCount and publishDate are required.
    Source: Swagger marks them as not nullable (it does not list "required" fields).
    BUG: the API returns 200 and fills in id=0, pageCount=0, publishDate=0001-01-01."""
    response = books_client.create_book({})

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for an unknown field, expected 400")
def test_create_book_with_unknown_field(books_client: BooksClient, new_book: Book):
    """Expected: 400, unknown fields are not allowed.
    Source: Swagger says additionalProperties: false.
    BUG: the API returns 200 and silently drops the field."""
    payload = new_book.to_payload() | {"isbn": "unknown field"}

    response = books_client.create_book(payload)

    assert_status(response, 400)
