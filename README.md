# QA Automation Portfolio

[![API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/api-tests.yml)
[![UI tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/ui-tests.yml)

Two test automation projects in Python, each a complete, standalone framework with its own
dependencies, configuration and README.

| Project | What it tests | Stack | Tests |
|---|---|---|---|
| [api-tests](api-tests/) | [FakeRestAPI](https://fakerestapi.azurewebsites.net/index.html): Authors and Books (REST) | requests, pydantic, Faker, pytest, Allure | 58: 48 pass, 10 report bugs found in the API (strict xfail, see its README) |
| [ui-tests](ui-tests/) | [Sauce Demo](https://www.saucedemo.com/): login, product list, cart, checkout | Playwright, pytest-playwright, Allure | 24 |

## What they show

- **Layered design.** API: tests -> API clients -> base client -> config. UI: tests -> Page Objects
  and components -> Playwright. Tests say *what*, the layer below knows *how*; no assertions in
  clients or pages.
- **Independent tests, safe to run in parallel** (`pytest-xdist`): every test creates or gets its own data.
- **Configuration outside the code**, checked at start-up, with a clear message when something is missing.
- **Contract checks** (API, pydantic models) and **web-first assertions with no sleeps** (UI, Playwright).
- **Readable failures**: request and response in API failures, a Playwright trace of every failed UI test.
- **Allure reports** with steps for both projects.
- **Bugs reported, not hidden**: tests check the expected behaviour; known API bugs are strict xfails,
  so CI stays green, the bugs stay visible, and a fix is noticed.

## Running a project

Each project has its own virtual environment. For example, the UI tests on Windows:

```powershell
cd ui-tests
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
playwright install chromium
Copy-Item .env.example .env
pytest
```

The details (settings, options, reports, design decisions) are in each project's README.

## CI

GitHub Actions runs each project on every push that changes it (and on demand from the Actions tab):
lint, the tests, and the Allure report as a downloadable artifact of the run.
To open both in VS Code, each with its own interpreter, open `qa-automation-portfolio.code-workspace`.
