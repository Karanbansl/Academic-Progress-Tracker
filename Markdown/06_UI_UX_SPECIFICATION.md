# 06 — UI/UX Specification

## 1. Design direction
Visual theme is an OPEN DECISION. Proposed default: clean, minimal light interface with restrained accent colors. Do not spend time polishing visual details before core workflows work.

## 2. Application shell
- Sidebar navigation on desktop.
- Compact navigation for narrow screens.
- Main content area with consistent page title and primary action.
- Clear loading, empty, success, and error states.
- Accessible labels, keyboard navigation, visible focus indicators, and sufficient contrast.

## 3. Navigation
- Dashboard
- Courses
- Tasks
- Study Tracker
- Analytics
- Settings (only if settings are implemented)

## 4. Required pages

### Login / first-run setup
- Username and password fields.
- Clear validation feedback.
- Setup available only when no account exists.
- No public registration after setup.

### Dashboard
- Overall progress summary.
- Course progress list/cards.
- Upcoming deadlines and overdue count.
- Weekly study time and weekly goal progress.
- Current streak.
- Recent study sessions.
- Projected completion only when data is sufficient.

### Courses
- Course list with active/archived distinction.
- Create/edit course form.
- Course detail page with modules and topics.
- Progress mode selector: Equal or Weighted.
- Weighted mode must identify topics missing weights.
- Topic status controls and module/topic ordering controls.

### Tasks
- List and calendar-like date grouping if useful; do not add a complex calendar dependency.
- Filters by course, type, status, and priority.
- Clear overdue indicator.
- Create/edit form with optional marks.

### Study tracker
- Large timer display and start/pause/resume/stop controls.
- Course selector and optional topic selector.
- Manual session form.
- Recent session history and daily/weekly totals.
- Clearly distinguish timer and manual entries.

### Goals and analytics
- Weekly target editor.
- Actual vs target study time.
- Daily study activity heatmap/calendar.
- Course progress and study-time trends.
- Streak information.
- Explain when projected finish date is unavailable.

## 5. Interaction rules
- Confirm destructive actions.
- Do not rely on color alone to communicate status.
- Show validation beside the relevant field.
- Use sensible defaults but never silently invent due dates, weights, marks, or study durations.
- Keep forms short and group related fields.
- Use responsive layouts that remain usable on laptop and mobile browser widths.

## 6. Frontend implementation constraints
- Thymeleaf is the rendering engine.
- HTML, CSS, and small amounts of vanilla JavaScript may support interactions.
- Do not introduce a JavaScript SPA framework.
- Do not put business calculations in JavaScript or templates; the server is authoritative.
