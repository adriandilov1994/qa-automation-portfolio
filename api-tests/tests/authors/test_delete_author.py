"""DELETE /api/v1/Authors/{id}"""

import allure
import pytest

from clients import AuthorsClient
from helpers import assert_status, known_bug
from models import Author

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Authors"),
    allure.story("Delete author"),
]


@pytest.mark.smoke
def test_delete_author(authors_client: AuthorsClient, existing_author: Author):
    response = authors_client.delete_author(existing_author.id)

    assert_status(response, 200)
    assert response.text == ""  # nothing to return after a delete


@pytest.mark.negative
def test_delete_author_with_invalid_id(authors_client: AuthorsClient):
    response = authors_client.delete_author("abc")

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for a missing author, expected 404")
def test_delete_author_that_does_not_exist(authors_client: AuthorsClient, new_author: Author):
    """Expected: 404, there is nothing to delete.
    Assumption: REST convention, not written in Swagger.
    BUG: the API returns 200."""
    response = authors_client.delete_author(new_author.id)

    assert_status(response, 404)
