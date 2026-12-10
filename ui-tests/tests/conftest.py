"""Fixtures shared by all tests.

pytest-playwright already gives us `playwright`, `browser`, `new_context`, `context` and `page`:
a new, isolated browser context (like a fresh incognito window) for every test.
Here we adapt them to this project and add fixtures that put a test straight where it needs to start.
"""

from collections.abc import Callable, Iterator
from pathlib import Path

import allure
import pytest
from playwright.sync_api import Browser, BrowserContext, Page, Playwright, expect

from config import Settings, get_settings
from data import Product
from pages import CartPage, InventoryPage, LoginPage

# ---------- Run settings ----------


def pytest_sessionstart(session: pytest.Session) -> None:
    """Runs once before all tests: stops the run with one clear message if the settings are wrong."""
    try:
        get_settings()
    except ValueError as error:
        pytest.exit(f"Invalid configuration: {error}", returncode=pytest.ExitCode.USAGE_ERROR)


@pytest.fixture(scope="session")
def settings() -> Settings:
    return get_settings()


@pytest.fixture(scope="session")
def base_url(settings: Settings) -> str:
    """Overrides the plugin's `base_url`: every context gets it, so tests write page.goto("/inventory.html")."""
    return settings.base_url


@pytest.fixture(scope="session", autouse=True)
def _configure_playwright(playwright: Playwright, settings: Settings) -> None:
    """Project-wide Playwright settings, applied once before the first test."""
    # saucedemo marks its elements with data-test="..." (not the default data-testid),
    # so page.get_by_test_id("login-button") finds data-test="login-button".
    playwright.selectors.set_test_id_attribute("data-test")
    # How long expect(...) keeps retrying before it fails (default 5 s).
    expect.set_options(timeout=settings.timeout_ms)


@pytest.fixture
def new_context(new_context: Callable[..., BrowserContext], settings: Settings) -> Callable[..., BrowserContext]:
    """Wraps the plugin's context factory: every context it creates gets our timeout.

    The plugin's `context` and `page` fixtures use this factory too, so it applies to them as well,
    and the plugin keeps doing its part (tracing, closing the context after the test).
    """

    def create(**kwargs: object) -> BrowserContext:
        context = new_context(**kwargs)
        context.set_default_timeout(settings.timeout_ms)  # for actions (click, fill) and navigation
        return context

    return create


@pytest.hookimpl(wrapper=True)
def pytest_runtest_teardown(item: pytest.Item) -> Iterator[None]:
    """After a failed test, attach its Playwright trace to the Allure report.

    A hook, not a fixture: the plugin saves trace.zip while it tears down its own fixtures, so the file
    exists only after all fixtures are gone. Only failed tests keep a trace (see --tracing in pytest.ini).
    Allure 3 opens this attachment type in the trace viewer right inside the report.
    """
    result = yield
    output_path = item.funcargs.get("output_path")  # the plugin's per-test folder, e.g. test-results/<test>/
    trace = Path(output_path, "trace.zip") if output_path else None
    if trace and trace.exists():
        allure.attach.file(
            trace, name="Playwright trace", attachment_type="application/vnd.allure.playwright-trace", extension="zip"
        )
    return result


# ---------- Login once per run ----------


@pytest.fixture(scope="session")
def auth_state(
    browser: Browser, browser_context_args: dict, settings: Settings, tmp_path_factory: pytest.TempPathFactory
) -> Path:
    """Logs in through the UI once and saves the session (cookies + localStorage) to a file.

    Every test that needs a logged-in user starts from this file instead of typing the login again:
    faster, and the login page is then tested only by the login tests. With `pytest -n auto` every
    worker runs this once.
    Limit: saucedemo's session cookie lives 10 minutes, so a run must finish within that time
    (the whole suite takes well under a minute); a longer suite would refresh this state.
    """
    path = tmp_path_factory.mktemp("auth") / f"{settings.username}.json"
    context = browser.new_context(**browser_context_args)
    try:
        page = context.new_page()
        LoginPage(page).open().login(settings.username, settings.password)
        context.storage_state(path=path)
    finally:
        context.close()
    return path


@pytest.fixture
def logged_in_page(new_context: Callable[..., BrowserContext], auth_state: Path) -> Page:
    """A new, isolated browser context for this test, already logged in."""
    return new_context(storage_state=auth_state).new_page()


# ---------- Where a test starts ----------


@pytest.fixture
def inventory(logged_in_page: Page) -> InventoryPage:
    """Logged in, on the product list."""
    return InventoryPage(logged_in_page).open().wait_until_loaded()


@pytest.fixture
def cart_products() -> list[Product]:
    """The products `cart` puts in the cart. A test can choose others:
    @pytest.mark.parametrize("cart_products", [[Product.ONESIE]])
    """
    return [Product.BACKPACK, Product.BIKE_LIGHT]


@pytest.fixture
def cart(inventory: InventoryPage, cart_products: list[Product]) -> CartPage:
    """Logged in, on the cart page, with `cart_products` in the cart.

    The cart is filled by writing saucedemo's own localStorage entry, not by clicking "Add to cart":
    the UI is used for what a test checks, and setup takes the shortest reliable way.
    Trade-off: this depends on how the site stores the cart; the cart tests check adding through the UI.
    """
    ids = [product.product_id for product in cart_products]
    with allure.step(f"Put in the cart (via localStorage): {', '.join(product.title for product in cart_products)}"):
        inventory.page.evaluate("ids => localStorage.setItem('cart-contents', JSON.stringify(ids))", ids)
        return CartPage(inventory.page).open().wait_until_loaded()
