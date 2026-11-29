# 08 — Implementation Plan

Implement one milestone at a time. Do not ask the coding agent to generate the entire application in one pass.

## Milestone 0 — Project foundation
- Confirm compatible Java and Spring Boot versions.
- Create Maven project and package structure.
- Configure Thymeleaf, PostgreSQL, Spring Data JPA, Validation, Cache, and security dependency.
- Add environment-based local configuration.
- Add Docker Compose for PostgreSQL with persistent volume.
- Add Git ignore rules and safe sample configuration.
**Exit criteria:** Application starts locally and connects to PostgreSQL; no secrets committed.

## Milestone 1 — Authentication
- First-run account setup.
- Password hashing.
- JWT issue/validation.
- HttpOnly cookie and CSRF-safe browser flow.
- Protected pages and logout.
**Exit criteria:** Setup is one-time; login works; protected pages reject unauthenticated requests.

## Milestone 2 — Course structure
- Course CRUD/archive.
- Module CRUD/order.
- Topic CRUD/status/order.
- Database constraints and validation.
**Exit criteria:** Course hierarchy persists and survives restart.

## Milestone 3 — Progress engine
- Equal progress.
- Weighted progress.
- Missing-weight handling.
- Overall progress.
- Unit tests.
**Exit criteria:** All calculation tests pass and UI matches calculations.

## Milestone 4 — Academic tasks
- Task CRUD.
- Due-date ordering and overdue logic.
- Filters and validation.
**Exit criteria:** Upcoming/overdue lists are correct.

## Milestone 5 — Study sessions and timer
- Manual session logging.
- Persistent timer state.
- Start/pause/resume/stop.
- Session history and totals.
**Exit criteria:** No duplicate sessions; paused time excluded; restart behavior is safe and documented.

## Milestone 6 — Goals and streaks
- Weekly target.
- Weekly totals.
- Streak calculation.
- Activity calendar.
**Exit criteria:** Week boundaries and missed-day behavior are tested.

## Milestone 7 — Dashboard and analytics
- Dashboard summaries.
- Charts using a lightweight approach.
- Course and study analytics.
- Projected finish estimate only after formula approval.
**Exit criteria:** Dashboard metrics reconcile with database records.

## Milestone 8 — Caching and quality
- Add Spring Cache to justified read-heavy queries.
- Implement cache invalidation.
- Run unit, integration, and MVC tests.
- Review validation, security, and error handling.
**Exit criteria:** Tests pass; cache never serves stale values after mutations.

## Milestone 9 — Local packaging and handover
- Final Docker Compose configuration.
- Persistent database volume.
- README setup and recovery instructions.
- Build/run verification.
- Demo dataset only if explicitly requested; never insert fake data silently.
**Exit criteria:** A clean local setup can start the application and preserve user data.

## Development rule
At the end of each milestone, report:
1. Files changed.
2. Features implemented.
3. Tests run and results.
4. Known limitations.
5. Next milestone.
Do not proceed past a failed exit criterion without explaining the failure.
