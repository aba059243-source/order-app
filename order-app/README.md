# Order App — Automated Testing Pipeline

A small Spring Boot order service with automated Unit Tests (JUnit 5 + Mockito), API Tests (Playwright), and a GitHub Actions CI workflow.

## Project structure

```text
backend/                  Spring Boot Java application and JUnit tests
e2e/                      Playwright API tests
.github/workflows/ci.yml  GitHub Actions pipeline
REPORT.md                 Assignment report template
```

## Business rules

- A customer id is required.
- Quantity must be greater than zero.
- Unit price must be greater than zero.
- A 10% discount applies only when the subtotal is greater than 100.

## Run the backend

From the `backend` directory:

```bash
mvn spring-boot:run
```

The application listens on `http://localhost:8080`.

## Run Unit Tests

From the repository root:

```bash
mvn -f backend/pom.xml clean test
```

## Run API Tests

Start the backend in one terminal. In a second terminal:

```bash
cd e2e
npm install
npx playwright test tests/api
```

The API tests use Playwright's `request` fixture; they do not require installing a browser.

## CI pipeline

GitHub Actions runs two jobs:

1. `unit-tests`: runs Maven/JUnit/Mockito tests.
2. `api-tests`: runs only after `unit-tests` succeeds, starts the backend, then runs the Playwright API tests.

The workflow runs on pushes and pull requests targeting `main`.

## Student information

Student ID used in the API tests: `202310472`.
