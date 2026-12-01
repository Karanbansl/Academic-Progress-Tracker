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
7.  **Identifiers:** **Resolved in Milestone 1** — Generated numeric IDs (`Long` / `BIGSERIAL` with `GenerationType.IDENTITY`).
8.  **Manual session timestamps:** Decide whether users can backdate or
    edit session start/end times.
9.  **Weekly goal history:** Decide whether historical weekly goals need
    to be retained.
10. **Timer recovery:** Decide how an active timer behaves after
    application shutdown or restart.

If an open decision blocks a task, ask one focused question. Otherwise,
continue without expanding scope.

## 7. Implementation status

**Status: Milestones 0–9 complete (all planned milestones finished).**

Completed in Milestone 0:
-   Initialized Git repository, `.gitignore`, and `.env.example`.
-   Initialized Maven project (`pom.xml`, Maven Wrapper `./mvnw`) with Java 21 and Spring Boot `4.2.0` (`webmvc`, `thymeleaf`, `data-jpa`, `validation`, `cache`, `security`, `actuator`, `postgresql`, `flyway`, `jjwt` `0.12.6`).
-   Created layered package skeleton under `com.courseprogress.tracker` (`config`, `controller`, `dto`, `entity`, `exception`, `repository`, `security`, `service`, `util`, `validation`).
-   Configured environment-based `src/main/resources/application.yml` (bound to `127.0.0.1:8080` by default) and `compose.yaml` for PostgreSQL 16 with persistent volume `pgdata`.

Completed in Milestone 1:
-   Added Flyway migration `V1__create_local_account.sql` (`local_account` table with `BIGSERIAL` PK and unique `username`).
-   Implemented `LocalAccount` entity and `LocalAccountRepository`.
-   Implemented `JwtProperties`, `JwtService` (HS256 signing/validation, `HttpOnly` `SameSite=Lax` cookie), `JwtAuthenticationFilter`, and `LocalAccountUserDetailsService`.
-   Implemented `AuthService` (one-time setup check/creation with `BCryptPasswordEncoder`, login authentication) and `SetupAlreadyCompletedException`.
-   Implemented `SecurityConfig` (stateless JWT cookie auth, `CookieCsrfTokenRepository`, redirect to `/setup` or `/login` when unauthenticated) and `AuthController` (`/setup`, `/login`, `/logout`) with `SetupForm`, `LoginForm`, `setup.html`, `login.html`, and updated `index.html`.
-   Verified test suite with `./mvnw test -Dspring.profiles.active=test`: 24/24 tests passing (`CourseProgressTrackerApplicationTests`, `JwtServiceTest`, `AuthServiceTest`, `AuthControllerTest`).

Completed in Milestone 2:
-   Added Flyway migration `V2__create_course_module_topic.sql` (`course`, `module`, `topic` tables with FK cascades, check constraints, and ordering indexes).
-   Implemented `Course`, `CourseModule`, `Topic` entities, `ProgressMode` and `TopicStatus` enums, and Spring Data JPA repositories (`CourseRepository`, `CourseModuleRepository`, `TopicRepository`).
-   Implemented `CourseService`, `ModuleService`, `TopicService`, `CourseDetailView`, `ResourceNotFoundException` (404 handling in `GlobalExceptionHandler`), and Bean-Validated DTOs (`CourseForm`, `ModuleForm`, `TopicForm`).
-   Implemented `CourseController`, `ModuleController`, `TopicController`, shared navbar fragment (`fragments/nav.html`), and Thymeleaf views (`courses/list.html`, `courses/detail.html`, `courses/edit.html`).
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 33/33 tests passing (`CourseServiceTest` 4, `CourseControllerTest` 5, plus Milestone 1 tests 24).

