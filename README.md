# Restful-Booker API Test Framework

[![API Tests](https://github.com/Abhishek-Nagarkar/restful-booker-api-tests/actions/workflows/api-tests.yml/badge.svg)](https://github.com/Abhishek-Nagarkar/restful-booker-api-tests/actions/workflows/api-tests.yml)
[![Allure Report](https://img.shields.io/badge/report-Allure-orange)](https://abhishek-nagarkar.github.io/restful-booker-api-tests/)

Automated API tests for the [Restful-Booker](https://restful-booker.herokuapp.com/apidoc/index.html) hotel booking API.

**Stack:** Java 17 · REST Assured · TestNG · Maven · Jackson · JSON Schema · Allure · Docker · GitHub Actions

**📊 Live test report:** https://abhishek-nagarkar.github.io/restful-booker-api-tests/

## Highlights

- **Service-object design:** tests call `BookingClient.create(...)`, never raw URLs
- **Typed models:** Java records serialised to and from JSON with Jackson
- **Contract testing:** responses are validated against JSON Schemas
- **Data-driven tests:** TestNG `@DataProvider` for bad credentials and bad tokens
- **Independent tests:** every test creates its own data, so tests run **in parallel** (4 threads)
- **Environment profiles:** `-Denv=public` or `-Denv=local`, with overrides through `-D` flags and env vars
- **Retry for flaky infrastructure:** one retry on the shared public API, none locally
- **Allure reports:** steps, severity, features and stories, plus every HTTP request and response attached, failure categories, environment info and trend history
- **CI on every push, every PR and daily:** one job tests the public API, a second tests a private Docker copy of the API, and the report is published to GitHub Pages

## What it covers

| Area | Tests |
|---|---|
| Health | `/ping` is up and responds in under 5 s |
| Auth | valid login returns a token; bad credentials (data-driven) never do |
| Booking CRUD | create, read, filter by name, full update (PUT), partial update (PATCH), delete |
| Negative | unknown id → 404; PUT/DELETE with missing or bad tokens → 403; invalid body |
| Contract | JSON Schema validation of booking responses |

## Project structure

```
src/main/java/com/apitesting/
├── config/   Config          layered settings: -D flag > env var > env/<name>.properties > config.properties
├── specs/    Specs           shared request spec (base URL, headers, Allure + error logging filters)
├── clients/  AuthClient,     one class per API resource; @Step methods appear in the report
│             BookingClient
├── models/   Booking, ...    Java records <-> JSON
└── data/     BookingFactory  random realistic data (Datafaker, ThreadLocal for parallel safety)

src/main/resources/
├── config.properties         shared defaults
└── env/public|local.properties

src/test/java/com/apitesting/
├── tests/        HealthCheck, Auth, BookingCrud, BookingNegative (+ BaseTest)
└── listeners/    RetryAnalyzer + RetryTransformer (adds retry to every test)

src/test/resources/
├── schemas/      JSON Schemas
├── suites/       smoke.xml, regression.xml (parallel, listeners)
└── categories.json   Allure failure categories
```

## Running

```bash
mvn test                          # full regression suite against the public API
mvn test -Dsuite=smoke            # smoke tests only
mvn allure:serve                  # open the Allure report in your browser

docker compose up -d              # start a private copy of the API on :3001
mvn test -Denv=local              # run against it
```

## CI pipeline

```
push / PR / daily 09:00 IST
├── public-api     → tests on restful-booker.herokuapp.com → Allure report (with history)
├── local-docker   → tests on an API container started inside the job
└── deploy-report  → report published to GitHub Pages (main branch only)
```

## Findings

Real behaviour the tests document, which differs from common REST conventions:

| # | Endpoint | Observed | Expected |
|---|---|---|---|
| 1 | `POST /auth` with bad credentials | `200 OK` + `{"reason":"Bad credentials"}` | `401 Unauthorized` |
| 2 | `POST /booking` missing required fields | `500 Internal Server Error` | `400 Bad Request` with a validation message |
| 3 | `DELETE /booking/{id}` | `201 Created` | `200 OK` or `204 No Content` |
| 4 | `GET /ping` | `201 Created` | `200 OK` |
| 5 | `POST /booking` with `Accept: application/json, text/json, ...` (a valid list) | `418 I'm a teapot` | `200 OK`, or `406 Not Acceptable` only if no listed type is supported |
