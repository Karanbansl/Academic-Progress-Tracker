# 02 — Software Requirements Specification (SRS)

## 1. Conventions
- **MUST** indicates a required behavior.
- **SHOULD** indicates a recommended behavior unless a documented reason prevents it.
- Dates and times are interpreted in the machine's configured local timezone for the initial localhost release.
- Store timestamps consistently; use `Instant`/UTC for event timestamps where appropriate and convert for display. Store date-only values as `LocalDate`.

## 2. Functional requirements

### AUTH
- AUTH-01: On first launch, if no local account exists, show a setup flow to create the initial account.
- AUTH-02: Once the initial account exists, disable public registration.
- AUTH-03: Login must validate credentials and issue a signed JWT.
- AUTH-04: Logout must clear the JWT cookie in the browser.
- AUTH-05: Protected routes must reject requests without a valid, unexpired token.
- AUTH-06: Passwords must be hashed using a modern adaptive password encoder.
- AUTH-07: JWT signing secret must be supplied through local configuration/environment, not committed to Git.
- AUTH-08: Cookie should be HttpOnly and SameSite protected. Use Secure only when HTTPS is configured; document localhost behavior.
- AUTH-09: Apply CSRF protection appropriate to cookie-based authentication. Do not disable CSRF globally without a documented security design.

### COURSE
- COURSE-01: Create, edit, view, archive, and delete a course.
- COURSE-02: Course fields: name (required), optional description, optional color/icon, created timestamp, archived flag.
- COURSE-03: A course contains zero or more modules.
- COURSE-04: A module belongs to exactly one course.
- COURSE-05: A module contains zero or more topics.
- COURSE-06: A topic belongs to exactly one module.
- COURSE-07: Topic fields include title, optional description, status, order index, and optional positive weight.
- COURSE-08: Topic status is one of NOT_STARTED, IN_PROGRESS, COMPLETED.
- COURSE-09: Deleting a course must clearly warn that its modules, topics, tasks, and study-session associations will also be removed or otherwise handled. Choose and test one consistent policy.
- COURSE-10: Archived courses remain readable but are excluded from default active-course dashboard summaries.

### PROGRESS
- PROGRESS-01: Each course has a progress mode: EQUAL or WEIGHTED.
- PROGRESS-02: Equal progress = completed topic count / total topic count × 100.
- PROGRESS-03: If a course has no topics, progress is 0%, not NaN or 100%.
- PROGRESS-04: In weighted mode, progress = sum(weight of completed topics) / sum(weight of all topics) × 100.
- PROGRESS-05: Weighted mode requires every included topic to have a valid positive weight. The UI must guide the user to assign missing weights before weighted progress can be calculated.
- PROGRESS-06: If total weight is zero or no topics exist, progress is 0%.
- PROGRESS-07: Use decimal arithmetic and a consistent display rounding rule (recommended: one decimal place).
- PROGRESS-08: Switching mode must preserve topic statuses and weights.
- PROGRESS-09: Module-level weights are an OPEN DECISION. Do not implement them unless confirmed.
- PROGRESS-10: Overall progress should be the arithmetic mean of active course progress values unless a different rule is confirmed. Do not silently weight courses by topic count.

### TASK
- TASK-01: Task types: ASSIGNMENT, QUIZ, EXAM, PROJECT, OTHER.
- TASK-02: Task fields: title, optional description, course, due date/time, priority, status, optional obtained marks, optional maximum marks.
- TASK-03: Priority: LOW, MEDIUM, HIGH.
- TASK-04: Status: PENDING, IN_PROGRESS, COMPLETED.
- TASK-05: A task is overdue if it is not completed and its due date/time is earlier than the current local time.
- TASK-06: Completed tasks must not be shown as overdue.
- TASK-07: Marks are optional. If either marks field is supplied, both must be supplied; maximum marks must be positive and obtained marks must be between zero and maximum marks.
- TASK-08: A task must belong to a course in the initial domain model.
- TASK-09: Completing a task must not automatically complete a topic.