Completed in Milestone 3:
-   Implemented `CourseProgress` and `OverallProgress` DTOs.
-   Implemented `ProgressService` using `BigDecimal` arithmetic (1-decimal `HALF_UP` rounding): equal-weight calculation, weighted calculation with missing/non-positive weight detection, and arithmetic-mean overall progress across active courses (excluding archived courses).
-   Added batch topic query `TopicRepository.findAllByCourseIdIn` to avoid N+1 queries on `/courses` and `/`.
-   Integrated progress bars, badges, missing-weight warnings, and overall progress into `CourseController`, `HomeController`, `courses/list.html`, `courses/detail.html`, and `index.html`.
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 38/38 tests passing (`ProgressServiceTest` 5 + Milestones 1–2 tests 33).

Completed in Milestone 4:
-   Added Flyway migration `V3__create_academic_task.sql` (`academic_task` table with FK to `course`, status/type/priority checks, paired marks range checks, and due-date/course indexes).
-   Implemented `AcademicTask`, `TaskType`, `TaskPriority`, `TaskStatus`, `AcademicTaskRepository`, `TaskForm`, `TaskView`, and `DomainValidationException`.
-   Implemented `TaskService` (CRUD, due-date ordering, timezone-aware `LocalDateTime` conversion, overdue calculation excluding completed tasks, paired marks validation, and course/status/type/overdue filtering).
-   Implemented `TaskController` (`/tasks`, `/tasks/{id}/edit`, `/tasks/{id}/complete`, `/tasks/{id}/delete`), added Tasks link to `fragments/nav.html`, and created `tasks/list.html` and `tasks/edit.html`.
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 46/46 tests passing (`TaskServiceTest` 3, `TaskControllerTest` 5 + Milestones 1–3 tests 38).

Completed in Milestone 5:
-   Added Flyway migration `V4__create_study_session_and_timer.sql` (`study_session` and `timer_state` tables, with `UNIQUE(singleton_lock)` enforcing at most one active timer at the DB level).
-   Implemented `StudySession`, `StudySource` (`MANUAL`, `TIMER`), `TimerState`, `TimerStatus` (`RUNNING`, `PAUSED`), `StudySessionRepository`, `TimerStateRepository` (with `PESSIMISTIC_WRITE` lock for timer state transitions), and `TopicRepository.existsByIdAndModuleCourseId` / `findAllWithModuleAndCourse`.
-   Implemented `ManualSessionForm`, `StudySessionView`, `TimerView`, `StudySessionService` (manual logging, topic-course validation, timezone-aware formatting, delete, total duration), and `StudyTimerService` (start, pause, resume, idempotent stop creating a single `StudySession` and deleting `TimerState`, excluding paused intervals).
-   **Restart behavior (documented):** Timer state (`status`, `started_at`, `accumulated_seconds`, `last_resumed_at`) is persisted in PostgreSQL. On application restart, a `PAUSED` timer retains `accumulated_seconds` and excludes downtime; a `RUNNING` timer continues from `last_resumed_at` without losing state or creating duplicate sessions.
-   Implemented `StudyController` (`/study`, `/study/manual`, `/study/timer/{start,pause,resume,stop}`, `/study/session/{id}/delete`), created `study/index.html`, and added the Study link to `fragments/nav.html`.
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 57/57 tests passing (`StudyTimerServiceTest` 5, `StudySessionServiceTest` 2, `StudyControllerTest` 4 + Milestones 1–4 tests 46).

Completed in Milestone 6:
-   Added Flyway migration `V5__create_weekly_goal.sql` (`weekly_goal` table keyed by `week_start` Monday `DATE` with positive `target_minutes` check, preserving weekly goal history).
-   Implemented `WeeklyGoal`, `WeeklyGoalRepository`, and `StudySessionRepository.sumDurationSecondsBetween`.
-   Implemented `WeeklyGoalForm`, `WeeklyGoalSummary`, `ActivityDay`, `StreakSummary`, `GoalService` (ISO Monday–Sunday week boundaries in configured `app.timezone`, `BigDecimal` 1-decimal completion % with 100% display cap), and `StreakService` (daily aggregation, configurable qualifying threshold `app.streak.min-seconds:60`, current/longest streak, missed-day reset, 28-day activity calendar).
-   Implemented `GoalController` (`/goals`, `/goals/weekly`), `goals/index.html`, activity calendar CSS in `app.css`, and added Goals link to `fragments/nav.html`.
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 66/66 tests passing (`GoalServiceTest` 3, `StreakServiceTest` 3, `GoalControllerTest` 3 + Milestones 1–5 tests 57).

