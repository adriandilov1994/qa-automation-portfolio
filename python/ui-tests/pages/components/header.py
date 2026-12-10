"""The header on every page behind the login: menu (burger) and cart icon."""

from __future__ import annotations

from typing import TYPE_CHECKING

import allure
from playwright.sync_api import Page

if TYPE_CHECKING:  # only for type hints; a real import here would be circular (pages import the header)
    from pages.cart_page import CartPage
    from pages.login_page import LoginPage


class Header:
    def __init__(self, page: Page) -> None:
        self.page = page
        self.menu_button = page.get_by_role("button", name="Open Menu")
        self.logout_link = page.get_by_test_id("logout-sidebar-link")
        self.cart_link = page.get_by_test_id("shopping-cart-link")
        # Only present when the cart is not empty; an empty cart has no badge at all.
        self.cart_badge = page.get_by_test_id("shopping-cart-badge")

    def logout(self) -> LoginPage:
        from pages.login_page import LoginPage

        with allure.step("Log out"):
            self.menu_button.click()
            # No wait for the menu animation: click() waits until the link is visible, stable and enabled.
            self.logout_link.click()
            return LoginPage(self.page).wait_until_loaded()

    def open_cart(self) -> CartPage:
        from pages.cart_page import CartPage

        with allure.step("Open the cart"):
            self.cart_link.click()
            return CartPage(self.page).wait_until_loaded()
