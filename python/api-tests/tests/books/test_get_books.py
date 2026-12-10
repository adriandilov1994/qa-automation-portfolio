"""GET /api/v1/Books, GET /api/v1/Books/{id}"""

import allure
import pytest

from clients import BooksClient
from data.edge_cases import INVALID_IDS, NOT_FOUND_IDS
from helpers import assert_error, assert_status
from models import Book

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Books"),
    allure.story("Get books"),
]


# ---------- GET /Books ----------


@pytest.mark.smoke
def test_get_all_books_returns_valid_list(books_client: BooksClient):
    response = books_client.get_books()

    assert_status(response, 200)
    books = Book.from_list(response.json())  # every item must match the Book model
    assert len(books) > 0


def test_get_all_books_have_unique_ids(books_client: BooksClient):
    books = Book.from_list(books_client.get_books().json())

    ids = [book.id for book in books]
    assert len(ids) == len(set(ids)), "found duplicated book ids"


# ---------- GET /Books/{id} ----------


@pytest.mark.smoke
def test_get_book_by_id(books_client: BooksClient, existing_book: Book):
    response = books_client.get_book(existing_book.id)

    assert_status(response, 200)
    book = Book.model_validate(response.json())
    assert book.id == existing_book.id


@pytest.mark.negative
@pytest.mark.parametrize("book_id", NOT_FOUND_IDS)
def test_get_book_not_found(books_client: BooksClient, book_id: int):
    response = books_client.get_book(book_id)

    error = assert_error(response, 404)
    assert error.title == "Not Found"


@pytest.mark.negative
@pytest.mark.parametrize("book_id", INVALID_IDS)
def test_get_book_with_invalid_id(books_client: BooksClient, book_id: int | str):
    response = books_client.get_book(book_id)

    error = assert_error(response, 400)
    assert error.errors is not None
    assert "id" in error.errors  # the error points at the wrong field
