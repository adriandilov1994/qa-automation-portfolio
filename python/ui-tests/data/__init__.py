"""Test data: named constants instead of strings scattered over the tests, and factories for random data."""

from data.customers import Customer, random_customer
from data.products import Product
from data.users import User

__all__ = ["Customer", "Product", "User", "random_customer"]
