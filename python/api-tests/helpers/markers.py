"""Markers shared by the tests."""

import pytest


def known_bug(reason: str) -> pytest.MarkDecorator:
    """Marks a test that fails because of a known bug in the API (see README, "Findings").

    The test still checks the expected behaviour and is reported as XFAIL, so the run stays green
    while the bug is visible in the summary and in Allure.
    - strict=True: if the bug gets fixed, the test passes and is reported as a FAILURE (XPASS),
      so we notice and remove the marker.
    - raises=AssertionError: only the failed status check counts as the bug. Any other error
      (no connection, timeout, invalid JSON) still fails the run.
    """
    return pytest.mark.xfail(reason=f"BUG: {reason}", strict=True, raises=AssertionError)
