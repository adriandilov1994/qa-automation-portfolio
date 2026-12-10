# Sauce Demo UI tests, Java + Selenium

[![Java UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-ui-tests.yml)

UI test automation for [saucedemo.com](https://www.saucedemo.com/) (a demo shop built for testing),
written in **Java** with **Selenium WebDriver** and **JUnit 5**, using the Page Object Model.
It is the Java version of [python/ui-tests](../../python/ui-tests/): the same ten scenarios.

About ten scenarios (24 test cases after parameterization) that explore the main areas of the shop:
login, product list, cart and checkout. The goal is a clean, realistic framework, not full coverage.

## Tech stack

| | |
|---|---|
| Language, build | Java 21, Maven |
| Browser automation | [Selenium WebDriver 4](https://www.selenium.dev/) (Selenium Manager gets the driver) |
| Test runner | [JUnit 5 (Jupiter)](https://junit.org/): extensions, parameterized tests, parallel execution |
| Assertions and waits | [AssertJ](https://assertj.github.io/doc/), `WebDriverWait`, [Awaitility](http://www.awaitility.org/) |
| Report | [Allure](https://allurereport.org/) (allure-jupiter), with a screenshot and the page HTML of every failed test |
| Config | `.env` / environment variables / `-D` system properties |
| Formatting | [Spotless](https://github.com/diffplug/spotless) with palantir-java-format |

## Setup

JDK 21 and Maven 3.9+, and Chrome (or Firefox / Edge). No driver to install: Selenium Manager downloads
the one that matches the browser. From this folder (`java-selenium/ui-tests/`):

```bash
copy .env.example .env           # Windows
cp .env.example .env             # Linux / macOS
mvn test
```

## Configuration

Nothing about the environment is hardcoded. Settings come from `.env`, environment variables or
`-DNAME=value` (in that order, a later one wins). If a required one is missing, the run stops with
one message that names it.

| Variable | Required | Default | Meaning |
|---|---|---|---|
| `SAUCE_BASE_URL` | yes | | `https://www.saucedemo.com` |
| `SAUCE_PASSWORD` | yes | | the password of the demo users (shown on the login page) |
| `SAUCE_USERNAME` | no | `standard_user` | the user most tests log in as |
| `SAUCE_TIMEOUT` | no | `10` | seconds that waits (pages, elements, assertions) wait before failing |
| `BROWSER` | no | `chrome` | `chrome`, `firefox` or `edge` |
| `HEADLESS` | no | `true` | `false` shows the browser window |

## Running the tests

```bash
mvn test                                    # all tests, headless Chrome, 4 in parallel
mvn test -Dgroups=smoke                     # only the most important happy paths
mvn test -DHEADLESS=false                   # watch the browser
mvn test -DBROWSER=firefox                  # another browser
mvn test -Dtest=CheckoutTest                # one class
mvn test -Djunit.jupiter.execution.parallel.enabled=false   # one by one
mvn spotless:check                          # formatting check (mvn spotless:apply fixes it)
```

**Running against the site's deliberately broken users.** Saucedemo has users with built-in bugs.
The same suite run as one of them shows that the tests catch real defects, not only pass:

```bash
mvn test -DSAUCE_USERNAME=problem_user
```

Sorting that does nothing, a Remove button that does not remove, details of the wrong product and a
checkout form that loses what was typed are all reported as failures (13 of 24 tests fail).

## Report and debugging

Every run writes results to `target/allure-results/`. A failed test gets a **screenshot** and the
**page HTML** attached to its Allure result; the screenshot is also saved to `target/screenshots/`.
Every page action is an Allure step, so the report reads like a manual test case.

```bash
npx allure serve target/allure-results     # Allure 3, needs Node.js
# or: allure serve target/allure-results   # Allure CLI
```

## CI

[`.github/workflows/java-selenium-ui-tests.yml`](../../.github/workflows/java-selenium-ui-tests.yml) runs on every
push and pull request that changes `java-selenium/ui-tests/`, and on demand: the formatting check, the tests
in parallel on headless Chrome, then the Allure report (and the screenshots of failed tests) as artifacts of the run.

## Project structure

```
src/test/java/io/github/adriandilov1994/ui/
  config/Settings.java        settings from .env / environment / -D, checked at start
  driver/DriverFactory.java   starts Chrome, Firefox or Edge (headless, window size, no password pop-ups)
  pages/                      Page Objects: one class per page
    Ui.java                   click / type / text with explicit waits, data-test locators
    BasePage.java             open(), waitUntilLoaded(), shared rules
    components/Header.java    menu, logout, cart icon: on every page behind the login
    components/ProductCard    one product: used in the list, the cart, the overview and the details
  data/                       users and products as enums, random checkout customer
  utils/Money.java            "$29.99" -> BigDecimal
  support/
    BrowserExtension.java     a browser per test; WebDriver / InventoryPage / CartPage parameters;
                              screenshot on failure
    LoginSession.java         login once per run, session cookies reused by every test
    Eventually.java           assertions retried until they pass (no sleeps)
  tests/                      the tests
src/test/resources/junit-platform.properties   parallel execution (4 browsers)
```

## Test scenarios

| # | Test | Class |
|---|---|---|
| 1 | Valid login opens the product list (smoke) | `LoginTest` |
| 2 | Login is refused with a clear error: locked user, wrong password, empty username, empty password | `LoginTest` |
| 3 | Pages behind the login cannot be opened without logging in (inventory, cart, checkout) | `LoginTest` |
| 4 | Logout ends the session; the browser's Back button does not bring the user back | `LoginTest` |
| 5 | Sorting by name Z-A and by price, both directions | `InventoryTest` |
| 6 | Add and remove from the list update the cart badge and the button (smoke) | `InventoryTest` |
| 7 | The details page shows the same name, description and price as the list (every product) | `InventoryTest` |
| 8 | The cart shows exactly the added products and prices; remove works; the cart survives a reload | `CartTest` |
| 9 | Checkout completes an order; item total, tax and total are correct; the cart is emptied (smoke) | `CheckoutTest` |
| 10 | The checkout form requires first name, last name and postal code | `CheckoutTest` |

## Design decisions

- **Page Object Model without assertions in the pages.** A page knows how to reach things and offers
  user actions (`login()`, `checkout()`); the test decides what is correct. An action that leads to
  another page returns that page's object, so a test reads as a user flow.
- **Locators, not stored elements.** Pages keep `By` locators and find the element again every time,
  so a React redraw never leaves a stale element behind.
- **Components by composition.** `Header` and `ProductCard` are used by several pages. A `ProductCard`
  knows its root and searches only inside it (`ByChained`), so one class works on four pages.
- **Stable locators.** Elements are found by their `data-test` attribute or by button text, never by
  CSS classes or long XPaths that change with the design.
- **Explicit waits, no sleeps, no implicit wait.** Actions wait until an element is visible and
  enabled (`WebDriverWait`), and a click that something covers is retried. After a navigation a page
  waits for its URL and for an element only it has: the site is a single-page app that changes the URL
  before it draws the page. Checks of a state that changes after a click use `eventually(...)`
  (Awaitility), which retries the AssertJ assertion until it passes.
- **Fixtures as parameters.** A test asks for `InventoryPage inventory` or `CartPage cart` and the
  JUnit extension starts a browser and puts it there; the browser is closed after the test.
- **Login once per run.** The first test that needs it logs in through the UI and keeps the session
  cookies; every test gets a new, isolated browser that starts with them. The login page is tested by
  the login tests only.
- **Setup by the shortest reliable path.** The `CartPage` parameter fills the cart through the site's
  localStorage instead of clicking; the UI is used for what a test checks. Adding through the UI is
  still covered by the list and cart tests.
- **Isolated tests, safe in parallel.** No test depends on another or on shared data.
- **Expected values come from the page, not from hardcoded data.** The sort test sorts what the page
  showed; prices are compared between pages. A new product or a price change does not break them.
- **Money is `BigDecimal`**, never double, so sums match to the cent.
- **Allure steps without secrets.** Step names are written by hand (`Allure.step("Log in as ...")`),
  so the password never appears in the report.

## Assumptions

- **Tax is 8%** of the item total. Observed on the site, not documented anywhere; in a real project
  this would be confirmed with the product owner.
- The demo users and their password are public (listed on the login page), so `.env.example`
  contains them.
- The saved login cookies are reused for the whole run. Saucedemo's session cookie lives 10 minutes;
  the suite takes well under a minute, so this is not a problem here, but a much longer suite would
  need to log in again.
