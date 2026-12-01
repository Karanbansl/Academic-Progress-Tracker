# 03 — Technical Requirements and Design (TRD)

## 1. Fixed technology stack
Use the submitted stack:
- Java
- Spring Boot
- JWT authentication
- Thymeleaf
- Spring Data JPA
- Spring Validation
- Spring Cache
- PostgreSQL
- Git and GitHub
- Docker
- Maven

Spring Security is recommended as the Spring ecosystem component to enforce JWT authentication and route authorization. It is not a replacement for any submitted technology. Confirm its inclusion in the dependency list before coding; do not introduce an unrelated security framework.

Do not add React, Angular, Node.js backend, SQLite, MongoDB, Redis, message brokers, microservices, or external hosted services.

## 2. Runtime model
- One Spring Boot application serves Thymeleaf pages and handles form submissions.
- PostgreSQL runs locally, preferably as a Docker Compose service.
- The application runs locally either from the IDE/Maven or as a container.
- No cloud services are required.
- Keep data in a named Docker volume or a documented local PostgreSQL data directory.

## 3. Architecture
Use a modular monolith with conventional layers:

`Browser → Spring MVC Controller → Service → Spring Data JPA Repository → PostgreSQL`

Suggested packages:
- `config`: application configuration, cache configuration, security configuration.
- `security`: JWT creation/validation, authentication filter, user details.
- `controller`: MVC controllers.
- `dto`: form/request/response models.
- `entity`: JPA entities.
- `repository`: Spring Data repositories.
- `service`: business rules and transactions.
- `validation`: custom validators if needed.
- `exception`: application exceptions and centralized error handling.
- `util`: small stateless helpers only.

Do not put business calculations in controllers or Thymeleaf templates. Do not expose JPA entities directly as form-binding objects.

## 4. Thymeleaf and JWT integration
- Thymeleaf renders server-side pages.
- JWT is issued after login and sent in an HttpOnly cookie.
- A server-side security component reads and validates the token on protected requests.
- Do not store JWT in localStorage or sessionStorage.
- Apply CSRF defenses because cookies are automatically sent by browsers.
- Login, logout, setup, and static resources have explicit access rules.
- Keep the design simple; no separate SPA or REST-only frontend is required.
- If a JSON endpoint is useful for a small interactive component, document it and keep it within the same Spring Boot application.

## 5. Persistence
- PostgreSQL is the only application database.
- Use Spring Data JPA for persistence.
- Use explicit constraints, foreign keys, indexes, and transaction boundaries.
- Avoid relying on Hibernate schema auto-update for production-like data evolution. Prefer versioned SQL migrations. If a migration tool has not been approved as part of the stack, first discuss it; do not silently add dependencies.
- During early development, schema creation can use a controlled local development setting, but never use destructive schema recreation against user data.

## 6. Validation and error handling
- Use Bean Validation annotations on DTOs/forms.
- Validate cross-field rules in service/custom validation logic.
- Return field-level validation messages in Thymeleaf pages.
- Use centralized exception handling for unexpected errors.
- Do not swallow exceptions or return success after failed persistence.

## 7. Caching
- Use Spring Cache abstraction only where measured or clearly justified.
- Initial candidate: dashboard summary for the local account.
- Cache key should include the relevant account identifier if an account identifier is used.
- Invalidate/update relevant cache entries after course, topic, task, session, goal, or progress changes.
- Keep caching optional and correctness-first. Do not add Redis.

## 8. Local configuration
- Use Maven wrapper where practical.
- Provide `.env.example` or documented environment variables; never commit real secrets.
- Suggested configuration values: database URL, database username/password, JWT signing secret, token expiry, server port, timezone.
- Bind to localhost by default for local development unless the owner explicitly requests LAN access.
- Provide Docker Compose for PostgreSQL and optionally the application.
- Health/readiness checks should confirm the database is reachable before treating startup as successful.

## 9. Security baseline
- Adaptive password hashing.
- JWT signature and expiration validation.
- HttpOnly cookie; SameSite setting.
- CSRF protection for state-changing browser requests.
- Server-side validation and authorization.
- No secrets in source control.
- Avoid logging credentials, JWTs, or sensitive form values.
- Restrict first-run setup so it cannot recreate or replace the account after setup is complete.

## 10. Version policy
Exact Java and Spring Boot versions were not supplied. At project initialization, select mutually compatible stable versions, record them in `pom.xml` and this document, and do not upgrade versions casually during feature development.

Confirmed project baseline:
- **Java:** 21 (`<java.version>21</java.version>` in `pom.xml`; compiled with JDK 25 targeting `--release 21` locally)
- **Spring Boot:** `4.2.0` (`spring-boot-starter-parent`)
- **PostgreSQL:** `16-alpine` (local Docker service)
