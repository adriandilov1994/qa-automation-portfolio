"""DELETE /api/v1/Books/{id}"""

import allure
import pytest

from clients import BooksClient
from helpers import assert_status, known_bug
from models import Book

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Books"),
    allure.story("Delete book"),
]


@pytest.mark.smoke
def test_delete_book(books_client: BooksClient, existing_book: Book):
    response = books_client.delete_book(existing_book.id)

    assert_status(response, 200)
    assert response.text == ""  # nothing to return after a delete


@pytest.mark.negative
def test_delete_book_with_invalid_id(books_client: BooksClient):
    response = books_client.delete_book("abc")

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for a missing book, expected 404")
def test_delete_book_that_does_not_exist(books_client: BooksClient, new_book: Book):
    """Expected: 404, there is nothing to delete.
    Assumption: REST convention, not written in Swagger.
    BUG: the API returns 200."""
    response = books_client.delete_book(new_book.id)

    assert_status(response, 404)
