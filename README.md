# QA Automation Portfolio

The same two test suites built in several stacks, to show the same testing approach in each:

- **API tests** for [FakeRestAPI](https://fakerestapi.azurewebsites.net/index.html): Authors and Books (REST)
- **UI tests** for [Sauce Demo](https://www.saucedemo.com/): login, product list, cart, checkout

Every project is a complete, standalone framework with its own dependencies, configuration, README and CI.

| Stack | Project | Tools | CI |
|---|---|---|---|
| Python | [python/api-tests](python/api-tests/) | requests, pydantic, Faker, pytest, Allure | [![Python API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-api-tests.yml) |
| Python | [python/ui-tests](python/ui-tests/) | Playwright, pytest-playwright, Allure | [![Python UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-ui-tests.yml) |
| TypeScript | [typescript-cypress/api-tests](typescript-cypress/api-tests/) | Cypress (`cy.request`), zod, Faker, Allure | [![TypeScript + Cypress API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-api-tests.yml) |
| TypeScript | [typescript-cypress/ui-tests](typescript-cypress/ui-tests/) | Cypress, cy.session, Allure | [![TypeScript + Cypress UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-ui-tests.yml) |
| Java | [java-selenium/api-tests](java-selenium/api-tests/) | REST Assured, Jackson, JUnit 5, AssertJ, Allure | [![Java API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-api-tests.yml) |
| Java | [java-selenium/ui-tests](java-selenium/ui-tests/) | Selenium WebDriver, JUnit 5, AssertJ, Awaitility, Allure | [![Java UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-ui-tests.yml) |

## What they show

- **Layered design.** API: tests -> API clients -> base client -> config. UI: tests -> Page Objects
  and components -> browser driver. Tests say *what*, the layer below knows *how*; no assertions in
  clients or pages.
- **Independent tests, safe to run in parallel**: every test creates or gets its own data.
- **Configuration outside the code**, checked at start-up, with a clear message when something is missing.
- **Contract checks** (API) and **waiting on conditions, never fixed sleeps** (UI).
- **Readable failures**: request and response in API failures, a trace or screenshot of failed UI tests.
- **Allure reports** with steps, built in CI and kept as an artifact of every run.
- **Bugs reported, not hidden**: tests check the expected behaviour; known API bugs are marked as
  expected failures (strict), so CI stays green, the bugs stay visible, and a fix is noticed.

## Running a project

Each project is run from its own folder; its README has the setup. For example, the Python UI tests on Windows:

```powershell
cd python/ui-tests
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
playwright install chromium
Copy-Item .env.example .env
pytest
```

To open the Python projects in VS Code, each with its own interpreter, open `qa-automation-portfolio.code-workspace`.

## CI

GitHub Actions runs each project on every push that changes it (and on demand from the Actions tab):
lint, the tests, and the Allure report as a downloadable artifact of the run.
