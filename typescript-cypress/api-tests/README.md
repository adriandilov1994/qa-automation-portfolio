# API Test Automation: FakeRestAPI (Authors & Books), Cypress + TypeScript

[![TypeScript + Cypress API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/typescript-cypress-api-tests.yml)

Automated API tests for the public demo API [FakeRestAPI](https://fakerestapi.azurewebsites.net/index.html),
written in **TypeScript** with **Cypress** (`cy.request`). The scope is the **Authors** and **Books**
resources: happy paths, edge cases and negative cases (not an exhaustive suite).
It is the same suite as [python/api-tests](../../python/api-tests/), built in a different stack.

## Tech stack

| Purpose                   | Tool                                                                         |
| ------------------------- | ---------------------------------------------------------------------------- |
| Test runner, HTTP         | [Cypress](https://www.cypress.io/) 16 (`cy.request`), Mocha syntax           |
| Language                  | TypeScript (strict)                                                          |
| Contract validation       | [zod](https://zod.dev/) schemas (unknown fields are an error)                |
| Test data                 | [Faker](https://fakerjs.dev/) + factories                                    |
| Configuration             | `.env` files, read with Node's own `util.parseEnv`                           |
| Tags (smoke, negative...) | [@cypress/grep](https://github.com/cypress-io/cypress/tree/develop/npm/grep) |
| Reporting                 | [Allure Report](https://allurereport.org/) (allure-cypress)                  |
| Linting and formatting    | ESLint (typescript-eslint, eslint-plugin-cypress), Prettier, `tsc`           |

## Project structure

```
config/
  settings.ts              Loads and validates settings (typed, read-only, fail fast)
  environments/dev.env     Values for the "dev" environment (one file per environment)
cypress.config.ts          Cypress settings, built from config/settings.ts; plugins (grep, Allure)
cypress/support/
  e2e.ts                   Runs before every spec: registers grep, Allure, the known-bug handler
  api/                     HTTP layer (API Object Model)
    base-client.ts         cy.request, base URL, retry of 502/503/504, request/response in Allure
    authors-client.ts      One method per Authors endpoint
    books-client.ts        One method per Books endpoint
  models/                  zod schemas of the API's JSON, and their TypeScript types
    author.ts, book.ts     Resources, as described in Swagger
    problem-details.ts     Error body for 400 / 404 (RFC 7807)
  data/
    factories.ts           Valid random objects (Faker), free id lookup
    edge-cases.ts          Boundary values for data-driven tests
    test-data.ts           Existing / new author and book, fetched from the API (like pytest fixtures)
  helpers/
    assertions.ts          Status checks that print the request and response on failure
    known-bug.ts           itKnownBug(): a known API bug is reported, not hidden (see Findings)
    report.ts              Feature / story of a spec in the Allure report
cypress/e2e/
  api-health.cy.ts         Is the API up at all?
  authors/                 GET, POST, PUT, DELETE for Authors
  books/                   GET, POST, PUT, DELETE for Books
  book-authors.cy.ts       Cross-API test: a real book and its authors
```

Layers only know about the layer below them: **specs -> clients -> BaseClient -> config**.
A spec never builds a URL; a client never asserts.

## Getting started

Requirements: Node.js 22 or newer.

```powershell
npm ci
```

Optional local overrides (not committed):

```powershell
Copy-Item .env.example .env
```

## Running the tests

| Command                                           | What it runs                                                       |
| ------------------------------------------------- | ------------------------------------------------------------------ |
| `npm test`                                        | Everything, headless (Electron)                                    |
| `npm run test:smoke`                              | Fast, critical checks (`@smoke`)                                   |
| `npm run test:negative`                           | Invalid input only (`@negative`)                                   |
| `npm run test:known-bugs`                         | Only the tests of the known API bugs                               |
| `npm run cy:open`                                 | The Cypress app: pick a spec, see every request in the command log |
| `npx cypress run --spec "cypress/e2e/authors/**"` | One folder                                                         |
| `npm run lint` / `npm run typecheck`              | ESLint + Prettier / TypeScript                                     |

Settings can be overridden from the terminal, e.g. `$env:TIMEOUT = "30"`, or a different environment
with `$env:TEST_ENV = "staging"` (needs `config/environments/staging.env`). A missing or invalid setting
stops the run before the first test, with a message that names it.

## Allure report

Every run writes raw results to `allure-results/`. To build and open the report:

```powershell
npm run report
```

Tests are grouped by feature (Authors / Books) and story (Create, Get, Update, Delete).
Every request is a step, with the request body and the response attached.

## CI

[`.github/workflows/typescript-cypress-api-tests.yml`](../../.github/workflows/typescript-cypress-api-tests.yml)
runs on every push and pull request that changes `typescript-cypress/api-tests/`, and on demand:
ESLint, Prettier and `tsc`, the tests, then the Allure report as an artifact of the run.

## Good practices used

- **API Object Model**: tests say _what_ (`getAuthor(1)`), clients know _how_ (URL, headers).
- **Contract validation**: every response is parsed by a strict zod schema; a missing, renamed,
  wrongly typed or unknown field fails the test. The same schema gives the TypeScript type.
- **Independent tests**: each test gets its own data from the API; no test depends on another.
- **Factories + edge-case lists**: valid random data by default, one field changed for an edge case.
- **Boundary values**: ids `0`, `-1`, `INT32_MAX` (404) and `"abc"`, `"1.5"`, `INT32_MAX + 1` (400).
- **Clear failures**: a failed status check prints method, URL, status and body.
- **Retries only where safe**: 502/503/504 are retried with a growing pause for GET, PUT and DELETE;
  POST is never sent twice. Cypress 16 can't retry a status code and still return it to the test,
  so the client does it itself.
- **Fail fast configuration**: a missing or invalid setting stops the run at start-up.
- **Expected behaviour is documented**: every test that reports a bug says what is expected and
  whether that comes from Swagger or from a REST convention (an assumption).
- **Known bugs are strict expected failures**: the run stays green, the bugs stay visible, and a fix is noticed.

## Findings: bugs in the API

The tests check the **expected** behaviour, so these tests fail. The API is a fake one and saves
nothing, which explains most of them.

They are written with **`itKnownBug(title, bug, ...)`** (`cypress/support/helpers/known-bug.ts`), the
Cypress version of pytest's strict `xfail`: when the status check fails as expected, the test is
reported as **pending** (Allure: skipped) with the bug in its title, so the run stays green. If a bug is
fixed, the test reaches its end and **fails** on purpose ("XPASS"), a reminder to turn it back into a
normal `it()`. Only the failed status check counts as the bug: any other error, such as no connection,
still fails the run.

| Request                             | Expected | Actual | Basis                                  |
| ----------------------------------- | -------- | ------ | -------------------------------------- |
| POST with an id that already exists | 409      | 200    | REST convention                        |
| POST with an empty body `{}`        | 400      | 200    | Swagger: fields are not nullable       |
| POST with an unknown field          | 400      | 200    | Swagger: `additionalProperties: false` |
| PUT on an id that does not exist    | 404      | 200    | REST convention                        |
| DELETE on an id that does not exist | 404      | 200    | REST convention                        |

Each applies to both Authors and Books (10 tests). Expected result of a full run: `58 tests, 48 passing, 10 pending`.

Not tested on purpose: PUT with a different id in the URL and in the body. Swagger does not say
whether changing an id is allowed, so the expected result is unclear until the requirement is clarified.

## Notes about this API

- It does not save anything: a POST returns the object, but a GET afterwards does not find it.
- Authors are generated again on every request (between ~570 and ~620 of them), so tests never
  assert an exact count, and a new id is chosen with a safety margin above the highest one.
- Cypress runs the requests from Node, not from the browser, so CORS and cookies of the page play no part.
