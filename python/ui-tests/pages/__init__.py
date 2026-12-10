"""Page Objects: one class per page, one class per reusable part of a page (components/)."""

from pages.cart_page import CartPage
from pages.checkout_complete_page import CheckoutCompletePage
from pages.checkout_info_page import CheckoutInfoPage
from pages.checkout_overview_page import CheckoutOverviewPage
from pages.inventory_page import InventoryPage, SortOption
from pages.login_page import LoginPage
from pages.product_page import ProductPage

__all__ = [
    "CartPage",
    "CheckoutCompletePage",
    "CheckoutInfoPage",
    "CheckoutOverviewPage",
    "InventoryPage",
    "LoginPage",
    "ProductPage",
    "SortOption",
]
