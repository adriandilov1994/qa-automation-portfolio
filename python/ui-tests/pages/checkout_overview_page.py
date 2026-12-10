from decimal import Decimal

import allure
from playwright.sync_api import Page

from pages.base_page import AppPage
from pages.checkout_complete_page import CheckoutCompletePage
from utils import parse_money


class CheckoutOverviewPage(AppPage):
    """Checkout step 2: the items, the sums and the Finish button."""

    PATH = "/checkout-step-two.html"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.items = page.get_by_test_id("inventory-item")
        self.item_names = self.items.get_by_test_id("inventory-item-name")
        self.subtotal_label = page.get_by_test_id("subtotal-label")
        self.tax_label = page.get_by_test_id("tax-label")
        self.total_label = page.get_by_test_id("total-label")
        self.finish_button = page.get_by_test_id("finish")
        self.loaded_marker = self.finish_button

    def subtotal(self) -> Decimal:
        return parse_money(self.subtotal_label.inner_text())

    def tax(self) -> Decimal:
        return parse_money(self.tax_label.inner_text())

    def total(self) -> Decimal:
        return parse_money(self.total_label.inner_text())

    def finish(self) -> CheckoutCompletePage:
        with allure.step("Finish the order"):
            self.finish_button.click()
            return CheckoutCompletePage(self.page).wait_until_loaded()
