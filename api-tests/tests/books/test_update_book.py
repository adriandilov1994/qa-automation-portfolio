"""PUT /api/v1/Books/{id}"""

import allure
import pytest

from clients import BooksClient
from data import BookFactory
from helpers import assert_status, known_bug
from models import Book

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Books"),
    allure.story("Update book"),
]


@pytest.mark.smoke
def test_update_book(books_client: BooksClient, existing_book: Book):
    changed = BookFactory.build(book_id=existing_book.id)  # same id, new values

    response = books_client.update_book(existing_book.id, changed.to_payload())

    assert_status(response, 200)
    assert Book.model_validate(response.json()) == changed


@pytest.mark.negative
def test_update_book_with_invalid_id(books_client: BooksClient, new_book: Book):
    response = books_client.update_book("abc", new_book.to_payload())

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for a missing book, expected 404")
def test_update_book_that_does_not_exist(books_client: BooksClient, new_book: Book):
    """Expected: 404, there is nothing to update.
    Assumption: REST convention, not written in Swagger.
    BUG: the API returns 200."""
    response = books_client.update_book(new_book.id, new_book.to_payload())

    assert_status(response, 404)


# Not tested on purpose: PUT with a different id in the URL and in the body.
# Swagger does not say if changing an id via PUT is allowed. Add the test once that is clarified.
