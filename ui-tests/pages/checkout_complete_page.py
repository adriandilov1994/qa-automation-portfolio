from playwright.sync_api import Page

from pages.base_page import AppPage


class CheckoutCompletePage(AppPage):
    """The confirmation after Finish."""

    PATH = "/checkout-complete.html"

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.confirmation_header = page.get_by_test_id("complete-header")
        self.loaded_marker = self.confirmation_header