### STUDY SESSION
- STUDY-01: A session belongs to one course and may optionally belong to one topic within that course.
- STUDY-02: Manual entry accepts date/time, positive duration, and optional notes.
- STUDY-03: Timer supports start, pause, resume, and stop.
- STUDY-04: Only one active timer may exist at a time.
- STUDY-05: Paused time must not count as study duration.
- STUDY-06: Timer state must survive ordinary page navigation and application requests. Persistence across application process crashes should be handled safely using stored start/pause timestamps; do not rely only on browser JavaScript state.
- STUDY-07: A stopped timer creates or finalizes one study-session record; repeated stop requests must not create duplicates.
- STUDY-08: Study sessions must be editable or deletable with dashboard totals recalculated.
- STUDY-09: Prevent negative or zero durations.
- STUDY-10: Manual and timer sessions use the same persisted session model and are distinguished by source.

### GOALS AND STREAKS
- GOAL-01: User can set a weekly study-time target in minutes.
- GOAL-02: Weekly actual time is the sum of valid study-session durations in the configured local week.
- GOAL-03: Goal completion percentage = actual weekly minutes / target weekly minutes × 100. Display may be capped at 100%, but retain actual minutes.
- GOAL-04: Target must be positive.
- GOAL-05: Streak is based on qualifying local calendar days with study activity.
- GOAL-06: A missed qualifying day resets the current streak.
- GOAL-07: The minimum qualifying daily duration is an OPEN DECISION. Proposed default: at least one minute of valid recorded study.
- GOAL-08: Avoid counting the same calendar day more than once.
- GOAL-09: Editing/deleting sessions must cause streak and goal summaries to be recalculated.

### DASHBOARD AND ESTIMATION
- DASH-01: Dashboard displays overall progress, active course progress, upcoming tasks, overdue tasks, weekly study time, weekly goal completion, streak, and recent sessions.
- DASH-02: Upcoming task ordering is ascending by due date/time.
- DASH-03: Dashboard must have meaningful empty states.
- DASH-04: Projected finish date is an estimate, not a promise.
- DASH-05: Proposed simple estimation method: use recent topic-completion history to calculate average progress percentage points per week for that course; estimate remaining weeks = remaining percentage points / average weekly percentage-point gain.
- DASH-06: Do not show a projection until at least seven days of usable history and at least one positive completion interval exist.
- DASH-07: If no recent progress exists, show “Not enough progress history” rather than inventing a date.
- DASH-08: Estimation formula and history window are OPEN DECISIONS; review and approve before implementation.

## 3. Validation and edge cases
- Trim required text fields; reject blank titles/names.
- Reject negative weights, durations, marks, and goals.
- Handle courses with no modules/topics.
- Handle duplicate or missing records with clear 404/validation responses.
- Do not allow a topic from Course A to be attached to a session for Course B.
- Do not allow a timer to be started while another timer is active.
- Handle daylight-saving/timezone changes using local-date conversion from stored timestamps.
- Prevent division by zero in every percentage calculation.
- Use database transactions for multi-record operations.

## 4. Non-functional requirements
- NFR-01: Local operation must not require internet access after dependencies are downloaded and the application is built.
- NFR-02: PostgreSQL is the durable data store.
- NFR-03: Application must not erase data on restart.
- NFR-04: Validate all user input on the server, even when client-side validation exists.
- NFR-05: Passwords and JWT secrets must never appear in logs.
- NFR-06: Use clear, consistent error handling.
- NFR-07: Keep architecture monolithic and layered; no microservices.
- NFR-08: Provide automated tests for calculations, state transitions, validation, and persistence.
- NFR-09: Use pagination for potentially long task/session lists if needed.
- NFR-10: Cache only read-heavy data with clear invalidation; correctness takes priority over cache hit rate.
