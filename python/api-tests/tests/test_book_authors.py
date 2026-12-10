"""Cross-API test: a real book from the Books API, and its authors from the Authors API.

It checks that the two APIs agree with each other, which no single-endpoint test can do.
"""

import allure
import pytest

from clients import AuthorsClient, BooksClient
from helpers import assert_status
from models import Author, Book

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Books + Authors"),
    allure.story("Authors of a book"),
]


@pytest.mark.smoke
@pytest.mark.parametrize("position", [0, -1], ids=["first_book", "last_book"])
def test_real_book_has_its_authors(
    books_client: BooksClient, authors_client: AuthorsClient, position: int
):
    # Arrange: take a real book from the Books API (first and last one = both ends of the list).
    books = Book.from_list(books_client.get_books().json())
    book = books[position]

    # Act: ask the Authors API for the authors of that book.
    response = authors_client.get_authors_by_book(book.id)

    # Assert: the book has authors, and every one of them really belongs to it.
    assert_status(response, 200)
    authors = Author.from_list(response.json())
    assert len(authors) > 0, f"book {book.id} has no authors"
    assert all(author.id_book == book.id for author in authors)
