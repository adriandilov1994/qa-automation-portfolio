from enum import StrEnum


class User(StrEnum):
    """The demo users saucedemo lists on its login page. All of them use the same password (SAUCE_PASSWORD)."""

    STANDARD = "standard_user"
    LOCKED_OUT = "locked_out_user"  # the login is refused
    PROBLEM = "problem_user"  # the site has deliberate bugs for this user
    PERFORMANCE_GLITCH = "performance_glitch_user"  # the login is slow
    ERROR = "error_user"
    VISUAL = "visual_user"
