# 05 — Application Contracts

This document defines the initial server-rendered route and service contracts. These are proposed contracts, not evidence that endpoints already exist. Keep names consistent across controllers, templates, tests, and navigation.

## 1. Page routes

| Method | Route | Purpose | Access |
|---|---|---|---|
| GET | `/setup` | First-run account setup | Only before account exists |
| POST | `/setup` | Create initial account | Only before account exists |
| GET | `/login` | Login page | Public |
| POST | `/login` | Authenticate and issue JWT cookie | Public |
| POST | `/logout` | Clear authentication cookie | Authenticated |
| GET | `/` | Dashboard | Authenticated |
| GET/POST | `/courses` | List/create courses | Authenticated |
| GET | `/courses/{id}` | Course details | Authenticated |
| GET/POST | `/courses/{id}/edit` | Edit course | Authenticated |
| POST | `/courses/{id}/archive` | Archive course | Authenticated |
| POST | `/courses/{id}/delete` | Delete course | Authenticated |
| POST | `/courses/{courseId}/modules` | Create module | Authenticated |
| POST | `/modules/{moduleId}/edit` | Edit module | Authenticated |
| POST | `/modules/{moduleId}/delete` | Delete module | Authenticated |
| POST | `/modules/{moduleId}/topics` | Create topic | Authenticated |
| POST | `/topics/{topicId}/edit` | Edit topic | Authenticated |
| POST | `/topics/{topicId}/status` | Change topic status | Authenticated |
| POST | `/topics/{topicId}/delete` | Delete topic | Authenticated |
| GET/POST | `/tasks` | List/create tasks | Authenticated |
| GET/POST | `/tasks/{id}/edit` | Edit task | Authenticated |
| POST | `/tasks/{id}/complete` | Complete task | Authenticated |
| POST | `/tasks/{id}/delete` | Delete task | Authenticated |
| GET | `/study` | Study tracking page | Authenticated |
| POST | `/study/manual` | Save manual session | Authenticated |
| POST | `/study/timer/start` | Start timer | Authenticated |
| POST | `/study/timer/pause` | Pause timer | Authenticated |
| POST | `/study/timer/resume` | Resume timer | Authenticated |
| POST | `/study/timer/stop` | Stop and save timer session | Authenticated |
| GET/POST | `/goals/weekly` | View/update weekly goal | Authenticated |
| GET | `/analytics` | Detailed analytics | Authenticated |

Use POST for state-changing browser actions. Do not use GET for delete, complete, timer mutation, or logout.

## 2. Form and validation contracts
- Use dedicated form/DTO classes rather than binding entities directly.
- Use Bean Validation for required fields, lengths, ranges, and formats.
- Validate relationships in the service layer.
- On validation failure, redisplay the form with field-level errors and preserve safe entered values.
- On successful browser form submission, use Post/Redirect/Get to prevent accidental resubmission.
- Protect state-changing requests against CSRF.

## 3. Error behavior
- Invalid input: redisplay form with validation errors.
- Missing resource: show a not-found page or a clear 404 response.
- Duplicate first-run setup: reject safely.
- Invalid/expired JWT: redirect browser page requests to login; do not expose token details.
- Active timer conflict: show a clear message and preserve the existing timer.
- Unexpected error: show a generic user-facing message and log diagnostic details without secrets.

## 4. Core service contracts
Suggested service operations:
- `CourseService`: create/update/archive/delete/list/get.
- `ModuleService`: create/update/reorder/delete.
- `TopicService`: create/update/status/reorder/delete.
- `ProgressService`: calculate course and overall progress.
- `TaskService`: create/update/complete/delete/list upcoming/overdue.
- `StudySessionService`: create manual session, edit/delete session, list history and totals.
- `StudyTimerService`: start/pause/resume/stop/get active timer.
- `GoalService`: get/update weekly target and calculate weekly progress.
- `StreakService`: calculate current and longest streak.
- `DashboardService`: assemble dashboard data.
- `ProjectionService`: calculate or explain unavailable projected completion.

## 5. Progress calculation pseudocode

Equal mode:
```text
if topicCount == 0:
    return 0
return completedTopicCount / topicCount * 100
```

Weighted mode:
```text
if topicCount == 0 or any topic has missing/non-positive weight:
    return unavailable until weights are valid
totalWeight = sum(all topic weights)
completedWeight = sum(weights for completed topics)
if totalWeight == 0:
    return 0
return completedWeight / totalWeight * 100
```

Use decimal arithmetic, not floating-point arithmetic, for persisted weights and percentage calculations where practical.

## 6. Timer behavior
- Start: create one active timer with selected course/topic and start instant.
- Pause: add elapsed running seconds to accumulated seconds; mark PAUSED.
- Resume: set last-resumed instant; mark RUNNING.
- Stop: calculate final duration, persist one StudySession, clear active timer in one transaction.
- Repeated stop or stale requests must not create duplicate sessions.
- Validate selected topic belongs to selected course.