Completed in Milestone 7:
-   Implemented `CourseAnalyticsItem`, `DailyStudyPoint`, `DashboardSummary`, and `DashboardService` (consolidating overall progress, active course progress & study minutes, projected finish date when `>= 7` days of history and positive completion exist, upcoming & overdue tasks, weekly goal, streak, recent sessions, and 7-day study bar chart).
-   Updated `HomeController` (`/`), `templates/index.html` (summary cards, lightweight CSS 7-day bar chart, active courses table, upcoming/overdue tasks, recent sessions, empty states), and `app.css`.
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 71/71 tests passing (`DashboardServiceTest` 3, `HomeControllerTest` 2 + Milestones 1–6 tests 66).

Completed in Milestone 8:
-   Configured local Spring Cache constants in `CacheConfig` (`dashboardSummary`, `overallProgress`) and created `@EvictAnalyticsCaches` meta-annotation.
-   Added `@Cacheable` to `DashboardService.getDashboardSummary()` and `ProgressService.calculateOverallProgress()`.
-   Added cache eviction (`@CacheEvict` / `@EvictAnalyticsCaches`) on all mutating service methods (`CourseService`, `ModuleService`, `TopicService`, `TaskService`, `StudySessionService`, `StudyTimerService.stopTimer`, `GoalService`).
-   Verified full test suite with `./mvnw test -Dspring.profiles.active=test`: 72/72 tests passing (`CacheInvalidationTest` 1 + Milestones 1–7 tests 71).

Completed in Milestone 9:
-   Verified `compose.yaml` (PostgreSQL 16 bound to `127.0.0.1:5432` with persistent `pgdata` volume and healthcheck) and updated `.env.example` with `APP_STREAK_MIN_SECONDS=60`.
-   Updated `README.md` with local setup, Docker/Compose database startup, build/run commands, test commands, database backup/restore, and timer restart recovery documentation.
-   Verified `./mvnw clean package -Dspring.profiles.active=test`: 72/72 tests passing and executable JAR built (`target/tracker-0.0.1-SNAPSHOT.jar`).
-   Verified clean local startup of the packaged JAR against PostgreSQL (`http://127.0.0.1:8080/actuator/health` returned `{"groups":["liveness","readiness"],"status":"UP"}`).

Post-milestone fix (2026-12-01):
-   Fixed stale dashboard cache: `dashboardSummary` holds time-dependent data (overdue/upcoming tasks, today's streak, current week goal, 7-day chart) but had no expiry. Added `DashboardCacheRefresher` (`@EnableScheduling` + `@Scheduled` `@CacheEvict`) that evicts it every `app.cache.dashboard-refresh-ms` (default 60000 ms). No new dependency.
-   Added `CacheInvalidationTest.scheduledRefreshEvictsDashboardCacheForTimeDependentData`. Full suite: 74/74 passing (run against a disposable PostgreSQL container).
-   Fixed "unexpected error" page when saving a topic edit (e.g. setting a weight): `TopicController.updateTopic` navigated lazy `Topic.module.course` outside a transaction (`open-in-view: false`) → `LazyInitializationException`. Added `TopicService.getCourseIdForTopic` (transactional) and non-transactional regression `TopicControllerTest`. Full suite: 75/75 passing (disposable PostgreSQL container).
-   Known risk (not changed): integration tests call `deleteAll()` and `application-test.yml` points at the same `course_tracker` database used for local runs, so running tests wipes local app data.

Not yet started:
-   None (all planned milestones 0–9 are complete).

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
