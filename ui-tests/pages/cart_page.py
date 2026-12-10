import allure
from playwright.sync_api import Page

from pages.base_page import AppPage
from pages.checkout_info_page import CheckoutInfoPage
from pages.components.product_card import ProductCard


class CartPage(AppPage):
    PATH = "/cart.html"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.items = page.get_by_test_id("inventory-item")
        self.item_names = self.items.get_by_test_id("inventory-item-name")
        self.checkout_button = page.get_by_test_id("checkout")
        self.loaded_marker = self.checkout_button

    def product(self, name: str) -> ProductCard:
        return ProductCard.find(self.items, name)

    def remove(self, name: str) -> None:
        with allure.step(f"Remove {name} from the cart"):
            self.product(name).remove()

    def checkout(self) -> CheckoutInfoPage:
        with allure.step("Go to checkout"):
            self.checkout_button.click()
            return CheckoutInfoPage(self.page).wait_until_loaded()
