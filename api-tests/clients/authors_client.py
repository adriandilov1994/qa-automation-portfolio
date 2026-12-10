"""Client for the Authors endpoints: /api/v1/Authors."""

from typing import Any

import requests

from clients.base_client import BaseClient


class AuthorsClient(BaseClient):
    """One method per endpoint. Tests call these methods and never build URLs themselves."""

    ENDPOINT = "/api/v1/Authors"

    def get_authors(self) -> requests.Response:
        return self.get(self.ENDPOINT)

    # author_id is "int | str" on purpose: negative tests send things like "abc".
    def get_author(self, author_id: int | str) -> requests.Response:
        return self.get(f"{self.ENDPOINT}/{author_id}")

    def get_authors_by_book(self, book_id: int | str) -> requests.Response:
        return self.get(f"{self.ENDPOINT}/authors/books/{book_id}")

    def create_author(self, payload: dict[str, Any]) -> requests.Response:
        return self.post(self.ENDPOINT, json=payload)

    def update_author(self, author_id: int | str, payload: dict[str, Any]) -> requests.Response:
        return self.put(f"{self.ENDPOINT}/{author_id}", json=payload)

    def delete_author(self, author_id: int | str) -> requests.Response:
        return self.delete(f"{self.ENDPOINT}/{author_id}")
