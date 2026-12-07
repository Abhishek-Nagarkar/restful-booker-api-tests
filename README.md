# Restful-Booker API Test Framework

![API Tests](https://github.com/Abhishek-Nagarkar/restful-booker-api-tests/actions/workflows/api-tests.yml/badge.svg)

Automated API tests for the [Restful-Booker](https://restful-booker.herokuapp.com/apidoc/index.html) hotel booking API, built with **Java 17, REST Assured, TestNG and Maven**, running on **GitHub Actions**.

## What it covers

| Area | Tests |
|---|---|
| Health | `/ping` is up and responds in under 5 s |
| Auth | valid login returns a token; bad credentials (data-driven) never do |
| Booking CRUD | create, read, filter by name, full update (PUT), partial update (PATCH), delete |
| Negative | unknown id → 404; PUT/DELETE with missing or bad tokens → 403; invalid body |
| Contract | JSON Schema validation of booking responses |

## Design

```
src/main/java/com/apitesting/
├── config/   Config          settings from config.properties, overridable by -D flags / env vars
├── specs/    Specs           shared RequestSpecification (base URL, headers, error logging)
├── clients/  AuthClient,     one class per API resource ("service object" pattern),
│             BookingClient   so tests never contain raw URLs
├── models/   Booking, ...    Java records ↔ JSON via Jackson (serialization / deserialization)
└── data/     BookingFactory  random, realistic test data (Datafaker)

src/test/
├── java/.../tests/            HealthCheck, Auth, BookingCrud, BookingNegative
└── resources/
    ├── schemas/               JSON Schemas for contract checks
    └── suites/                smoke.xml, regression.xml (TestNG groups)
```

Every test creates its own data. Tests don't depend on each other or on pre-existing records, so they can run in any order.

## Running

```bash
mvn test                                     # full regression suite
mvn test -Dsuite=smoke                       # smoke tests only
mvn test -DbaseUrl=http://localhost:3001     # against a local copy of the API
```

To run the API locally: `docker run -d -p 3001:3001 mwinteringham/restfulbooker`

CI runs on every push and pull request, and daily on a schedule. Reports are uploaded as build artifacts.

## Findings

Real behaviour the tests document, which differs from common REST conventions:

| # | Endpoint | Observed | Expected |
|---|---|---|---|
| 1 | `POST /auth` with bad credentials | `200 OK` + `{"reason":"Bad credentials"}` | `401 Unauthorized` |
| 2 | `POST /booking` missing required fields | `500 Internal Server Error` | `400 Bad Request` with a validation message |
| 3 | `DELETE /booking/{id}` | `201 Created` | `200 OK` or `204 No Content` |
| 4 | `GET /ping` | `201 Created` | `200 OK` |
| 5 | `POST /booking` with `Accept: application/json, text/json, ...` (a valid list) | `418 I'm a teapot` | `200 OK`, or `406 Not Acceptable` only if no listed type is supported |

## Roadmap

- [x] Framework skeleton, CRUD + negative + schema tests, CI
- [ ] Allure reports published to GitHub Pages
- [ ] Request/response logging attached to reports
- [ ] Parallel execution
- [ ] Environment profiles (local / public)
