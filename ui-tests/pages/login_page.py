import allure
from playwright.sync_api import Page

from pages.base_page import BasePage
from pages.inventory_page import InventoryPage


class LoginPage(BasePage):
    PATH = "/"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.username_input = page.get_by_test_id("username")
        self.password_input = page.get_by_test_id("password")
        self.login_button = page.get_by_test_id("login-button")
        self.error_message = page.get_by_test_id("error")
        self.loaded_marker = self.login_button

    def submit_credentials(self, username: str, password: str) -> None:
        """Fill in and submit the form. For tests that expect the login to fail."""
        with allure.step(f'Submit the login form as "{username}"'):
            self.username_input.fill(username)
            self.password_input.fill(password)
            self.login_button.click()

    def login(self, username: str, password: str) -> InventoryPage:
        """Log in a user who is expected to get in."""
        with allure.step(f'Log in as "{username}"'):
            self.submit_credentials(username, password)
            return InventoryPage(self.page).wait_until_loaded()
