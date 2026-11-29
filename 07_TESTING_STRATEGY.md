# 07 — Testing Strategy

## 1. Principles
- Test business rules before visual polish.
- Test service-layer behavior independently of controllers.
- Use PostgreSQL for integration tests where database behavior matters; do not assume an in-memory database behaves identically.
- Tests must be repeatable and must not depend on existing personal data.

## 2. Unit tests
### Progress
- Equal mode with all topics incomplete.
- Equal mode with some/all topics complete.
- Empty course.
- Weighted mode with unequal weights.
- Weighted mode with missing or invalid weights.
- Switching modes does not change topic statuses.
- Rounding behavior and division-by-zero protection.

### Tasks
- Overdue pending task.
- Completed task whose due date is in the past.
- Due-now and future tasks.
- Invalid marks combinations and ranges.
- Task completion does not change topic status.

### Study sessions and timer
- Manual session validation.
- Start/pause/resume/stop duration arithmetic.
- Paused time excluded.
- Repeated stop does not duplicate a session.
- Cannot start a second active timer.
- Topic must belong to selected course.
- Session edit/delete updates aggregate calculations.

### Goals and streaks
- Weekly totals across week boundary.
- Goal percentage and zero/invalid target.
- Consecutive qualifying days.
- Missed day resets current streak.
- Multiple sessions on one day count as one streak day.
- Session edits/deletions recalculate streaks.

### Projection
- Insufficient history returns unavailable.
- No positive progress returns unavailable.
- Positive progress produces expected estimate.
- No negative or nonsensical estimate.

## 3. Integration tests
- Repository mappings and foreign keys.
- Course → module → topic persistence.
- Task persistence and ordering.
- Study session persistence.
- Timer state transaction behavior.
- Authentication setup, login, token expiry, and protected routes.
- Cookie flags and CSRF behavior.
- Dashboard aggregation against known fixtures.

## 4. MVC tests
- Successful form submissions redirect.
- Validation failures redisplay form.
- Missing IDs produce not-found behavior.
- Unauthenticated requests cannot access protected pages.
- State-changing actions reject invalid CSRF requests.

## 5. Manual acceptance checklist
- First-run setup works once.
- Restarting the application preserves data.
- Login/logout work.
- Create a course, modules, and topics.
- Equal and weighted progress match hand-calculated results.
- Create and complete tasks.
- Record a manual session.
- Run a timer through pause/resume/stop.
- Set a weekly goal.
- Verify streak behavior across consecutive and missed days.
- Dashboard values match underlying records.
- Docker Compose startup and shutdown preserve PostgreSQL data.
