# API Test Automation: FakeRestAPI (Authors & Books), Java

[![Java API tests](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-api-tests.yml/badge.svg)](https://github.com/adriandilov1994/qa-automation-portfolio/actions/workflows/java-selenium-api-tests.yml)

Automated API tests for the public demo API [FakeRestAPI](https://fakerestapi.azurewebsites.net/index.html),
written in **Java + REST Assured + JUnit 5**. The scope is the **Authors** and **Books** resources: happy
paths, edge cases and negative cases (not an exhaustive suite). It is the Java version of
[python/api-tests](../../python/api-tests/): same scope, same findings.

## Tech stack

| Purpose | Tool |
|---|---|
| Language, build | Java 21, Maven |
| Test runner | [JUnit 5 (Jupiter)](https://junit.org/), parallel execution, tags, parameterized tests |
| HTTP client | [REST Assured](https://rest-assured.io/) (timeouts, retries, logging, Allure filter) |
| Contract validation | [Jackson](https://github.com/FasterXML/jackson) into Java records: unknown, missing or wrongly typed fields fail |
| Assertions | [AssertJ](https://assertj.github.io/doc/) |
| Test data | [Datafaker](https://www.datafaker.net/) + factories |
| Reporting | [Allure Report](https://allurereport.org/) (allure-jupiter, allure-rest-assured) |
| Formatting | [Spotless](https://github.com/diffplug/spotless) with palantir-java-format |

## Project structure

```
src/test/java/io/github/adriandilov1994/api/
  config/Settings.java         Loads and validates settings (typed, read-only, fail fast)
  clients/                     HTTP layer (API Object Model)
    BaseClient.java            Base URL, headers, timeouts, retries, logging, one Allure step per request
    AuthorsClient.java         One method per Authors endpoint
    BooksClient.java           One method per Books endpoint
  models/                      Java records of the API's JSON
    Json.java                  Contract rules: unknown / missing fields are an error
    Author.java, Book.java     Resources, as described in Swagger
    ProblemDetails.java        Error body for 400 / 404 (RFC 7807)
  data/                        Test data
    AuthorFactory, BookFactory Valid random objects (Datafaker)
    Ids.java                   int32 limits, free id lookup
    EdgeCases.java             Boundary values for parameterized tests
  helpers/
    ResponseAssertions.java    Assertions that print the response on failure
    KnownBug.java (+Extension) Known API bugs as strict expected failures
  tests/
    ApiTest.java               Base class: clients, existing / new author and book
    ApiHealthTest.java         Is the API up at all?
    authors/                   GET, POST, PUT, DELETE for Authors
    books/                     GET, POST, PUT, DELETE for Books
    BookAuthorsTest.java       Cross-API test: a real book and its authors
src/test/resources/
  environments/dev.properties  Values for the "dev" environment (one file per environment)
  junit-platform.properties    Parallel execution (4 threads)
  allure.properties            Where Allure writes its results
  simplelogger.properties      Log levels
pom.xml                        Dependencies and plugins
```

Layers only know about the layer below them: **tests -> clients -> BaseClient -> config**.
A test never builds a URL; a client never asserts.

## Getting started

Requirements: JDK 21 and Maven 3.9+. For the HTML report: Node.js (Allure 3) or the Allure CLI.

```bash
mvn test                      # everything, in parallel (4 threads)
```

Optional local overrides (not committed): copy `.env.example` to `.env` and uncomment what you need.

## Running the tests

| Command | What it runs |
|---|---|
| `mvn test` | Everything, in parallel |
| `mvn test -Dgroups=smoke` | Fast, critical checks |
| `mvn test -Dgroups=regression` | Full functional suite |
| `mvn test -Dgroups=negative` | Invalid input only |
| `mvn test -Dgroups="regression & !negative"` | Tag expressions work too |
| `mvn test -Dtest=CreateAuthorTest` | One class |
| `mvn test -Djunit.jupiter.execution.parallel.enabled=false` | One by one (for debugging) |
| `mvn spotless:check` / `mvn spotless:apply` | Check / fix the formatting |

Settings can be overridden per run, e.g. `mvn test -DTIMEOUT=30`, or a different environment with
`-DTEST_ENV=staging` (needs `src/test/resources/environments/staging.properties`). Environment
variables with the same names work as well. To see every request in the console:
`mvn test -Dorg.slf4j.simpleLogger.log.io.github.adriandilov1994=info` (`debug` adds the bodies).

## Allure report

Every run writes raw results to `target/allure-results/`. To build and open the report:

```bash
npx allure serve target/allure-results          # Allure 3, needs Node.js
# or: allure serve target/allure-results        # Allure CLI
```

Tests are grouped by feature (Authors / Books) and story (Create, Get, Update, Delete).
Every HTTP request is a step with the request and response attached.

## CI

[`.github/workflows/java-selenium-api-tests.yml`](../../.github/workflows/java-selenium-api-tests.yml) runs on every
push and pull request that changes `java-selenium/api-tests/`, and on demand: the formatting check, the tests,
then the Allure report as an artifact of the run.

## Good practices used

- **API Object Model**: tests say *what* (`getAuthor(1)`), clients know *how* (URL, headers).
- **Contract validation**: every response is parsed into a record; a missing, renamed, wrongly typed or
  unknown field fails the test.
- **Independent tests**: each test gets its own data from the base class; no test depends on another,
  which is what makes parallel execution safe.
- **Factories + edge-case lists**: valid random data by default, one field changed for an edge case.
- **Boundary values**: ids `0`, `-1`, `INT32_MAX` (404) and `"abc"`, `"1.5"`, `INT32_MAX + 1` (400).
- **Clear failures**: assertion messages include the status line and the body.
- **Retries only where safe**: GET, PUT and DELETE are retried on 502/503/504 with a growing pause; POST never.
- **Fail fast configuration**: a missing or invalid setting stops the run with a message that names it.
- **Expected behaviour is documented**: every test that reports a bug says what is expected and
  whether that comes from Swagger or from a REST convention (an assumption).
- **Known bugs are strict expected failures**: the run stays green, the bugs stay visible, and a fix is noticed.

## Findings: bugs in the API

The tests check the **expected** behaviour, so these tests fail. The API is a fake one and saves
nothing, which explains most of them.

They are marked as **known bugs** (`@KnownBug("...")`, handled by `KnownBugExtension`). JUnit has no
"expected failure" status, so the extension does it:

- the status check fails as expected: the test is reported as **skipped** with the reason `BUG: ...`
  (and a `KNOWN BUG` warning in the console), so the run stays green and the bug stays visible;
- the test passes: the bug was fixed, and the test **fails** with "remove @KnownBug", so it is noticed;
- any other error, such as no connection, still fails the run.

| Request | Expected | Actual | Basis |
|---|---|---|---|
| POST with an id that already exists | 409 | 200 | REST convention |
| POST with an empty body `{}` | 400 | 200 | Swagger: fields are not nullable |
| POST with an unknown field | 400 | 200 | Swagger: `additionalProperties: false` |
| PUT on an id that does not exist | 404 | 200 | REST convention |
| DELETE on an id that does not exist | 404 | 200 | REST convention |

Each applies to both Authors and Books (10 tests). Expected result of a full run:
`Tests run: 58, Failures: 0, Errors: 0, Skipped: 10`.

Not tested on purpose: PUT with a different id in the URL and in the body. Swagger does not say
whether changing an id is allowed, so the expected result is unclear until the requirement is clarified.

## Notes about this API

- It does not save anything: a POST returns the object, but a GET afterwards does not find it.
- Authors are generated again on every request (between ~570 and ~620 of them), so tests never
  assert an exact count, and a new id is chosen with a safety margin above the highest one.
