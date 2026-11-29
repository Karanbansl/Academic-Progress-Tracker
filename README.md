# Course Progress Tracker — Documentation Pack

**Status:** Initial requirements baseline (v0.1)  
**Target:** Localhost-first Java web application  
**Purpose:** Source of truth for implementation with Google Antigravity.

## How to use this pack
1. Read `01_PRD.md` and `02_SRS.md` first.
2. Read `03_TRD.md`, `04_DATABASE_DESIGN.md`, and `05_APPLICATION_CONTRACTS.md` before implementation.
3. Follow `06_UI_UX_SPECIFICATION.md`, `07_TESTING_STRATEGY.md`, and `08_IMPLEMENTATION_PLAN.md`.
4. Follow `09_ANTIGRAVITY_RULES.md` throughout development.
5. Do not silently resolve items marked **OPEN DECISION**. Ask the project owner or keep the feature configurable and defer it.

## Document precedence
- Product scope and user-visible behavior: PRD.
- Detailed requirements and business rules: SRS.
- Technology and architecture: TRD.
- Persistence model: Database Design.
- Routes, validation, and request behavior: Application Contracts.
- Visual behavior: UI/UX Specification.
- Quality gates: Testing Strategy.
- Development order: Implementation Plan.
- AI coding behavior: Antigravity Rules.

If two documents conflict, stop and report the conflict. Do not choose one arbitrarily.

## Confirmed project decisions
- Localhost-first; no cloud deployment requirement for the initial release.
- Use the submitted stack: Java, Spring Boot, JWT authentication, Thymeleaf, Spring Data JPA, Spring Validation, Spring Cache, PostgreSQL, Git, GitHub, Docker, and Maven.
- Keep the implementation simple and functional. Avoid unnecessary infrastructure and abstractions.
- Course progress supports equal-topic weighting and custom topic weighting.
- Study time supports both a manual log and a timer.
- A missed qualifying study day resets the streak.
- A single person uses the local installation at a time initially. No social, sharing, leaderboard, or collaboration features are in initial scope.
- Do not permanently design the product around social collaboration. Revisit account model only if multi-account use is requested later.

## Open decisions (must not be invented)
1. Whether custom weights apply only to topics or whether modules also receive weights. Proposed simple default: topic-level weights; modules are organizational groups.
2. Minimum study duration for a streak day. Proposed simple default: any valid recorded study session of at least one minute.
3. Visual theme: light, dark, or switchable. Proposed default: clean light theme, with theme choice deferred.
4. Exact Java and Spring Boot versions. Choose compatible stable versions at project setup and record them in the build files.
5. Exact projected-finish estimation formula and minimum history window. Proposed initial rule is documented in the SRS and should be reviewed before implementation.

## Non-goals for initial release
- Social profiles, friends, sharing, leaderboards, collaboration.
- Cloud hosting, multi-device synchronization, mobile apps.
- Email, SMS, push notifications, external calendar integrations.
- AI-generated study plans or external AI services.
- Payments, subscriptions, multi-tenant administration.
