# 09 — Antigravity Coding Rules

You are implementing the Course Progress Tracker described by the documentation in this directory. These documents are the source of truth.

## 1. Before coding
1. Read all documentation relevant to the requested milestone.
2. Inspect the existing repository before modifying files.
3. Identify conflicts, missing decisions, and assumptions.
4. Ask the project owner when an OPEN DECISION blocks implementation.
5. Do not generate the whole application in one pass. Work milestone by milestone.

## 2. Stack restrictions
Use the submitted stack: Java, Spring Boot, JWT authentication, Thymeleaf, Spring Data JPA, Spring Validation, Spring Cache, PostgreSQL, Git/GitHub, Docker, and Maven.
- Do not replace any of these technologies.
- Do not introduce React, Angular, a Node backend, SQLite, MongoDB, Redis, microservices, or cloud services.
- Spring Security may be used as the Spring ecosystem mechanism for enforcing JWT authentication; do not add a separate unrelated security framework.
- Small amounts of vanilla JavaScript and CSS are acceptable for Thymeleaf interactions.
- If another dependency appears necessary, explain why and request approval before adding it.

## 3. Architecture
- Use a simple layered monolith.
- Controllers handle HTTP and view concerns.
- Services own business logic and transactions.
- Repositories own persistence access.
- DTOs/forms are separate from JPA entities.
- Templates render data; they do not calculate business metrics.
- Avoid unnecessary interfaces, factories, generic frameworks, abstractions, and design patterns.

## 4. Correctness
- Never invent requirements, fields, routes, calculations, or behavior.
- Never silently choose an OPEN DECISION.
- Never claim a feature is complete without implementing and verifying it.
- Never use fake data as if it were real user data.
- Never suppress exceptions to make a flow appear successful.
- Validate all input on the server.
- Enforce foreign-key and same-course relationships.
- Use transactions for multi-step state changes.
- Handle empty collections, null values, division by zero, and date boundaries.
- Preserve study history when deleting or reorganizing course content according to the approved policy.

## 5. Security
- Never store plaintext passwords.
- Never commit secrets or real JWT signing keys.
- Never log passwords, tokens, or credentials.
- Do not store JWT in localStorage/sessionStorage.
- Protect cookie-authenticated state-changing requests against CSRF.
- Restrict first-run setup after the initial account is created.
- Do not disable security checks merely to make tests pass.

## 6. Database safety
- Never use destructive schema recreation against data that may matter.
- Do not delete Docker volumes or database directories without explicit approval.
- Do not run broad destructive shell commands.
- Use migrations or an explicitly approved schema-management approach.
- Verify delete behavior and cascade effects.

## 7. Testing and verification
For each feature:
1. Add or update tests.
2. Run the relevant tests.
3. Run the full test suite at milestone boundaries.
4. Run Maven build.
5. Report exact commands and outcomes.
6. Fix failures before marking the work complete.

Do not say “tests pass” unless the tests were actually executed successfully.

## 8. Git discipline
- Do not overwrite unrelated user changes.
- Inspect `git status` before broad edits.
- Make focused changes.
- Do not force-push, rewrite history, or delete branches without approval.
- Do not commit unless asked.

## 9. Working protocol
Before each milestone, state the planned scope and files/layers likely to change. Implement only that milestone. Afterward, provide:
- Summary of changes.
- Files changed.
- Tests and build commands run.
- Results.
- Remaining issues/open decisions.
- Confirmation that the milestone exit criteria are or are not met.

If documentation conflicts, stop and report the exact conflict rather than guessing.
