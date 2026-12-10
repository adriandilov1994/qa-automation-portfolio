"""Base HTTP client: everything that is the same for every endpoint of the API."""

import logging
from json import dumps
from typing import Any

import allure
import requests
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry

from config import Settings, get_settings

logger = logging.getLogger(__name__)

# Temporary server problems that are worth retrying.
RETRY_STATUS_CODES = (502, 503, 504)


class BaseClient:
    """Sends HTTP requests to the API. Endpoint clients (AuthorsClient, BooksClient) extend it.

    It does NOT check status codes: a 404 is a valid answer that a negative test wants to see.
    Checking the response is the job of the test.
    """

    def __init__(self, settings: Settings | None = None) -> None:
        self.settings = settings or get_settings()
        self.base_url = self.settings.base_url
        self.timeout = self.settings.timeout
        self.session = self._create_session()

    def _create_session(self) -> requests.Session:
        """One session for all requests: reuses connections and keeps default headers."""
        session = requests.Session()
        session.headers.update(
            {
                "Accept": "application/json",
                "Content-Type": "application/json",
            }
        )

        retry = Retry(
            total=self.settings.retry_total,
            backoff_factor=self.settings.retry_backoff_factor,
            status_forcelist=RETRY_STATUS_CODES,
            # Retry only safe methods by default. POST is not retried, so it is never sent twice.
            allowed_methods=("GET", "PUT", "DELETE"),
            # After the last retry return the response, so the test sees the real status code.
            raise_on_status=False,
        )
        session.mount("https://", HTTPAdapter(max_retries=retry))
        session.mount("http://", HTTPAdapter(max_retries=retry))
        return session

    def get(self, path: str, params: dict[str, Any] | None = None) -> requests.Response:
        return self._request("GET", path, params=params)

    def post(self, path: str, json: dict[str, Any] | None = None) -> requests.Response:
        return self._request("POST", path, json=json)

    def put(self, path: str, json: dict[str, Any] | None = None) -> requests.Response:
        return self._request("PUT", path, json=json)

    def delete(self, path: str) -> requests.Response:
        return self._request("DELETE", path)

    def _request(
        self,
        method: str,
        path: str,
        params: dict[str, Any] | None = None,
        json: dict[str, Any] | None = None,
    ) -> requests.Response:
        """The one place where every request goes out: build URL, log, send, log."""
        url = f"{self.base_url}{path}"

        # Every request is one step in the Allure report, with request and response attached.
        with allure.step(f"{method} {path}"):
            logger.info("--> %s %s", method, url)
            if json is not None:
                logger.debug("    request body: %s", json)
                allure.attach(
                    dumps(json, indent=2, ensure_ascii=False),
                    name="Request body",
                    attachment_type=allure.attachment_type.JSON,
                )

            response = self.session.request(
                method, url, params=params, json=json, timeout=self.timeout
            )

            elapsed_ms = response.elapsed.total_seconds() * 1000
            logger.info("<-- %s %s (%d ms)", response.status_code, url, elapsed_ms)
            logger.debug("    response body: %s", response.text)
            status_line = f"{response.status_code} {response.reason} ({elapsed_ms:.0f} ms)"
            allure.attach(
                f"{status_line}\n\n{response.text}",
                name=f"Response {response.status_code}",
                attachment_type=allure.attachment_type.TEXT,
            )
        return response

    def close(self) -> None:
        """Release the open connections. Call it when the client is no longer needed."""
        self.session.close()
