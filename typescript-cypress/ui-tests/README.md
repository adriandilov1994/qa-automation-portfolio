# Sauce Demo UI tests, Cypress + TypeScript

[![TypeScript + Cypress UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-ui-tests.yml)

UI test automation for [saucedemo.com](https://www.saucedemo.com/) (a demo shop built for testing),
written in **TypeScript** with **Cypress**, using the Page Object Model.
It is the same suite as [python/ui-tests](../../python/ui-tests/), built in a different stack.

About ten scenarios (24 test cases after data-driven expansion) that explore the main areas of the shop:
login, product list, cart and checkout. The goal is a clean, realistic framework, not full coverage.

## Tech stack

|                                    |                                                                                              |
| ---------------------------------- | -------------------------------------------------------------------------------------------- |
| Browser automation and test runner | [Cypress](https://www.cypress.io/) 16, Mocha syntax                                          |
| Language                           | TypeScript (strict)                                                                          |
| Test data                          | [Faker](https://fakerjs.dev/)                                                                |
| Tags                               | [@cypress/grep](https://github.com/cypress-io/cypress/tree/develop/npm/grep)                 |
| Report                             | [Allure](https://allurereport.org/) (allure-cypress), with a screenshot of every failed test |
| Config                             | `.env` / environment variables                                                               |
| Lint and format                    | ESLint (typescript-eslint, eslint-plugin-cypress), Prettier, `tsc`                           |

## Setup

Node.js 22 or newer. From this folder (`typescript-cypress/ui-tests/`):

```bash
# 1. Install the dependencies (this also downloads the Cypress app)
npm ci

# 2. Create your settings file from the template
copy .env.example .env           # Windows
cp .env.example .env             # Linux / macOS
```

## Configuration

Nothing about the environment is hardcoded. Settings come from `.env` or from environment
variables (environment variables win). If a required one is missing, the run stops before
the first test with one message that names it.

| Variable         | Required | Default         | Meaning                                                  |
| ---------------- | -------- | --------------- | -------------------------------------------------------- |
| `SAUCE_BASE_URL` | yes      |                 | `https://www.saucedemo.com`                              |
| `SAUCE_PASSWORD` | yes      |                 | the password of the demo users (shown on the login page) |
| `SAUCE_USERNAME` | no       | `standard_user` | the user most tests log in as                            |
| `SAUCE_TIMEOUT`  | no       | `10`            | seconds that commands and assertions wait for an element |

The password is passed to the tests as a Cypress secret (`cy.env()`), not as a public value, and is
typed with `{ log: false }`, so it never shows in the command log or in the Allure report.

## Running the tests

```bash
npm test                              # all tests, headless (Electron)
npm run test:smoke                    # only the most important happy paths
npm run test:chrome                   # or test:firefox, if that browser is installed
npm run cy:open                       # the Cypress app: watch the tests, time-travel through every step
npx cypress run --spec cypress/e2e/checkout.cy.ts   # one file
npm run lint && npm run typecheck     # ESLint + Prettier, TypeScript
```

**Running against the site's deliberately broken users.** Saucedemo has users with built-in bugs.
The same suite run as one of them shows that the tests catch real defects, not only pass:

```bash
SAUCE_USERNAME=problem_user npm test                 # Linux / macOS
$env:SAUCE_USERNAME="problem_user"; npm test         # Windows PowerShell
```

With `problem_user`, 13 of the 24 tests fail: sorting that does nothing, a Remove button that does not
remove, details of the wrong product, a checkout form that can't be completed.

## Report and debugging

Every run writes results to `allure-results/`. A failed test also keeps a **screenshot**
(`cypress/screenshots/`), attached to its test in the Allure report. Every Cypress command is a step in
the report, grouped under user actions ("Log in", "Add to the cart: ...").

```bash
npm run report        # builds and opens the Allure report
```

For deeper debugging, `npm run cy:open` runs a test in the Cypress app: every command can be clicked to
see the page as it was at that moment.

## CI

[`.github/workflows/typescript-cypress-ui-tests.yml`](../../.github/workflows/typescript-cypress-ui-tests.yml)
runs on every push and pull request that changes `typescript-cypress/ui-tests/`, and on demand: ESLint,
Prettier and `tsc`, the tests in Chrome, then the Allure report (and the screenshots of failed tests) as
artifacts of the run.

## Project structure

```
config/settings.ts               settings from .env / environment variables, checked at start
cypress.config.ts                Cypress settings built from config/settings.ts; plugins (grep, Allure)
cypress/support/
  e2e.ts                         runs before every spec: custom command, grep, Allure
  commands.ts                    cy.getByTestId(): find an element by its data-test attribute
  start.ts                       where a test starts: login once (cy.session), product list, filled cart
  pages/                         Page Objects: one class per page
    base-page.ts                 open(), waitUntilLoaded(), shared rules
    components/header.ts         menu, logout, cart icon: on every page behind the login
    components/product-card.ts   one product: used in the list, the cart, the overview and the details
    registry.ts                  lets components return pages without a circular import
  data/                          users and products as constants, random checkout customer
  utils/money.ts                 "$29.99" -> 2999 cents
  utils/report.ts                Allure steps and features
cypress/e2e/*.cy.ts              the tests
```

## Test scenarios

| #   | Test                                                                                             | File              |
| --- | ------------------------------------------------------------------------------------------------ | ----------------- |
| 1   | Valid login opens the product list (smoke)                                                       | `login.cy.ts`     |
| 2   | Login is refused with a clear error: locked user, wrong password, empty username, empty password | `login.cy.ts`     |
| 3   | Pages behind the login cannot be opened without logging in (inventory, cart, checkout)           | `login.cy.ts`     |
| 4   | Logout ends the session; the browser's Back button does not bring the user back                  | `login.cy.ts`     |
| 5   | Sorting by name Z-A and by price, both directions                                                | `inventory.cy.ts` |
| 6   | Add and remove from the list update the cart badge and the button (smoke)                        | `inventory.cy.ts` |
| 7   | The details page shows the same name, description and price as the list (every product)          | `inventory.cy.ts` |
| 8   | The cart shows exactly the added products and prices; remove works; the cart survives a reload   | `cart.cy.ts`      |
| 9   | Checkout completes an order; item total, tax and total are correct; the cart is emptied (smoke)  | `checkout.cy.ts`  |
| 10  | The checkout form requires first name, last name and postal code                                 | `checkout.cy.ts`  |

## Design decisions

- **Page Object Model without assertions in the pages.** A page knows how to reach things and
  offers user actions (`login()`, `checkout()`); the test decides what is correct. An action that
  leads to another page returns that page's object, so a test reads as a user flow.
- **Elements are getters**, so every use runs a fresh Cypress query that retries until the element is there.
- **Components by composition.** `Header` and `ProductCard` are used by several pages. A
  `ProductCard` wraps the element of one product and searches only inside it, so one class works
  on four pages.
- **Stable locators.** Elements are found by their `data-test` attribute (`cy.getByTestId`) or by
  text, never by CSS classes or XPath that change with the design.
- **No fixed waits.** Cypress commands and `should()` retry until the condition is true. After a
  navigation a page waits for an element only it has (`waitUntilLoaded`): the site is a single-page app
  that changes the URL before it draws the page. ESLint forbids `cy.wait(<ms>)`.
- **Login once per run.** `cy.session` logs in through the UI once and restores the session in every
  test that needs it (`cacheAcrossSpecs`); `validate()` logs in again if the session has expired.
  The login page is tested by the login tests only.
- **Setup by the shortest reliable path.** `startOnCart()` fills the cart through the site's
  localStorage instead of clicking; the UI is used for what a test checks. Adding through the UI is
  still covered by the list and cart tests.
- **Isolated tests.** Cypress resets cookies, storage and the page before every test; no test depends
  on another or on shared data.
- **Expected values come from the page, not from hardcoded data.** The sort test sorts what the page
  showed; prices are compared between pages. A new product or a price change does not break them.
- **Money is whole cents**, never a float of dollars, so sums match exactly.
- **No secrets in the report.** The password is a Cypress secret and is typed with `log: false`.

## Assumptions

- **Tax is 8%** of the item total. Observed on the site, not documented anywhere; in a real project
  this would be confirmed with the product owner.
- The demo users and their password are public (listed on the login page), so `.env.example`
  contains them.
- saucedemo answers every page except `/` with HTTP 404 and then draws it in the browser, so
  `cy.visit` is told not to fail on that status.
