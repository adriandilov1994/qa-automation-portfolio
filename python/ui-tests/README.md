# Sauce Demo UI tests

[![Python UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-ui-tests.yml)

UI test automation for [saucedemo.com](https://www.saucedemo.com/) (a demo shop built for testing),
written in **Python** with **Playwright** and **pytest**, using the Page Object Model.

About ten scenarios (24 test cases after parametrization) that explore the main areas of the shop:
login, product list, cart and checkout. The goal is a clean, realistic framework, not full coverage.

## Tech stack

| | |
|---|---|
| Browser automation | [Playwright](https://playwright.dev/python/) (sync API) |
| Test runner | pytest + [pytest-playwright](https://github.com/microsoft/playwright-pytest) |
| Parallel runs | pytest-xdist |
| Report | [Allure](https://allurereport.org/) (allure-pytest), with the Playwright trace of every failed test |
| Config | `.env` / environment variables (python-dotenv) |
| Lint and format | ruff |

## Setup

Python 3.12 or newer (developed on 3.13). From this folder (`python/ui-tests/`):

```bash
# 1. Create and activate a virtual environment
python -m venv .venv
.venv\Scripts\activate           # Windows (PowerShell)
source .venv/bin/activate        # Linux / macOS

# 2. Install the dependencies and the browsers
pip install -r requirements.txt
playwright install

# 3. Create your settings file from the template
copy .env.example .env           # Windows
cp .env.example .env             # Linux / macOS
```

## Configuration

Nothing about the environment is hardcoded. Settings come from `.env` or from environment
variables (environment variables win). If a required one is missing, the run stops before
the first test with one message that names it.

| Variable | Required | Default | Meaning |
|---|---|---|---|
| `SAUCE_BASE_URL` | yes | | `https://www.saucedemo.com` |
| `SAUCE_PASSWORD` | yes | | the password of the demo users (shown on the login page) |
| `SAUCE_USERNAME` | no | `standard_user` | the user most tests log in as |
| `SAUCE_TIMEOUT` | no | `10` | seconds that actions and `expect()` wait for an element |

## Running the tests

```bash
pytest                               # all tests, headless Chromium
pytest -m smoke                      # only the most important happy paths
pytest -n auto                       # in parallel, one worker per CPU core
pytest --headed --slowmo 500         # watch the browser
pytest --browser firefox             # or webkit; repeat the option to run on several browsers
pytest -k checkout                   # tests whose name contains "checkout"
```

**Running against the site's deliberately broken users.** Saucedemo has users with built-in bugs.
The same suite run as one of them shows that the tests catch real defects, not only pass:

```bash
SAUCE_USERNAME=problem_user pytest -n auto        # Linux / macOS
$env:SAUCE_USERNAME="problem_user"; pytest -n auto   # Windows PowerShell
```

Sorting that does nothing, a Remove button that does not remove, details of the wrong product,
different prices in the list and in the cart (`visual_user`) are all reported as failures.

## Report and debugging

Every run writes results to `allure-results/`. A failed test also keeps its **Playwright trace**
(`test-results/<test>/trace.zip`) and the trace is attached to the Allure report. The trace has
every step with a DOM snapshot before and after, the network calls and the console, so no
screenshots or videos are recorded.

```bash
# Allure 3 (needs Node.js): opens the report; a failed test's trace opens right inside it
npx allure serve allure-results

# or Allure 2 (needs Java and the Allure CLI): the trace is a downloadable attachment
allure serve allure-results

# open one trace on its own
playwright show-trace test-results/<test>/trace.zip
```

## CI

[`.github/workflows/python-ui-tests.yml`](../../.github/workflows/python-ui-tests.yml) runs on every push and pull request
that changes `python/ui-tests/`, and on demand: ruff, the tests in parallel on Chromium, then the Allure report
(and the traces of failed tests) as artifacts of the run.

## Project structure

```
config/settings.py          settings from .env / environment variables, checked at start
pages/                      Page Objects: one class per page
  base_page.py              open(), wait_until_loaded(), shared rules
  components/header.py      menu, logout, cart icon: on every page behind the login
  components/product_card.py one product: used in the list, the cart, the overview and the details
data/                       users and products as enums, random checkout customer
utils/money.py              "$29.99" -> Decimal
tests/conftest.py           fixtures: settings, login once per run, start on a given page
tests/test_*.py             the tests
```

## Test scenarios

| # | Test | File |
|---|---|---|
| 1 | Valid login opens the product list (smoke) | `test_login.py` |
| 2 | Login is refused with a clear error: locked user, wrong password, empty username, empty password | `test_login.py` |
| 3 | Pages behind the login cannot be opened without logging in (inventory, cart, checkout) | `test_login.py` |
| 4 | Logout ends the session; the browser's Back button does not bring the user back | `test_login.py` |
| 5 | Sorting by name Z-A and by price, both directions | `test_inventory.py` |
| 6 | Add and remove from the list update the cart badge and the button (smoke) | `test_inventory.py` |
| 7 | The details page shows the same name, description and price as the list (every product) | `test_inventory.py` |
| 8 | The cart shows exactly the added products and prices; remove works; the cart survives a reload | `test_cart.py` |
| 9 | Checkout completes an order; item total, tax and total are correct; the cart is emptied (smoke) | `test_checkout.py` |
| 10 | The checkout form requires first name, last name and postal code | `test_checkout.py` |

## Design decisions

- **Page Object Model without assertions in the pages.** A page knows how to reach things and
  offers user actions (`login()`, `checkout()`); the test decides what is correct. An action that
  leads to another page returns that page's object, so a test reads as a user flow.
- **Components by composition.** `Header` and `ProductCard` are used by several pages. A
  `ProductCard` wraps the element of one product and searches only inside it, so one class works
  on four pages.
- **Stable locators.** Elements are found by their `data-test` attribute (`get_by_test_id`) or by
  role and text, never by CSS classes or XPath that change with the design.
- **No sleeps.** Playwright actions wait until an element is actionable, and `expect()` retries until
  the condition is true. After a navigation a page waits for an element only it has
  (`wait_until_loaded`): the site is a single-page app that changes the URL before it draws the page.
- **Login once per run.** A session fixture logs in through the UI once and saves the session
  (`storage_state`); every test gets a new, isolated browser context that starts already logged in.
  The login page is tested by the login tests only.
- **Setup by the shortest reliable path.** The `cart` fixture fills the cart through the site's
  localStorage instead of clicking; the UI is used for what a test checks. Adding through the UI is
  still covered by the list and cart tests.
- **Isolated tests, safe in parallel.** No test depends on another or on shared data, so
  `pytest -n auto` is safe.
- **Expected values come from the page, not from hardcoded data.** The sort test sorts what the page
  showed; prices are compared between pages. A new product or a price change does not break them.
- **Money is `Decimal`**, never float, so sums match to the cent.
- **Allure steps without secrets.** Page actions are Allure steps written with `with allure.step(...)`,
  not the decorator, which would also put every argument (the password too) in the report.

## Assumptions

- **Tax is 8%** of the item total. Observed on the site, not documented anywhere; in a real project
  this would be confirmed with the product owner.
- The demo users and their password are public (listed on the login page), so `.env.example`
  contains them.
- The saved login (`storage_state`) is reused for the whole run. Saucedemo's session cookie lives
  10 minutes; the suite takes well under a minute, so this is not a problem here, but a much longer
  suite would need to refresh the saved state.
