"""Reads the settings from environment variables or from the .env file (template: .env.example)."""

import os
from dataclasses import dataclass
from functools import lru_cache
from pathlib import Path

from dotenv import load_dotenv

ENV_FILE = Path(__file__).resolve().parent.parent / ".env"

REQUIRED = ("SAUCE_BASE_URL", "SAUCE_PASSWORD")


@dataclass(frozen=True)
class Settings:
    """All settings in one typed, read-only object."""

    base_url: str
    username: str  # the main user most tests log in as
    password: str  # saucedemo uses one password for all its users
    timeout_ms: float  # Playwright works in milliseconds


def load_settings() -> Settings:
    """Read the settings. Stops with a clear message if a required one is missing."""
    # A variable already set in the environment wins over the .env file.
    load_dotenv(ENV_FILE)

    missing = [name for name in REQUIRED if not os.getenv(name)]
    if missing:
        raise ValueError(
            f"Missing settings: {missing}. Copy .env.example to .env, or set them as environment variables."
        )

    return Settings(
        base_url=os.environ["SAUCE_BASE_URL"].rstrip("/"),
        username=os.getenv("SAUCE_USERNAME", "standard_user"),
        password=os.environ["SAUCE_PASSWORD"],
        timeout_ms=float(os.getenv("SAUCE_TIMEOUT", "10")) * 1000,
    )


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    """Load the settings only once per test run; later calls return the same object."""
    return load_settings()
