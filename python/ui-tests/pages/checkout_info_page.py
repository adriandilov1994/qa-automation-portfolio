import allure
from playwright.sync_api import Page

from pages.base_page import AppPage
from pages.checkout_overview_page import CheckoutOverviewPage


class CheckoutInfoPage(AppPage):
    """Checkout step 1: the customer's name and postal code."""

    PATH = "/checkout-step-one.html"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.first_name_input = page.get_by_test_id("firstName")
        self.last_name_input = page.get_by_test_id("lastName")
        self.postal_code_input = page.get_by_test_id("postalCode")
        self.continue_button = page.get_by_test_id("continue")
        self.error_message = page.get_by_test_id("error")
        self.loaded_marker = self.continue_button

    def submit_form(self, first_name: str, last_name: str, postal_code: str) -> None:
        """Fill in and submit. For tests that expect a validation error."""
        with allure.step(f'Submit customer details: "{first_name}", "{last_name}", "{postal_code}"'):
            self.first_name_input.fill(first_name)
            self.last_name_input.fill(last_name)
            self.postal_code_input.fill(postal_code)
            self.continue_button.click()

    def continue_to_overview(self, first_name: str, last_name: str, postal_code: str) -> CheckoutOverviewPage:
        self.submit_form(first_name, last_name, postal_code)
        return CheckoutOverviewPage(self.page).wait_until_loaded()
