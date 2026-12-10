"""First check of a run: is the API up at all? If this fails, every other failure is noise."""

import allure
import pytest

from clients import AuthorsClient, BooksClient
from helpers import assert_status

pytestmark = allure.feature("Health check")


@pytest.mark.smoke
def test_authors_endpoint_is_up(authors_client: AuthorsClient):
    response = authors_client.get_authors()

    assert_status(response, 200)


@pytest.mark.smoke
def test_books_endpoint_is_up(books_client: BooksClient):
    response = books_client.get_books()

    assert_status(response, 200)
