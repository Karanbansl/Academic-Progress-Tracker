# Course Progress Tracking System

A local-first Spring Boot + Thymeleaf web application for students to organize courses (modules & topics), track completion progress, manage academic tasks/deadlines, log study sessions or run a persistent study timer, set weekly study goals, and monitor study streaks and analytics.

## Tech Stack
- Java 21 / Spring Boot 4.2.0
- Spring Security (stateless HttpOnly JWT cookie + CSRF protection)
- Spring Data JPA + Flyway + PostgreSQL 16
- Thymeleaf + Spring Validation + Spring Cache
- Maven Wrapper (`./mvnw`) & Docker

## Local Setup

### 1. Configure environment variables
Copy `.env.example` to `.env` (never commit `.env` or real secrets):
```bash
cp .env.example .env
```
Set `DB_PASSWORD`, `POSTGRES_PASSWORD`, and a random 32+ character `JWT_SECRET`.

### 2. Start PostgreSQL (persistent volume `pgdata`)
Using Docker Compose:
```bash
docker compose --env-file .env up -d
```
If the `docker compose` plugin is not installed, start PostgreSQL directly with Docker:
```bash
docker run -d --name course-tracker-postgres \
  -e POSTGRES_DB=course_tracker \
  -e POSTGRES_USER=course_tracker_user \
  -e POSTGRES_PASSWORD=local_dev_pw \
  -p 127.0.0.1:5432:5432 \
  -v pgdata:/var/lib/postgresql/data \
  postgres:16-alpine
```

### 3. Build & Run
Run the full test suite and build the executable JAR:
```bash
./mvnw clean package -Dspring.profiles.active=test
```
Start the application locally (binds to `http://127.0.0.1:8080`):
```bash
set -a; source .env; set +a
java -jar target/tracker-0.0.1-SNAPSHOT.jar
```
On first visit, `http://127.0.0.1:8080` redirects to `/setup` to create the initial local account.

### 4. Running Tests
```bash
DB_PASSWORD=local_dev_pw ./mvnw test -Dspring.profiles.active=test
```

## Backup, Recovery & Timer Behavior
- **Database persistence:** PostgreSQL data is stored in the named Docker volume `pgdata`. Stopping or recreating the container preserves data as long as `pgdata` is not removed.
- **Database backup:**
  ```bash
  docker exec course-tracker-postgres pg_dump -U course_tracker_user course_tracker > backup.sql
  ```
- **Database restore:**
  ```bash
  cat backup.sql | docker exec -i course-tracker-postgres psql -U course_tracker_user course_tracker
  ```
- **Timer recovery across restarts:** Active timer state (`timer_state`) is persisted in PostgreSQL. If the application restarts while a timer is `PAUSED`, accumulated study time is preserved and downtime is excluded. If restarted while `RUNNING`, elapsed time resumes from the persisted `last_resumed_at` timestamp without creating duplicate sessions.

---

## Documentation Pack
The project specifications and architecture documents are included in the repository root (`01_PRD.md` through `10_TOKEN_EFFICIENT_WORKFLOW.md`, `AGENTS.md`, and `PROJECT_STATE.md`).
