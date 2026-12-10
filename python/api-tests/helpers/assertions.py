"""Assertions for API responses that explain themselves when they fail.

A plain `assert response.status_code == 200` fails with only "assert 404 == 200".
These helpers add what you need to understand the failure without running it again:
the request, the response status and the response body.
"""

import allure
from requests import Response

from models import ProblemDetails

# Long bodies (e.g. the list of 600 authors) are cut, so the message stays readable.
MAX_BODY_CHARS = 1_000


def describe(response: Response) -> str:
    """The request and the response as readable text, for failure messages."""
    request = response.request
    body = response.text or "<empty>"
    if len(body) > MAX_BODY_CHARS:
        body = body[:MAX_BODY_CHARS] + "... (cut)"
    return (
        f"\n  Request:  {request.method} {request.url}"
        f"\n  Response: {response.status_code} {response.reason}"
        f"\n  Body:     {body}"
    )


@allure.step("Check that the status code is {expected}")
def assert_status(response: Response, expected: int) -> None:
    """Fail with the full request and response if the status code is not the expected one."""
    assert response.status_code == expected, (
        f"Expected status {expected}, got {response.status_code}" + describe(response)
    )


@allure.step("Check that the response is a {expected_status} error")
def assert_error(response: Response, expected_status: int) -> ProblemDetails:
    """Check the status code AND that the body is a valid error (Problem Details).

    Returns the parsed error, so the test can check more (e.g. which field was wrong).
    """
    assert_status(response, expected_status)
    error = ProblemDetails.model_validate(response.json())
    assert error.status == expected_status, (
        f"Error body says status {error.status}, expected {expected_status}" + describe(response)
    )
    return error
