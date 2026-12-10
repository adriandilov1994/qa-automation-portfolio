from __future__ import annotations

from typing import TYPE_CHECKING

import allure
from playwright.sync_api import Page

from pages.base_page import AppPage
from pages.components.product_card import ProductCard

if TYPE_CHECKING:
    from pages.inventory_page import InventoryPage


class ProductPage(AppPage):
    """Details of one product (inventory-item.html?id=N)."""

    PATH = "/inventory-item.html"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        # The details use the same data-test values as a card in the list, so the component is reused.
        self.product = ProductCard(page.get_by_test_id("inventory-item"))
        self.back_button = page.get_by_test_id("back-to-products")
        self.loaded_marker = self.back_button

    def back_to_products(self) -> InventoryPage:
        from pages.inventory_page import InventoryPage

        with allure.step("Back to the products"):
            self.back_button.click()
            return InventoryPage(self.page).wait_until_loaded()
