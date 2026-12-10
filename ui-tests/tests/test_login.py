"""Login, logout and access to pages behind the login."""

import re

import allure
import pytest
from playwright.sync_api import Page, expect

from config import Settings
from data import User
from pages import CartPage, CheckoutInfoPage, InventoryPage, LoginPage
from pages.base_page import AppPage

pytestmark = allure.feature("Login")  # groups the tests in the Allure report (Behaviors tab)


@pytest.mark.smoke
def test_login_with_valid_credentials_opens_inventory(page: Page, settings: Settings):
    inventory = LoginPage(page).open().login(settings.username, settings.password)

    expect(page).to_have_url(re.compile(r"/inventory\.html$"))
    expect(inventory.title).to_have_text("Products")
    expect(inventory.items).not_to_have_count(0)


@pytest.mark.parametrize(
    ("username", "password", "expected_error"),
    [
        pytest.param(User.LOCKED_OUT, None, "Sorry, this user has been locked out.", id="locked-out-user"),
        pytest.param(User.STANDARD, "wrong_password", "Username and password do not match", id="wrong-password"),
        pytest.param("", None, "Username is required", id="empty-username"),
        pytest.param(User.STANDARD, "", "Password is required", id="empty-password"),
    ],
)
def test_login_is_refused_with_a_clear_error(
    page: Page, settings: Settings, username: str, password: str | None, expected_error: str
):
    login_page = LoginPage(page).open()

    # None = the real password; the case is about something else (e.g. a locked user).
    login_page.submit_credentials(username, settings.password if password is None else password)

    expect(login_page.error_message).to_contain_text(expected_error)
    expect(page).not_to_have_url(re.compile(r"/inventory\.html"))


@pytest.mark.parametrize("protected_page", [InventoryPage, CartPage, CheckoutInfoPage], ids=lambda cls: cls.PATH)
def test_pages_behind_login_cannot_be_opened_without_logging_in(page: Page, protected_page: type[AppPage]):
    protected_page(page).open()

    login_page = LoginPage(page)
    expect(login_page.login_button).to_be_visible()
    expect(login_page.error_message).to_have_text(
        f"Epic sadface: You can only access '{protected_page.PATH}' when you are logged in."
    )


def test_logout_ends_the_session(inventory: InventoryPage):
    login_page = inventory.header.logout()
    expect(login_page.login_button).to_be_visible()

    # The browser's Back button must not bring the user back into the shop.
    inventory.page.go_back()

    expect(login_page.error_message).to_have_text(
        f"Epic sadface: You can only access '{InventoryPage.PATH}' when you are logged in."
    )
    expect(inventory.items).to_have_count(0)
