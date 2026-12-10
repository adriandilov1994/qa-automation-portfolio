"""PUT /api/v1/Authors/{id}"""

import allure
import pytest

from clients import AuthorsClient
from data import AuthorFactory
from helpers import assert_status, known_bug
from models import Author

# Markers for every test in this file: pytest group + where it appears in the Allure report.
pytestmark = [
    pytest.mark.regression,
    allure.feature("Authors"),
    allure.story("Update author"),
]


@pytest.mark.smoke
def test_update_author(authors_client: AuthorsClient, existing_author: Author):
    changed = AuthorFactory.build(author_id=existing_author.id)  # same id, new values

    response = authors_client.update_author(existing_author.id, changed.to_payload())

    assert_status(response, 200)
    assert Author.model_validate(response.json()) == changed


@pytest.mark.negative
def test_update_author_with_invalid_id(authors_client: AuthorsClient, new_author: Author):
    response = authors_client.update_author("abc", new_author.to_payload())

    assert_status(response, 400)


@pytest.mark.negative
@known_bug("returns 200 for a missing author, expected 404")
def test_update_author_that_does_not_exist(authors_client: AuthorsClient, new_author: Author):
    """Expected: 404, there is nothing to update.
    Assumption: REST convention, not written in Swagger.
    BUG: the API returns 200."""
    response = authors_client.update_author(new_author.id, new_author.to_payload())

    assert_status(response, 404)


# Not tested on purpose: PUT with a different id in the URL and in the body.
# Swagger does not say if changing an id via PUT is allowed. Add the test once that is clarified.
