import random
import string
from dataclasses import dataclass


@dataclass(frozen=True)
class Customer:
    """What the checkout form asks for."""

    first_name: str
    last_name: str
    postal_code: str


def random_customer() -> Customer:
    """A new customer for every call, so no test depends on fixed data (and parallel tests never collide)."""
    suffix = "".join(random.choices(string.ascii_lowercase, k=6))
    return Customer(first_name=f"Test{suffix}", last_name=f"User{suffix}", postal_code=str(random.randint(1000, 9999)))
