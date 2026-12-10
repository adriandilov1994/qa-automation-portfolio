"""Edge-case values for parametrized tests. Each list was checked against the real API.

Keeping them here (and not inside the tests) means:
- the test reads as "for every invalid id, expect 400", without a wall of values;
- Authors and Books tests share the same lists.
"""

from data.factories import INT32_MAX

# Valid format, but nothing has this id -> 404 Not Found
NOT_FOUND_IDS = [0, -1, INT32_MAX]

# The API can't even read it as an int32 -> 400 Bad Request
INVALID_IDS = ["abc", "1.5", INT32_MAX + 1]

# Unusual but allowed names: the API must store and return them unchanged.
# A dict, so every case has a readable name in the report: test_...[cyrillic]
# (with a plain list pytest would show [], [Иван], [name5]).
EDGE_CASE_NAMES = {
    "empty": "",
    "single_char": "A",
    "cyrillic": "Иван",
    "apostrophe": "O'Brien",
    "hyphen": "Anne-Marie",
    "255_chars": "x" * 255,
}
