# PROJECT_STATE.md

> Read this file first at the start of a work session. It is the
> concise, current snapshot of the project.\
> Last updated: 2026-11-29

## 1. Project

**Course Progress Tracking System** --- a local web application for
students to organize courses, track academic progress, manage deadlines,
and monitor study habits.

Primary goals: - Create courses containing modules and topics. - Track
topic completion and course progress. - Record assignments, quizzes,
exams, projects, and deadlines. - Set weekly study-time goals and
maintain study streaks. - View a dashboard with progress, deadlines,
study time, streaks, and an estimated finish date.

Keep the product simple, functional, and suitable for local use. Do not
add social, collaborative, or unnecessary enterprise features.

## 2. Required technology stack

The stack below has already been submitted to college. **Do not replace
it or introduce an alternative stack without asking first.**

-   Java
-   Spring Boot
-   Spring Security with JWT authentication
-   Thymeleaf
-   Spring Data JPA
-   Spring Validation
-   Spring Cache
-   PostgreSQL
-   Git and GitHub
-   Docker
-   Maven

Target environment: local development on `localhost`. Prefer a
straightforward Spring Boot monolith and server-rendered Thymeleaf UI.
Avoid unnecessary services such as Redis or microservices.

## 3. Current product rules and decisions

These are the decisions currently established:

-   Structure: **Course → Modules → Topics**.
-   Topic statuses: **Not Started**, **In Progress**, **Completed**.
-   Progress supports both equal-weight and custom-weighted topics.
-   Study time supports both manual session logging and a timer.
-   The timer should support start, pause, resume, and stop.
-   Keep at most one active timer at a time in the initial
    implementation.
-   Manual and timer-based study entries should use the same
    study-session model.
-   Streaks reset after a missed day.
-   The app will run locally and one person will use the local
    installation at a time initially.
-   The long-term account model (single account vs. support for multiple
    accounts) is not finalized. Do not build collaboration or
    multi-tenancy now, and do not hardwire unnecessary assumptions that
    make a later change difficult.

## 4. Proposed baseline (not all decisions are final)

Use these as sensible starting points, but check the relevant
specifications and ask before changing important behavior:

-   Use Spring Boot layered architecture: controller, service,
    repository, entity, DTO, and configuration layers where appropriate.
-   Use Spring Data JPA for persistence and PostgreSQL for the database.
-   Use Thymeleaf for server-rendered pages.
-   Use Spring Security to protect routes and implement JWT
    authentication.
-   If JWT is stored in a cookie, use an HttpOnly cookie and configure
    CSRF protection deliberately. Do not casually disable security
    protections.
-   Use Spring Cache's local in-memory implementation; do not add Redis
    unless explicitly approved.
-   Use Docker for reproducible local setup. Keep the development
    workflow straightforward.
-   Validate inputs at the request boundary and enforce important
    business rules in the service layer.
-   Keep database operations transactional where needed.
-   Prefer clear, maintainable code over abstractions that do not solve
    a current requirement.

## 5. Feature outline

### Courses and progress

-   Create, view, update, and delete courses.
-   Organize each course into modules and topics.
-   Update topic status.
-   Calculate course progress using equal or custom topic weights.
-   Ensure weights are valid and progress calculations cannot silently
    produce invalid results.

### Tasks and deadlines

-   Support task types: Assignment, Quiz, Exam, Project, Other.
-   A task should include a title, optional description, course
    association, due date/time, priority, status, and optional marks.
-   Show upcoming and overdue tasks.

### Study tracking

-   Log study sessions manually.
-   Provide a timer with start/pause/resume/stop behavior.
-   Track study duration by day, week, and course where applicable.
-   Compare weekly study time with the user's weekly goal.

### Dashboard

-   Overall and per-course progress.
-   Upcoming and overdue tasks.
-   Study time for the current week.
-   Weekly goal progress.
-   Current streak.
-   Recent study sessions.
-   Projected course finish date, only when enough reliable history
    exists.

## 6. Open decisions --- do not silently assume

Confirm these when their implementation becomes relevant:

1.  **Weight hierarchy:** Are custom weights applied only to topics, or
    should modules also have weights?
2.  **Streak threshold:** How much study time qualifies a day for a
    streak? Suggested starting default: 1 minute.
3.  **Theme:** Light only, dark only, or both? Suggested starting
    default: light.
4.  **Java and Spring Boot versions:** **Resolved for Phase 1** — Java 21 (`<java.version>21</java.version>`) with Spring Boot `4.2.0` (`pom.xml`).
5.  **Projected finish calculation:** Decide the formula and minimum
    history window. Do not show a misleading estimate when there is
    insufficient data.
6.  **Account setup:** Single local account or configurable
    multi-account support? Deferred; keep initial implementation simple.
7.  **Identifiers:** UUID or generated numeric IDs. Choose consistently
    during database design.
8.  **Manual session timestamps:** Decide whether users can backdate or
    edit session start/end times.
9.  **Weekly goal history:** Decide whether historical weekly goals need
    to be retained.
10. **Timer recovery:** Decide how an active timer behaves after
    application shutdown or restart.

If an open decision blocks a task, ask one focused question. Otherwise,
continue without expanding scope.

## 7. Implementation status

**Status: Milestone 0 (Phase 1 — Project foundation) complete.**

Completed in Milestone 0:
-   Initialized Git repository, `.gitignore`, and `.env.example`.
-   Initialized Maven project (`pom.xml`, Maven Wrapper `./mvnw`) with Java 21 and Spring Boot `4.2.0` (`webmvc`, `thymeleaf`, `data-jpa`, `validation`, `cache`, `security`, `actuator`, `postgresql`).
-   Created layered package skeleton under `com.courseprogress.tracker` (`config`, `controller`, `dto`, `entity`, `exception`, `repository`, `security`, `service`, `util`, `validation`).
-   Configured environment-based `src/main/resources/application.yml` (bound to `127.0.0.1:8080` by default) and `compose.yaml` for PostgreSQL 16 with persistent volume `pgdata`.
-   Verified `./mvnw test` and packaged startup against local PostgreSQL (`/actuator/health` UP, `/` HTTP 200).

Next milestone: **Milestone 1 — Authentication** (first-run account setup, password hashing, JWT HttpOnly cookie, CSRF-safe login/logout, protected routes).

## 8. Working rules

-   Read `AGENTS.md` and this file first.
-   Read only the relevant sections of the project documentation for the
    task at hand.
-   Inspect the existing code before proposing or making changes.
-   Preserve the submitted technology stack.
-   Do not invent requirements or silently settle open decisions.
-   Implement the smallest complete solution that satisfies the task.
-   Avoid unrelated refactoring and unnecessary dependencies.
-   Run focused tests after changes; run the broader test suite at
    meaningful milestones.
-   Update this file when implementation status, architecture, or
    confirmed decisions change.
