"""One product in a list: on the inventory, in the cart, and on the checkout overview."""

from __future__ import annotations

from decimal import Decimal
from typing import TYPE_CHECKING

import allure
from playwright.sync_api import Locator

from utils import parse_money

if TYPE_CHECKING:
    from pages.product_page import ProductPage


class ProductCard:
    """Wraps the root element of one product; every locator is searched only inside it.

    That is why the same class works on four pages (list, details, cart, checkout overview): the button
    is found by its role and text ("Add to cart" / "Remove") inside this card, not by its data-test
    value, which differs per page.
    """

    @classmethod
    def find(cls, items: Locator, name: str) -> ProductCard:
        """The card among `items` whose product name is exactly `name`.

        The name is matched only in the name element, so a description that mentions another
        product can never select the wrong card.
        """
        page = items.page
        name_element = page.get_by_test_id("inventory-item-name").and_(page.get_by_text(name, exact=True))
        return cls(items.filter(has=name_element))

    def __init__(self, root: Locator) -> None:
        self.root = root
        self.name = root.get_by_test_id("inventory-item-name")
        self.description = root.get_by_test_id("inventory-item-desc")
        self.price = root.get_by_test_id("inventory-item-price")
        self.quantity = root.get_by_test_id("item-quantity")  # only in the cart and the overview
        self.add_button = root.get_by_role("button", name="Add to cart")
        self.remove_button = root.get_by_role("button", name="Remove")

    def add_to_cart(self) -> None:
        self.add_button.click()

    def remove(self) -> None:
        self.remove_button.click()

    def open_details(self) -> ProductPage:
        from pages.product_page import ProductPage

        with allure.step("Open the product details"):
            self.name.click()
            return ProductPage(self.root.page).wait_until_loaded()

    def price_value(self) -> Decimal:
        return parse_money(self.price.inner_text())
