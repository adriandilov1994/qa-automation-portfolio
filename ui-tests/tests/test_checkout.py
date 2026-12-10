"""Checkout: the full purchase and the required fields of the form."""

import re
from dataclasses import replace
from decimal import ROUND_HALF_UP, Decimal

import allure
import pytest
from playwright.sync_api import expect

from data import random_customer
from pages import CartPage

pytestmark = allure.feature("Checkout")  # groups the tests in the Allure report (Behaviors tab)

# Observed on saucedemo (e.g. $29.99 -> tax $2.40). Not documented anywhere: in a real project, confirm with the PO.
TAX_RATE = Decimal("0.08")


@pytest.mark.smoke
def test_checkout_completes_an_order_with_correct_totals(cart: CartPage):
    names = cart.item_names.all_inner_texts()
    prices = [cart.product(name).price_value() for name in names]
    customer = random_customer()

    overview = cart.checkout().continue_to_overview(customer.first_name, customer.last_name, customer.postal_code)

    expect(overview.item_names).to_have_text(names)
    assert overview.subtotal() == sum(prices)
    assert overview.tax() == (overview.subtotal() * TAX_RATE).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP)
    assert overview.total() == overview.subtotal() + overview.tax()

    complete = overview.finish()

    expect(complete.confirmation_header).to_have_text("Thank you for your order!")
    expect(complete.header.cart_badge).to_be_hidden()  # the cart is emptied after the order


@pytest.mark.parametrize(
    ("empty_field", "expected_error"),
    [
        ("first_name", "Error: First Name is required"),
        ("last_name", "Error: Last Name is required"),
        ("postal_code", "Error: Postal Code is required"),
    ],
)
def test_checkout_form_requires_every_field(cart: CartPage, empty_field: str, expected_error: str):
    customer = replace(random_customer(), **{empty_field: ""})
    info = cart.checkout()

    info.submit_form(customer.first_name, customer.last_name, customer.postal_code)

    expect(info.error_message).to_have_text(expected_error)
    expect(info.page).to_have_url(re.compile(re.escape(info.PATH) + "$"))
