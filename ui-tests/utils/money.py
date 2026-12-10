"""Turns prices shown on the page into numbers."""

import re
from decimal import Decimal

_AMOUNT = re.compile(r"\$(\d+(?:\.\d{1,2})?)")


def parse_money(text: str) -> Decimal:
    """'$29.99' or 'Item total: $29.99' -> Decimal('29.99').

    Decimal, not float: 0.1 + 0.2 == 0.30000000000000004 as float, so sums of prices would not match.
    """
    match = _AMOUNT.search(text)
    if match is None:
        raise ValueError(f"No $ amount in {text!r}")
    return Decimal(match.group(1))
