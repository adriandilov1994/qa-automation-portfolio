"""Models: Python classes that describe and validate the API's JSON."""

from models.author import Author
from models.base import ApiModel
from models.book import Book
from models.problem_details import ProblemDetails

__all__ = ["ApiModel", "Author", "Book", "ProblemDetails"]
