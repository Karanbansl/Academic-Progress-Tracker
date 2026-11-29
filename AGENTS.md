# AGENTS.md

## Purpose

These instructions apply to AI coding agents working on the Course
Progress Tracking System.

## Before starting work

1.  Read `PROJECT_STATE.md` first.
2.  Identify the exact feature or bug requested.
3.  Read only the relevant sections of the documentation. Do **not**
    read all project documents by default.
4.  Inspect the existing implementation before deciding how to change
    it.
5.  If a requirement is unclear and materially affects the design or
    behavior, ask one concise clarification question. Do not guess.

## Token and context efficiency

-   Do not repeatedly summarize the entire project.
-   Do not reread documents that are unrelated to the current task.
-   Prefer targeted searches and reading only the relevant files or
    sections.
-   Do not paste large documentation sections into prompts when the
    files are available in the project.
-   Before editing, state a short plan with the files/components likely
    to change.
-   Make focused edits; avoid rewriting whole files when a small patch
    is sufficient.
-   Do not perform broad refactoring unless explicitly requested or
    necessary for correctness.
-   Run targeted tests first. Run the full test suite at integration
    points or milestones.
-   Keep progress reports concise and factual.
-   Update `PROJECT_STATE.md` when a meaningful decision or
    implementation status changes.

## Project constraints

-   Preserve the technology stack listed in `PROJECT_STATE.md`. Do not
    replace technologies without explicit approval.
-   Keep the application a straightforward local-first Spring Boot
    monolith.
-   Do not add microservices, Redis, cloud infrastructure,
    collaboration, or multi-tenancy unless explicitly requested.
-   Do not assume the final account model is decided.
-   Follow the existing project architecture and naming conventions once
    established.
-   Prefer standard Spring Boot, Spring Data JPA, Spring Security,
    Thymeleaf, and Maven patterns over unnecessary custom frameworks.

## Engineering expectations

-   Keep controllers thin; put business logic in services.
-   Use repositories for persistence and DTOs for request/response
    boundaries where appropriate.
-   Validate incoming data and enforce business invariants in the
    service layer.
-   Use transactions for operations that must succeed or fail together.
-   Handle errors clearly; do not hide exceptions or return fake success
    responses.
-   Protect authenticated routes and handle JWT storage and CSRF
    deliberately.
-   Never disable authentication, authorization, validation, or CSRF
    protections merely to make a test pass.
-   Avoid N+1 query patterns and unnecessary database calls.
-   Use Spring Cache only where there is a clear benefit; invalidate or
    refresh cached data when relevant records change.
-   Add tests for important business rules and regressions.
-   Do not add dependencies without explaining why they are needed.

## Data and safety

-   Never delete, reset, or overwrite user data or databases without
    explicit approval.
-   Do not run destructive database migrations or cleanup commands
    casually.
-   Do not place secrets, JWT signing keys, passwords, or credentials in
    source control.
-   Use environment variables or an appropriate local configuration
    mechanism for secrets.
-   Do not commit generated build output, local database files, or
    secret-bearing configuration.

## Definition of done

A task is complete only when: 1. The requested behavior is implemented.
2. Relevant validation and error cases are handled. 3. Focused tests
pass, or any inability to run them is clearly reported. 4. No unrelated
functionality has been changed. 5. Documentation and `PROJECT_STATE.md`
are updated if the task changed project behavior or decisions.

## Final response format

Report briefly: - What changed. - Which important files changed. - Tests
run and their result. - Any unresolved issue or decision.

Do not claim tests passed unless they were actually run.
