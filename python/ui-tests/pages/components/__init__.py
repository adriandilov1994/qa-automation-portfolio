"""Components: parts that appear on several pages. A page object has them; it does not inherit them."""

from pages.components.header import Header
from pages.components.product_card import ProductCard

__all__ = ["Header", "ProductCard"]
