# 01 — Product Requirements Document (PRD)

## 1. Product summary
Course Progress Tracker is a private, localhost-first web application that helps a student organize courses, track learning progress, manage academic deadlines, record study time, maintain study goals and streaks, and view progress analytics.

## 2. Product goals
- Make course progress visible and measurable.
- Organize learning content as courses → modules → topics.
- Track assignments, quizzes, exams, projects, and other deadlines.
- Record study sessions through either a timer or manual entry.
- Encourage consistency through weekly goals and study streaks.
- Provide useful dashboard summaries without requiring cloud services.

## 3. Intended user and operating model
- Initial installation is used by one person at a time on localhost.
- The application has authentication because JWT authentication is part of the submitted stack.
- Initial release does not provide public registration, social features, sharing, or collaboration.
- Initial account setup should create one local account; subsequent use requires login.
- Do not build multi-user administration or collaboration unless explicitly requested later.
- Keep domain logic reasonably separated from authentication so future changes do not require rewriting course logic.

## 4. In-scope features
### 4.1 Authentication
- First-run local account setup.
- Login and logout.
- Passwords stored as secure password hashes, never plaintext.
- Protected application pages.
- JWT-based authentication.

### 4.2 Course organization
- Create, view, edit, archive, and delete courses.
- A course contains modules.
- A module contains topics.
- Topics have statuses: Not Started, In Progress, Completed.
- Topic ordering can be changed.
- Modules organize topics and do not automatically imply completion.

### 4.3 Progress tracking
- Equal-weight mode: each topic contributes equally within its course.
- Weighted mode: topic weights determine each topic's contribution.
- Display course-level progress and overall progress.
- Switching modes must not delete or rewrite topic completion data.
- Do not count assignments or study sessions as topic completion automatically.

### 4.4 Academic tasks
- Create, edit, view, complete, and delete academic tasks.
- Supported task types: Assignment, Quiz, Exam, Project, Other.
- Store title, optional description, course, due date/time, priority, status, and optional marks.
- Highlight upcoming and overdue tasks.

### 4.5 Study tracking
- Manual study-session entry.
- Timer-based study session with start, pause, resume, and stop.
- Associate a session with a course and optionally a topic.
- Store duration, date/time, method/source, and optional notes.
- Prevent more than one active timer at a time.

### 4.6 Goals and streaks
- Set a weekly study-time target.
- Show weekly actual study time and goal completion.
- Track consecutive qualifying study days.
- A missed qualifying day resets the current streak.
- The exact qualifying daily threshold remains an open decision.

### 4.7 Dashboard and analytics
- Overall progress.
- Course progress.
- Upcoming and overdue tasks.
- Study time for the current week.
- Weekly goal completion.
- Current streak.
- Recent study sessions.
- Projected completion estimate only when sufficient data exists.

## 5. Out of scope
- Social networking, public profiles, friends, sharing, leaderboards, collaborative courses.
- Cloud hosting or synchronization in the initial release.
- External notification providers and calendar integrations.
- AI-generated plans.
- Mobile-native applications.
- Redis or a separate cache server.
- Microservices.

## 6. Product quality goals
- Reliable local persistence across application restarts.
- Clear validation and helpful error messages.
- Responsive usable interface on common laptop and mobile browser sizes.
- No destructive database reset during normal startup.
- Simple setup and repeatable local startup.
- Important calculations are deterministic and tested.

## 7. Success criteria
- User can create a course with modules and topics.
- User can switch between equal and weighted progress and see correct results.
- User can create and manage academic tasks with deadlines.
- User can record study time manually and with the timer.
- Weekly goals and streaks reflect recorded sessions correctly.
- Dashboard summaries agree with underlying records.
- Application and PostgreSQL start locally using documented instructions.
- Automated tests cover key business rules and persistence behavior.
