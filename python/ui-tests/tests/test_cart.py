"""The cart: what is added through the UI is what the cart shows, and it survives a reload."""

import allure
from playwright.sync_api import expect

from data import Product
from pages import InventoryPage

pytestmark = allure.feature("Cart")  # groups the tests in the Allure report (Behaviors tab)


def test_cart_shows_the_added_products_and_removing_works(inventory: InventoryPage):
    chosen = [Product.BACKPACK, Product.ONESIE]
    prices = {product.title: inventory.product(product.title).price_value() for product in chosen}
    inventory.add_to_cart(*(product.title for product in chosen))

    cart = inventory.header.open_cart()

    expect(cart.item_names).to_have_text([product.title for product in chosen])
    for title, price in prices.items():
        item = cart.product(title)
        expect(item.quantity).to_have_text("1")
        assert item.price_value() == price, f"{title}: price in the cart differs from the list"

    cart.remove(Product.BACKPACK.title)
    expect(cart.item_names).to_have_text([Product.ONESIE.title])
    expect(cart.header.cart_badge).to_have_text("1")

    cart.page.reload()
    expect(cart.item_names).to_have_text([Product.ONESIE.title])
