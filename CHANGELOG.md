# Changelog

All notable changes to StudyMatch are listed here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.0] - 2026-12

First complete release. Sprint 3 added group formation, development goals, the portfolio, account management and a consistent user interface.

### Added

**Group formation and matching**
- Matching service with two strategies: COMPLEMENTARY (mixed strengths) and SIMILAR (similar levels) (#121).
- Group size distribution that splits any class into groups of 4–5 students (#87).
- Formation data model and endpoints to create, generate, list and open formations (`/api/formations`) (#86, #131).
- Explanation data for each group: competency coverage and why the group was formed (#123).
- Formation wizard to choose students, strategy and group size (#125).
- Formation results screen with the competency explanation of each group (#126).
- Formation history with search, strategy filtering and access to saved formations (#139).
- Manual student move and swap API with group-size validation and score recalculation (#140).

**Students**
- Development goals: backend endpoints to add, list and delete goals per skill (#130).
- Development goals screen for students, and goals shown as chips on the profile (#134).
- Portfolio page with competencies and academic history, exportable as PDF (#129).
- Onboarding wizard: 4-step self-assessment of the 8 skills for students without grades (#90).
- First-login flow: students without competency data are sent to the onboarding wizard (#132).

**Accounts and security**
- Account management endpoints for administrators: list, create and update users, change passwords (`/api/users`) (#88).
- Authentication tests for login, tokens and role checks (#128).
- Administrator user management screen with account creation, editing, activation and password resets (#136).

**User interface**
- Shared UI kit (data table, form field, empty, error and loading states, confirmation dialog, status chip), used across the screens (#127).

**Software quality**
- Dashboard statistics endpoint restricted to administrators and teachers (#138).
- JaCoCo coverage measurement and documented coverage baseline (#141).

### Changed
- Student profile redesigned with a clearer competency visualization (#106).
- API input is validated through DTOs, and errors are returned in one consistent format (#122).
- README rewritten for the final version (#133).

### Fixed
- Removed unused template files and set the correct page title (#89).
- Filled test gaps from Sprint 2 (#92).
- Extended matching regression and optimisation tests (#124).

### Known limitations
- The JWT is stored in `localStorage`, and logout only removes it from the browser; the token is not revoked on the server (see `docs/auth.md`).
- Not included in this release: the dashboard and statistics, the user management screen, the formation history screen, manual move and swap of students between groups, and comparison of two formations.
- The frontend production bundle is larger than 500 kB (build warning only).
- Pending functionality: dashboard UI, manual group adjustment UI, formation wizard API integration, persistent competency explanations and comparison of formations.

## [0.2.0] - 2026-11 (Sprint 2)

### Added
- Security setup, user model and BCrypt password hashing (#69).
- Login endpoint with JWT authentication (#80).
- Role-based authorisation for `ADMIN`, `TEACHER` and `STUDENT` (#81).
- Login page and authentication context in the frontend (#82).
- Protected routes and role-based navigation (#85).
- Demo dataset of 23 students: 16 with academic records and 7 cold-start students (#67).
- H2 in-memory database for reproducible backend tests (#66).
- Material UI component library, central theme and Inter font (#61).
- App shell with sidebar navigation (#62).
- Design decision documents for UI, matching and authentication (#59, #60, #68).

### Changed
- The profile API reports missing information instead of empty values (#83).

## [0.1.0] - 2026-10 (Sprint 1)

### Added
- Backend (Spring Boot) and frontend (React, Vite) project setup (#7, #8).
- Student entity, REST API, list, create and edit screens (#22, #23, #26).
- Student search by name or institutional number (#31, #42).
- Academic history model and screen with grade entry (#24, #28).
- Competency model, skill mappings and profile calculation service (#25, #27).
- Cold-start strategy: competencies from the self-assessment when a student has no grades (#30).
- The 8 skills seeded, with `GET /api/skills` (#38).
- Onboarding questionnaire wording and global CSS (#39, #40).

### Fixed
- Competencies with no evidence return `null` instead of 0 (#32).