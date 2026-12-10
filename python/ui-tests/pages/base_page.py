"""What every page has in common."""

import re
from typing import Self

import allure
from playwright.sync_api import Locator, Page

from pages.components.header import Header


class BasePage:
    """Base of all pages.

    Rules for every page object in this project:
    - Locators are attributes, created once in __init__. A Playwright locator is lazy: it does not
      search the page until it is used, so creating it early is free and always finds the current element.
    - Methods are user actions ("add to cart", "checkout"), not clicks on CSS selectors.
    - An action that leads to another page returns that page's object, so a test reads as a flow,
      and waits until that page is shown (wait_until_loaded), so the next step never runs against the old one.
    - No assertions here. The page says HOW to reach things; the test decides WHAT is correct.
    - User actions are Allure steps (`with allure.step(...)`), so the report reads like a manual test case.
      The `with` form, not the @allure.step decorator: the decorator also puts every argument in the
      report, the password included.
    """

    PATH = "/"  # relative to base_url; each page overrides it

    def __init__(self, page: Page) -> None:
        self.page = page
        # An element only this page has (not the page we come from); each page sets its own.
        self.loaded_marker: Locator = page.locator("body")

    def open(self) -> Self:
        """Go straight to this page by its URL (base_url comes from the settings)."""
        with allure.step(f"Open {self.PATH}"):
            self.page.goto(self.PATH)
        return self

    def wait_until_loaded(self) -> Self:
        """Wait until the browser shows this page.

        The URL alone is not enough: saucedemo is a single-page (React) app, it changes the URL first
        and draws the new page a moment later. So we also wait for an element that only this page has.
        """
        self.page.wait_for_url(re.compile(re.escape(self.PATH) + r"(\?.*)?$"))
        self.loaded_marker.wait_for()  # waits until it is visible
        return self


class AppPage(BasePage):
    """A page behind the login: it has the header with the menu and the cart, and a page title."""

    def __init__(self, page: Page) -> None:
        super().__init__(page)
        self.header = Header(page)
        self.title = page.get_by_test_id("title")
