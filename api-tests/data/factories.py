"""Factories: one call gives you a valid, random object for a test.

The client chooses the id of a new record, so it must be one that does not exist yet:

    existing_ids = [author.id for author in all_authors]   # from GET /Authors
    author = AuthorFactory.build(author_id=free_id(existing_ids))

A variation for an edge case changes just one field:

    author = AuthorFactory.build(author_id=...).model_copy(update={"first_name": ""})
"""

from collections.abc import Iterable
from datetime import UTC

from faker import Faker

from models import Author, Book

fake = Faker()

# Limits of a C# int32, the type Swagger gives for every id and number in this API.
INT32_MAX = 2_147_483_647

# This fake API builds its data again on every request, so the number of authors moves
# between calls (we saw 594 to 619). A margin above the highest id keeps us clear of that.
FREE_ID_MARGIN = 1_000


def free_id(existing_ids: Iterable[int]) -> int:
    """Return an id that is not used by any existing record."""
    return max(existing_ids, default=0) + FREE_ID_MARGIN


class AuthorFactory:
    @staticmethod
    def build(author_id: int) -> Author:
        """A valid author with the given id and random but realistic values."""
        return Author(
            id=author_id,
            id_book=fake.random_int(min=1, max=200),
            first_name=fake.first_name(),
            last_name=fake.last_name(),
        )


class BookFactory:
    @staticmethod
    def build(book_id: int) -> Book:
        """A valid book with the given id and random but realistic values."""
        return Book(
            id=book_id,
            title=fake.sentence(nb_words=4).rstrip("."),
            description=fake.paragraph(),
            page_count=fake.random_int(min=1, max=1_000),
            excerpt=fake.text(max_nb_chars=200),
            publish_date=fake.date_time(tzinfo=UTC).replace(microsecond=0),
        )
