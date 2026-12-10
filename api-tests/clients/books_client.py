"""Client for the Books endpoints: /api/v1/Books."""

from typing import Any

import requests

from clients.base_client import BaseClient


class BooksClient(BaseClient):
    """One method per endpoint. Tests call these methods and never build URLs themselves."""

    ENDPOINT = "/api/v1/Books"

    def get_books(self) -> requests.Response:
        return self.get(self.ENDPOINT)

    # book_id is "int | str" on purpose: negative tests send things like "abc".
    def get_book(self, book_id: int | str) -> requests.Response:
        return self.get(f"{self.ENDPOINT}/{book_id}")

    def create_book(self, payload: dict[str, Any]) -> requests.Response:
        return self.post(self.ENDPOINT, json=payload)

    def update_book(self, book_id: int | str, payload: dict[str, Any]) -> requests.Response:
        return self.put(f"{self.ENDPOINT}/{book_id}", json=payload)

    def delete_book(self, book_id: int | str) -> requests.Response:
        return self.delete(f"{self.ENDPOINT}/{book_id}")
