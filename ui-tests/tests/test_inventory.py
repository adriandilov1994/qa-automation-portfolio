"""The product list: sorting, adding to the cart, product details."""

from decimal import Decimal

import allure
import pytest
from playwright.sync_api import expect

from data import Product
from pages import InventoryPage, SortOption
from utils import parse_money

pytestmark = allure.feature("Product list")  # groups the tests in the Allure report (Behaviors tab)


@pytest.mark.parametrize("option", [SortOption.NAME_Z_TO_A, SortOption.PRICE_LOW_TO_HIGH, SortOption.PRICE_HIGH_TO_LOW])
def test_sorting_orders_the_products(inventory: InventoryPage, option: SortOption):
    # The expected order is computed from what the page shows, not hardcoded: new products don't break the test.
    names = inventory.item_names.all_inner_texts()
    prices = inventory.item_prices.all_inner_texts()

    inventory.sort_by(option)

    if option is SortOption.NAME_Z_TO_A:
        expect(inventory.item_names).to_have_text(sorted(names, reverse=True))
    else:
        # Prices only: two products with the same price may come in either order.
        descending = option is SortOption.PRICE_HIGH_TO_LOW
        expect(inventory.item_prices).to_have_text(sorted(prices, key=parse_money, reverse=descending))


@pytest.mark.smoke
def test_add_and_remove_from_the_list_updates_the_cart_badge(inventory: InventoryPage):
    backpack = inventory.product(Product.BACKPACK.title)
    onesie = inventory.product(Product.ONESIE.title)

    backpack.add_to_cart()
    onesie.add_to_cart()
    expect(inventory.header.cart_badge).to_have_text("2")
    expect(backpack.remove_button).to_be_visible()
    expect(onesie.remove_button).to_be_visible()

    backpack.remove()
    expect(inventory.header.cart_badge).to_have_text("1")
    expect(backpack.add_button).to_be_visible()

    onesie.remove()
    expect(inventory.header.cart_badge).to_be_hidden()  # an empty cart shows no badge, not "0"


@pytest.mark.parametrize("product", list(Product), ids=lambda product: product.name.lower())
def test_product_details_match_the_list(inventory: InventoryPage, product: Product):
    card = inventory.product(product.title)
    description = card.description.inner_text()
    price: Decimal = card.price_value()

    details = card.open_details().product

    expect(details.name).to_have_text(product.title)
    expect(details.description).to_have_text(description)
    assert details.price_value() == price
