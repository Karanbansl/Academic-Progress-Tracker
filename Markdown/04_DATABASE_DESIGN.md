# 04 — Database Design

## 1. Design principles
- PostgreSQL is the source of truth.
- Use generated primary keys (UUID or identity strategy; select one consistently at project setup).
- Use foreign keys and database constraints.
- Keep the initial domain model simple.
- The local installation is used by one person at a time. Do not build collaboration or sharing tables.
- Authentication needs one local account record; avoid implementing multi-tenant features in the initial release.

## 2. Proposed entities

### LocalAccount
- `id` primary key
- `username` unique, not null
- `password_hash` not null
- `created_at` not null
- `updated_at` not null

Only one account may be created through the first-run setup flow. Public registration is not part of the initial release.

### Course
- `id` primary key
- `name` not null
- `description` nullable
- `progress_mode` not null: `EQUAL` or `WEIGHTED`
- `archived` not null, default false
- `created_at`, `updated_at`

### Module
- `id` primary key
- `course_id` foreign key → Course
- `title` not null
- `description` nullable
- `order_index` not null
- `created_at`, `updated_at`

### Topic
- `id` primary key
- `module_id` foreign key → Module
- `title` not null
- `description` nullable
- `status` not null: `NOT_STARTED`, `IN_PROGRESS`, `COMPLETED`
- `weight` nullable until weighted mode requires it; if present, must be positive
- `order_index` not null
- `created_at`, `updated_at`

### AcademicTask
- `id` primary key
- `course_id` foreign key → Course
- `title` not null
- `description` nullable
- `type` not null: `ASSIGNMENT`, `QUIZ`, `EXAM`, `PROJECT`, `OTHER`
- `due_at` not null
- `priority` not null: `LOW`, `MEDIUM`, `HIGH`
- `status` not null: `PENDING`, `IN_PROGRESS`, `COMPLETED`
- `marks_obtained` nullable
- `maximum_marks` nullable
- `created_at`, `updated_at`

### StudySession
- `id` primary key
- `course_id` foreign key → Course
- `topic_id` nullable foreign key → Topic
- `started_at` nullable for manual sessions if a start instant is not supplied; prefer a common `session_start` value for both types
- `duration_seconds` not null, positive
- `source` not null: `MANUAL`, `TIMER`
- `notes` nullable
- `created_at`, `updated_at`

Enforce in service logic that a non-null topic belongs to the selected course.

### TimerState
- `id` primary key
- `status` not null: `RUNNING`, `PAUSED`
- `course_id` foreign key → Course
- `topic_id` nullable foreign key → Topic
- `started_at` not null
- `accumulated_seconds` not null, default 0
- `last_resumed_at` nullable
- `created_at`, `updated_at`

At most one active TimerState may exist. Enforce this with a database uniqueness strategy or a single-row state design plus transactional service checks. Choose one implementation and test concurrency/repeated requests.

### WeeklyGoal
- `id` primary key
- `target_minutes` not null and positive
- `week_start_day` optional if user-configurable; otherwise use the agreed locale convention
- `created_at`, `updated_at`

If only one current goal is supported, enforce that in application logic and database design.

## 3. Relationships
- Course 1 → many Modules.
- Module 1 → many Topics.
- Course 1 → many AcademicTasks.
- Course 1 → many StudySessions.
- Topic 0/1 → many StudySessions.
- Course 1 → many StudySessions.
- LocalAccount: one local account for authentication. Domain records do not need account foreign keys while the app is explicitly single-account. Revisit before introducing multiple accounts.

## 4. Constraints and indexes
- Non-empty course/module/topic/task names.
- `weight > 0` when not null.
- `duration_seconds > 0`.
- `target_minutes > 0`.
- `maximum_marks > 0` when supplied.
- `0 <= marks_obtained <= maximum_marks`.
- Foreign keys must prevent orphan records.
- Index task due date/status.
- Index study-session start date/time.
- Index course/module/topic foreign keys and ordering columns.

## 5. Delete behavior
Recommended initial policy:
- Deleting a course requires explicit confirmation and deletes its modules/topics and associated tasks/sessions/timer state in one transaction, or use archive instead.
- Deleting a module deletes its topics; handle study sessions referencing those topics consistently (set topic reference null or delete associated sessions only after explicit confirmation).
- Deleting a topic should preserve study history by setting `topic_id` to null where possible.
- Never silently cascade-delete study history without a clear user-facing warning.

## 6. ER diagram

```mermaid
erDiagram
    LOCAL_ACCOUNT {
        id PK
        username UK
        password_hash
        created_at
    }
    COURSE ||--o{ MODULE : contains
    MODULE ||--o{ TOPIC : contains
    COURSE ||--o{ ACADEMIC_TASK : schedules
    COURSE ||--o{ STUDY_SESSION : records
    TOPIC o|--o{ STUDY_SESSION : optionally_tracks
    COURSE ||--o| TIMER_STATE : active_timer_for
    TOPIC o|--o| TIMER_STATE : optionally_tracks
    LOCAL_ACCOUNT {
        id PK
        username UK
        password_hash
    }
    COURSE {
        id PK
        name
        progress_mode
        archived
    }
    MODULE {
        id PK
        course_id FK
        title
        order_index
    }
    TOPIC {
        id PK
        module_id FK
        title
        status
        weight
        order_index
    }
    ACADEMIC_TASK {
        id PK
        course_id FK
        title
        type
        due_at
        priority
        status
    }
    STUDY_SESSION {
        id PK
        course_id FK
        topic_id FK
        duration_seconds
        source
    }
    TIMER_STATE {
        id PK
        course_id FK
        topic_id FK
        status
        started_at
        accumulated_seconds
    }
```

## 7. Open schema decisions
- UUID vs identity primary keys.
- Whether manual session start time is mandatory.
- Whether weekly goal history is retained or only the current goal is stored.
- Whether a topic's weight is required only when switching to weighted mode or always optional.
- Final timer-state concurrency implementation.
