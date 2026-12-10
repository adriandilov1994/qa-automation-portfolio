"""GET /api/v1/Authors, GET /api/v1/Authors/{id}, GET /api/v1/Authors/authors/books/{idBook}"""

import allure
import pytest

from clients import AuthorsClient
from data.edge_cases import INVALID_IDS, NOT_FOUND_IDS
from helpers import assert_error, assert_status
from models import Author

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Authors"),
    allure.story("Get authors"),
]


# ---------- GET /Authors ----------


@pytest.mark.smoke
def test_get_all_authors_returns_valid_list(authors_client: AuthorsClient):
    response = authors_client.get_authors()

    assert_status(response, 200)
    authors = Author.from_list(response.json())  # every item must match the Author model
    assert len(authors) > 0


def test_get_all_authors_have_unique_ids(authors_client: AuthorsClient):
    authors = Author.from_list(authors_client.get_authors().json())

    ids = [author.id for author in authors]
    assert len(ids) == len(set(ids)), "found duplicated author ids"


# ---------- GET /Authors/{id} ----------


@pytest.mark.smoke
def test_get_author_by_id(authors_client: AuthorsClient, existing_author: Author):
    response = authors_client.get_author(existing_author.id)

    assert_status(response, 200)
    author = Author.model_validate(response.json())
    assert author.id == existing_author.id


@pytest.mark.negative
@pytest.mark.parametrize("author_id", NOT_FOUND_IDS)
def test_get_author_not_found(authors_client: AuthorsClient, author_id: int):
    response = authors_client.get_author(author_id)

    error = assert_error(response, 404)
    assert error.title == "Not Found"


@pytest.mark.negative
@pytest.mark.parametrize("author_id", INVALID_IDS)
def test_get_author_with_invalid_id(authors_client: AuthorsClient, author_id: int | str):
    response = authors_client.get_author(author_id)

    error = assert_error(response, 400)
    assert error.errors is not None
    assert "id" in error.errors  # the error points at the wrong field


# ---------- GET /Authors/authors/books/{idBook} ----------


def test_get_authors_by_book_returns_only_that_book(authors_client: AuthorsClient):
    book_id = 1

    response = authors_client.get_authors_by_book(book_id)

    assert_status(response, 200)
    authors = Author.from_list(response.json())
    assert len(authors) > 0
    assert all(author.id_book == book_id for author in authors)


def test_get_authors_by_book_without_authors_returns_empty_list(authors_client: AuthorsClient):
    """A filter that matches nothing is not an error: 200 with an empty list."""
    response = authors_client.get_authors_by_book(999_999)

    assert_status(response, 200)
    assert response.json() == []


@pytest.mark.negative
def test_get_authors_by_book_with_invalid_id(authors_client: AuthorsClient):
    response = authors_client.get_authors_by_book("abc")

    assert_status(response, 400)
