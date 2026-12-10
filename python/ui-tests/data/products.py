from enum import Enum


class Product(Enum):
    """Products of the demo shop: the id saucedemo uses internally and the name shown on the page.

    Prices are left out on purpose: tests compare the price on one page with the price on another,
    so a price change on the site does not break them.
    """

    BACKPACK = (4, "Sauce Labs Backpack")
    BIKE_LIGHT = (0, "Sauce Labs Bike Light")
    BOLT_T_SHIRT = (1, "Sauce Labs Bolt T-Shirt")
    FLEECE_JACKET = (5, "Sauce Labs Fleece Jacket")
    ONESIE = (2, "Sauce Labs Onesie")
    RED_T_SHIRT = (3, "Test.allTheThings() T-Shirt (Red)")

    def __init__(self, product_id: int, title: str) -> None:
        self.product_id = product_id
        self.title = title
