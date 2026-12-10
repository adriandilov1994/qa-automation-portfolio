"""Fixtures shared by every test under tests/.

pytest finds this file by its name. Nothing imports it: a test just lists a fixture's name
as a parameter, and pytest runs the fixture and passes its result in.
"""

import logging
import platform
from collections.abc import Iterator
from pathlib import Path

import pytest

from clients import AuthorsClient, BooksClient
from config import Settings, get_settings
from data import AuthorFactory, BookFactory, free_id
from models import Author, Book


def pytest_configure(config: pytest.Config) -> None:
    """Hook: pytest calls it once at start-up. Applies LOG_LEVEL from the settings."""
    logging.getLogger("clients").setLevel(get_settings().log_level)
    # requests' internal library logs every connection; too noisy for our reports.
    logging.getLogger("urllib3").setLevel(logging.WARNING)


def pytest_sessionfinish(session: pytest.Session) -> None:
    """Hook: runs once at the end. Writes the "Environment" block of the Allure report."""
    if hasattr(session.config, "workerinput"):
        return  # with -n (xdist) the parallel workers skip it; only the main process writes it
    results_dir = session.config.getoption("--alluredir", default=None)
    if not results_dir:
        return  # Allure is not enabled for this run
    settings = get_settings()
    lines = [
        f"Environment={settings.env}",
        f"Base.URL={settings.base_url}",
        f"Python={platform.python_version()}",
        f"OS={platform.system()} {platform.release()}",
    ]
    Path(results_dir, "environment.properties").write_text("\n".join(lines), encoding="utf-8")


# ---------- Session fixtures: created once for the whole run ----------


@pytest.fixture(scope="session")
def settings() -> Settings:
    return get_settings()


@pytest.fixture(scope="session")
def authors_client(settings: Settings) -> Iterator[AuthorsClient]:
    client = AuthorsClient(settings)
    yield client  # everything before yield = setup, everything after = teardown
    client.close()


@pytest.fixture(scope="session")
def books_client(settings: Settings) -> Iterator[BooksClient]:
    client = BooksClient(settings)
    yield client
    client.close()


# ---------- Function fixtures: created again for every test ----------


@pytest.fixture
def existing_author(authors_client: AuthorsClient) -> Author:
    """An author that already exists in the API (the first one in the list)."""
    return Author.from_list(authors_client.get_authors().json())[0]


@pytest.fixture
def new_author(authors_client: AuthorsClient) -> Author:
    """A valid author whose id does not exist yet. Not sent to the API: the test does that."""
    existing = Author.from_list(authors_client.get_authors().json())
    return AuthorFactory.build(author_id=free_id(author.id for author in existing))


@pytest.fixture
def existing_book(books_client: BooksClient) -> Book:
    """A book that already exists in the API (the first one in the list)."""
    return Book.from_list(books_client.get_books().json())[0]


@pytest.fixture
def new_book(books_client: BooksClient) -> Book:
    """A valid book whose id does not exist yet. Not sent to the API: the test does that."""
    existing = Book.from_list(books_client.get_books().json())
    return BookFactory.build(book_id=free_id(book.id for book in existing))


# ---------- Cleanup (disabled on purpose) ----------
# A real API saves what a test creates, so the test must delete it afterwards: otherwise the
# test environment fills up with test data. This fake API saves nothing (POST and DELETE
# change nothing), so the cleanup would do nothing and is left disabled.
# To use it: uncomment, and let a test ask for "created_author" instead of "new_author".
#
# @pytest.fixture
# def created_author(authors_client: AuthorsClient, new_author: Author) -> Iterator[Author]:
#     """An author that exists in the API for the duration of one test."""
#     authors_client.create_author(new_author.to_payload())  # setup: create it
#     yield new_author  # the test runs here
#     authors_client.delete_author(new_author.id)  # teardown: runs even if the test failed
#
# The same pattern for books: "created_book", with create_book / delete_book.
