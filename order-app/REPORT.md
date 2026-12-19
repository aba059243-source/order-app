# Automated Testing Pipeline Report

> Complete the observations below after running the tests and GitHub Actions yourself. Do not invent execution times or run links.

## Selected testing levels

This submission focuses on two testing levels: Unit Testing (JUnit 5 and Mockito) and API Testing (Playwright). UI Testing is not included in this two-level version.

## Defects found and fixes

1. **Quantity validation:** `OrderService` originally rejected only negative quantities (`quantity < 0`), which allowed zero. It now rejects zero and negative quantities (`quantity <= 0`). The unit test `zeroQuantityIsRejectedWithoutCallingGateway` checks this rule; the API test `rejects a quantity of zero` checks the HTTP response.
2. **Discount boundary:** `OrderService` originally applied the discount at a subtotal of exactly 100 (`subtotal >= 100`). The README says the 10% discount applies only above 100, so the condition is now `subtotal > 100`. The unit tests check exactly 100 and 100.01.

## Execution observations

- Fastest test level and observed time: [Fill in after running locally]
- Slowest test level and observed time: [Fill in after running locally]
- Unexpected or flaky test and its cause: [Describe what you actually observed]

## Pipeline design

The API test job depends on the unit test job (`needs: unit-tests`). This prevents API tests from running when the unit tests fail and avoids spending time testing an application whose core business logic is already known to be broken.

## Changes needed for CI

[Describe any environment or configuration changes you actually needed after your first GitHub Actions run.]

## Evidence

- Public repository: [Add repository URL]
- Last successful Actions run: [Add run URL]
- Deliberate-failure Actions run: [Add run URL]
- Merged pull request: [Add pull request URL]
