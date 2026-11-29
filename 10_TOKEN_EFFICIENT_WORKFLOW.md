# 10 — Token-Efficient Antigravity Workflow

**Purpose:** Minimize unnecessary LLM context and token usage while completing the Course Progress Tracker reliably.

## 1. Important limitation
Zero token waste or guaranteed completion without token exhaustion is not possible. The model must spend tokens reading context, reasoning, generating code, and reporting results. This document reduces avoidable usage; it does not guarantee a fixed token budget or unlimited context.

## 2. Core operating rule
Work in small, independently verifiable tasks. Do not ask the agent to reread every document, explain obvious code, or regenerate files that already work.

## 3. Context loading
At the beginning of a task:
1. Read `README.md` and `09_ANTIGRAVITY_RULES.md` once per fresh context.
2. Read only the document sections relevant to the current milestone.
3. Inspect only the files needed for the requested change.
4. Use the existing project state and milestone notes; do not repeatedly summarize the entire project.
5. If context is lost or a new session starts, read `PROJECT_STATE.md` first (create and maintain this file as described below), then inspect only the relevant source files.

Do not repeatedly paste full documentation into prompts when the files are already available in the workspace.

## 4. Task sizing
- Implement one small feature or tightly related group of changes per task.
- Avoid prompts such as “build the entire application”.
- State the exact milestone, feature, acceptance criteria, and files/layers allowed to change.
- Do not refactor unrelated code.
- If a task expands unexpectedly, stop and propose a smaller sequence before proceeding.

## 5. Plan before editing
For each task, provide a compact plan:
- Goal (one sentence).
- Relevant requirements/acceptance criteria.
- Files likely to change.
- Tests to run.

Then implement. Do not produce a long tutorial or narrate every trivial action.

## 6. Reuse and minimal diffs
- Inspect existing code before creating new files or classes.
- Reuse existing patterns and dependencies.
- Do not duplicate utilities, validation, configuration, or business logic.
- Do not add dependencies unless necessary and approved.
- Do not rewrite working files for stylistic preference.
- Keep changes focused and avoid unrelated formatting churn.
- Never regenerate the project from scratch to fix a localized issue.

## 7. Verification without waste
- During development, run the narrowest relevant test first.
- At milestone completion, run the relevant test suite and Maven build.
- Do not repeatedly run the full build after every tiny edit unless required.
- Do not claim tests pass unless actually run.
- If a test fails, inspect the failure and make a targeted correction; do not repeatedly rerun unchanged failing commands.
- Report command results briefly.

## 8. Compact progress tracking
Create and maintain `PROJECT_STATE.md` at the project root. Keep it concise (ideally under 150 lines) and update it after each task or milestone.

It must contain:
- Current milestone and status.
- Completed features.
- Current architecture decisions that have been approved.
- Open decisions/blockers.
- Latest build/test status and exact commands.
- Next single task.
- Important files changed in the latest task.

Do not copy the PRD or all technical documents into this file. Link/reference document names and section headings instead.

Suggested format:

```markdown
# Project State
## Current milestone
Milestone 0 — In progress

## Completed
- ...

## Approved decisions
- ...

## Open decisions / blockers
- ...

## Verification
- `./mvnw test` — not run
- `./mvnw package` — not run

## Next task
- ...

## Latest changes
- ...
```

## 9. Response format
At the end of each task, respond using this compact structure:

```text
Done:
- ...

Changed:
- file/path
- file/path

Verification:
- command — PASS/FAIL/NOT RUN

Blockers:
- None / concise explanation

Next:
- One specific task
```

Do not include lengthy explanations unless asked. Do not repeat the original requirements or provide generic coding advice.

## 10. Context-window and token-budget discipline
- Prefer workspace documentation and concise task prompts over large repeated chat messages.
- Do not ask the model to print entire files when a diff or relevant excerpt is enough.
- Do not request repeated summaries of already summarized work.
- Do not generate multiple alternative implementations unless a decision is genuinely needed.
- Avoid speculative analysis and features outside the agreed scope.
- Keep logs and command output focused; inspect relevant error sections rather than dumping huge logs.
- For large files, inspect only the relevant sections first.
- Do not use web search for ordinary implementation tasks unless current external documentation is genuinely required.
- If a task requires substantial context, split it into stages and persist the outcome in `PROJECT_STATE.md`.

## 11. When to compact or start a fresh context
Start a fresh agent conversation/context when:
- The current context is becoming large or contains substantial irrelevant discussion.
- A milestone has been completed and its state is recorded.
- The agent begins forgetting constraints or repeating work.

Before switching:
1. Update `PROJECT_STATE.md`.
2. Ensure code changes are saved.
3. Record test/build results and unresolved issues.
4. Start the new context with a short instruction to read `PROJECT_STATE.md`, the relevant milestone section, and only the necessary source files.

Never assume the new context knows prior chat decisions that are not recorded in project files.

## 12. Safe default task prompt
Use this template for each Antigravity task:

```text
Implement only: [one specific feature/task].

Before editing:
- Read PROJECT_STATE.md.
- Read only the relevant sections of the project documentation.
- Inspect the existing implementation and identify the smallest required change.

Constraints:
- Follow 09_ANTIGRAVITY_RULES.md and the approved architecture.
- Do not change unrelated files or add dependencies without approval.
- Do not invent unresolved requirements.
- Keep the implementation minimal and consistent with existing patterns.

Acceptance criteria:
1. [observable criterion]
2. [observable criterion]
3. [relevant edge case]

Verification:
- Run the narrowest relevant tests.
- Report exact commands and outcomes.
- Update PROJECT_STATE.md.

Keep the final report concise. Do not implement the next task.
```

## 13. Priority rule
Correctness and data safety take priority over token savings. Never skip required tests, security checks, database backups, or review of destructive changes merely to save tokens.
