# API Test Automation: FakeRestAPI (Authors & Books)

[![Python API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/python-api-tests.yml)

Automated API tests for the public demo API [FakeRestAPI](https://fakerestapi.azurewebsites.net/index.html),
written in **Python + pytest**. The scope is the **Authors** and **Books** resources: happy paths,
edge cases and negative cases (not an exhaustive suite).

## Tech stack

| Purpose | Tool |
|---|---|
| Test runner | [pytest](https://docs.pytest.org/) |
| HTTP client | [requests](https://requests.readthedocs.io/) (session, retries, timeouts) |
| Response / request models, contract validation | [pydantic](https://docs.pydantic.dev/) |
| Test data | [Faker](https://faker.readthedocs.io/) + factories |
| Configuration | `.env` files via [python-dotenv](https://pypi.org/project/python-dotenv/) |
| Parallel execution | [pytest-xdist](https://pytest-xdist.readthedocs.io/) |
| Reporting | [Allure Report](https://allurereport.org/) |
| Linting and formatting | [ruff](https://docs.astral.sh/ruff/) |

## Project structure

```
config/                  Settings: where and how to connect
  settings.py            Loads and validates settings (typed, read-only, fail fast)
  environments/dev.env   Values for the "dev" environment (one file per environment)
clients/                 HTTP layer (API Object Model)
  base_client.py         Session, base URL, headers, timeout, retry, logging, Allure steps
  authors_client.py      One method per Authors endpoint
  books_client.py        One method per Books endpoint
models/                  pydantic models of the API's JSON
  base.py                camelCase <-> snake_case, unknown fields are an error
  author.py, book.py     Resources, as described in Swagger
  problem_details.py     Error body for 400 / 404 (RFC 7807)
data/                    Test data
  factories.py           Valid random objects (Faker), free id lookup
  edge_cases.py          Boundary values for parametrized tests
helpers/
  assertions.py          Assertions that print the request and response on failure
tests/
  conftest.py            Fixtures: clients, existing / new author and book
  test_api_health.py     Is the API up at all?
  authors/               GET, POST, PUT, DELETE for Authors
  books/                 GET, POST, PUT, DELETE for Books
  test_book_authors.py   Cross-API test: a real book and its authors
pytest.ini               Markers, parallel run, Allure output, logging
ruff.toml                Lint and format rules
requirements.txt         Pinned direct dependencies
```

Layers only know about the layer below them: **tests -> clients -> BaseClient -> config**.
A test never builds a URL; a client never asserts.

## Getting started

Requirements: Python 3.13. For the HTML report: Node.js (Allure 3).

```powershell
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

Optional local overrides (not committed):

```powershell
Copy-Item .env.example .env
```

## Running the tests

| Command | What it runs |
|---|---|
| `pytest` | Everything, in parallel (4 workers) |
| `pytest -m smoke` | Fast, critical checks |
| `pytest -m regression` | Full functional suite |
| `pytest -m negative` | Invalid input only |
| `pytest -n 0` | One by one (for debugging) |
| `pytest tests/authors -v` | One folder, verbose |

Settings can be overridden from the terminal, e.g. `$env:LOG_LEVEL = "DEBUG"`, or a different
environment with `$env:TEST_ENV = "staging"` (needs `config/environments/staging.env`).

## Allure report

Every run writes raw results to `allure-results/`. To build and open the report:

```powershell
npm install -g allure        # once
allure generate allure-results
allure open allure-report
```

Tests are grouped by feature (Authors / Books) and story (Create, Get, Update, Delete).
Every HTTP request is a step with the request and response attached.

## CI

[`.github/workflows/python-api-tests.yml`](../../.github/workflows/python-api-tests.yml) runs on every push and pull request
that changes `python/api-tests/`, and on demand: ruff, the tests, then the Allure report as an artifact of the run.

## Good practices used

- **API Object Model**: tests say *what* (`get_author(1)`), clients know *how* (URL, headers).
- **Contract validation**: every response is parsed by a pydantic model; a missing, renamed,
  wrongly typed or unknown field fails the test.
- **Independent tests**: each test gets its own data from fixtures; no test depends on another,
  which is what makes parallel execution safe.
- **Factories + edge-case lists**: valid random data by default, one field changed for an edge case.
- **Boundary values**: ids `0`, `-1`, `INT32_MAX` (404) and `"abc"`, `"1.5"`, `INT32_MAX + 1` (400).
- **Clear failures**: assertion messages include method, URL, status and body.
- **Fail fast configuration**: a missing or invalid setting stops the run at start-up.
- **Expected behaviour is documented**: every test that reports a bug says what is expected and
  whether that comes from Swagger or from a REST convention (an assumption).
- **Known bugs are strict xfails**: the run stays green, the bugs stay visible, and a fix is noticed.

## Findings: bugs in the API

The tests check the **expected** behaviour, so these tests fail. The API is a fake one and saves
nothing, which explains most of them.

They are marked as **known bugs** (`@known_bug(...)` in `helpers/markers.py`, a strict `xfail`): a run
reports them as `XFAIL` with the reason and stays green, so CI shows a real regression instead of
being always red. If a bug is fixed, its test passes and is reported as a failure (`XPASS`, strict),
a reminder to remove the marker. Only the failed status check counts as the bug: any other error,
such as no connection, still fails the run.

| Request | Expected | Actual | Basis |
|---|---|---|---|
| POST with an id that already exists | 409 | 200 | REST convention |
| POST with an empty body `{}` | 400 | 200 | Swagger: fields are not nullable |
| POST with an unknown field | 400 | 200 | Swagger: `additionalProperties: false` |
| PUT on an id that does not exist | 404 | 200 | REST convention |
| DELETE on an id that does not exist | 404 | 200 | REST convention |

Each applies to both Authors and Books (10 tests). Expected result of a full run: `48 passed, 10 xfailed`.

Not tested on purpose: PUT with a different id in the URL and in the body. Swagger does not say
whether changing an id is allowed, so the expected result is unclear until the requirement is clarified.

## Notes about this API

- It does not save anything: a POST returns the object, but a GET afterwards does not find it.
- Authors are generated again on every request (between ~570 and ~620 of them), so tests never
  assert an exact count, and a new id is chosen with a safety margin above the highest one.
