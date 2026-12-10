"""Loads the test framework settings from files and environment variables.

Where values come from, in order (a later source overrides an earlier one):

1. config/environments/<TEST_ENV>.env  - committed, one file per environment
2. .env in the project root            - your local overrides, NOT committed
3. Real environment variables          - e.g. set in the terminal or by CI

Which environment file is used is decided by TEST_ENV (default: "dev").
"""

import os
from dataclasses import dataclass
from functools import lru_cache
from pathlib import Path

from dotenv import dotenv_values

PROJECT_ROOT = Path(__file__).resolve().parent.parent
ENVIRONMENTS_DIR = PROJECT_ROOT / "config" / "environments"
LOCAL_ENV_FILE = PROJECT_ROOT / ".env"

DEFAULT_ENV = "dev"

# Every setting the framework knows about. Anything else in the files is ignored.
KNOWN_KEYS = ("BASE_URL", "TIMEOUT", "RETRY_TOTAL", "RETRY_BACKOFF_FACTOR", "LOG_LEVEL")


@dataclass(frozen=True)
class Settings:
    """All settings in one typed, read-only object."""

    env: str
    base_url: str
    timeout: float
    retry_total: int
    retry_backoff_factor: float
    log_level: str


def _read_file(path: Path) -> dict[str, str]:
    """Read a .env-style file; a missing file simply gives no values."""
    if not path.exists():
        return {}
    return {key: value for key, value in dotenv_values(path).items() if value is not None}


def _to_int(values: dict[str, str], key: str) -> int:
    """Convert a setting to int, with an error message that names the setting."""
    try:
        return int(values[key])
    except ValueError:
        raise ValueError(f"{key} must be a whole number, got '{values[key]}'") from None


def _to_float(values: dict[str, str], key: str) -> float:
    """Convert a setting to float, with an error message that names the setting."""
    try:
        return float(values[key])
    except ValueError:
        raise ValueError(f"{key} must be a number, got '{values[key]}'") from None


def load_settings() -> Settings:
    """Build Settings by merging all sources. Fails fast if something is missing or invalid."""
    local_values = _read_file(LOCAL_ENV_FILE)
    env_name = os.environ.get("TEST_ENV") or local_values.get("TEST_ENV") or DEFAULT_ENV

    env_file = ENVIRONMENTS_DIR / f"{env_name}.env"
    if not env_file.exists():
        available = sorted(path.stem for path in ENVIRONMENTS_DIR.glob("*.env"))
        raise ValueError(f"Unknown TEST_ENV '{env_name}'. Available environments: {available}")

    merged: dict[str, str] = {}
    merged.update(_read_file(env_file))
    merged.update(local_values)
    merged.update({key: os.environ[key] for key in KNOWN_KEYS if key in os.environ})

    missing = [key for key in KNOWN_KEYS if not merged.get(key)]
    if missing:
        raise ValueError(f"Missing settings for environment '{env_name}': {missing}")

    return Settings(
        env=env_name,
        base_url=merged["BASE_URL"].rstrip("/"),
        timeout=_to_float(merged, "TIMEOUT"),
        retry_total=_to_int(merged, "RETRY_TOTAL"),
        retry_backoff_factor=_to_float(merged, "RETRY_BACKOFF_FACTOR"),
        log_level=merged["LOG_LEVEL"].upper(),
    )


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    """Return the settings, loading them only once per test run."""
    return load_settings()
