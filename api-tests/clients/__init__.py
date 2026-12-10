"""HTTP clients: the only layer that knows URLs and how to send requests."""

from clients.authors_client import AuthorsClient
from clients.base_client import BaseClient
from clients.books_client import BooksClient

__all__ = ["AuthorsClient", "BaseClient", "BooksClient"]
