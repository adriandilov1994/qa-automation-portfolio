from enum import StrEnum

import allure
from playwright.sync_api import Page

from pages.base_page import AppPage
from pages.components.product_card import ProductCard
from pages.product_page import ProductPage


class SortOption(StrEnum):
    """Values of the sort dropdown (the <option value="...">), with readable names."""

    NAME_A_TO_Z = "az"
    NAME_Z_TO_A = "za"
    PRICE_LOW_TO_HIGH = "lohi"
    PRICE_HIGH_TO_LOW = "hilo"


class InventoryPage(AppPage):
    """The product list, the first page after login."""

    PATH = "/inventory.html"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.sort_dropdown = page.get_by_test_id("product-sort-container")
        self.items = page.get_by_test_id("inventory-item")
        # All names / prices in page order: give them to expect(...).to_have_text([...]) to check the order.
        self.item_names = self.items.get_by_test_id("inventory-item-name")
        self.item_prices = self.items.get_by_test_id("inventory-item-price")
        self.loaded_marker = self.sort_dropdown

    def product(self, name: str) -> ProductCard:
        """The card of the product with exactly this name."""
        return ProductCard.find(self.items, name)

    def add_to_cart(self, *names: str) -> None:
        with allure.step(f"Add to the cart: {', '.join(names)}"):
            for name in names:
                self.product(name).add_to_cart()

    def sort_by(self, option: SortOption) -> None:
        with allure.step(f"Sort the products: {option.name}"):
            self.sort_dropdown.select_option(option.value)

    def open_product(self, name: str) -> ProductPage:
        with allure.step(f"Open the details of {name}"):
            return self.product(name).open_details()
