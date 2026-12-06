# Changelog

All notable changes to StudyMatch are listed here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.0] - 2026-12

First complete release. Sprint 3 added group formation with explanations, manual adjustment and comparison of formations, course-specific competencies, academic management, a student workspace, development goals, the portfolio, account management, a consistent and accessible user interface, and the quality and security reports.

### Added

**Group formation and matching**
- Matching service with two strategies: COMPLEMENTARY (mixed strengths) and SIMILAR (similar levels) (#121).
- Group size distribution that splits any class into groups of 4–5 students (#87).
- Formation data model and endpoints to create, generate, list and open formations (`/api/formations`) (#86, #131).
- Explanation data for each group: competency coverage, weak competencies and why the group was formed (#123).
- Formation wizard to choose students, strategy and group size (#125), connected to the backend with saved results and matching statistics (#144).
- Formation results screen with the competency explanation of each group (#126).
- Formation history with search, strategy filtering and access to saved formations (#139).
- Manual move and swap of students between groups: API with group-size validation and score recalculation (#140) and an "Adjust groups" section on the saved formation screen (#150).
- Comparison of two saved formations: scores, competency coverage, weak competencies, group composition and a warning when the students differ (#166).

**Courses, competencies and academic management**
- Academic management for administrators: enrol students in a degree and assign teachers to curricular units. Teachers only see students of their degrees and record grades only for their own units (#146).
- Course-specific competency catalogues: each degree publishes its own eight skills, and teachers configure the weights of their curricular units (#151).

**Students**
- Onboarding wizard: 4-step self-assessment of the 8 skills for students without grades (#90).
- First-login flow: students without competency data are sent to the onboarding wizard (#132).
- Development goals: backend endpoints (#130) and a goals screen, with goals shown as chips on the profile (#134).
- Portfolio page with competencies and academic history, exportable as PDF (#129).
- Student workspace ("My activities"): projects linked to curricular units, teammates, active or completed projects and group messages (#155).

**Administrators and teachers**
- Dashboard with the number of students, ready profiles, cold-start students and formations, plus the latest formations (#138, #147).
- User management screen: create and edit accounts, assign roles, link student accounts, activate or deactivate accounts and reset passwords (#88, #136).

**Quality and security documentation**
- Postman collection with automated checks for the main API endpoints and all three roles (`docs/postman`) (#137, #154).
- JaCoCo coverage baseline (#141), SonarQube static analysis baseline (#157) and two measured quality improvements (#159) (`docs/quality`).
- JMeter baseline and load tests (`docs/performance`) (#142).
- Manual security tests, 96 scenarios (`docs/security/manual-security-tests.md`) (#156).
- OWASP ZAP assessment (`docs/security/zap-assessment.md`) (#161).
- Final design documentation (#143), UX review and demo rehearsal (#158).

### Changed
- Student profile redesigned with a clearer competency visualization (#106).
- Shared UI kit (data table, form field, empty, error and loading states, confirmation dialog, status chip) used across the screens (#127); the student list, student form and academic history were restyled with it (#149, #152).
- Responsive and accessibility pass: every screen works at 360, 768 and 1280 px, has a meaningful page title and no console errors (#160).
- Role rules updated: teachers may record grades for their assigned curricular units (#146).
- API input is validated through DTOs, and errors are returned in one consistent format (#122).
- README rewritten for the final version (#133).

### Fixed
- Removed unused template files and set the correct page title (#89).
- Filled test gaps from Sprint 2 (#92).
- Extended matching regression and optimisation tests (#124).
- User endpoints reject invalid email formats and excessive input lengths with HTTP 400 (#167). Password limits are measured in UTF-8 bytes for BCrypt.
- Account creation maps insert-time integrity violations to HTTP 409, including concurrent duplicate email creation (#171).
- Added CSP, X-Frame-Options and X-Content-Type-Options to the local Vite development and built-preview servers, with policy regression tests (#168).

### Known limitations
- The JWT is stored in `localStorage`, and logout only removes it from the browser; the token is not revoked on the server (see `docs/auth.md`).
- There is no limit on failed login attempts (manual security tests).
- All four Q5 remediation issues (#162–#165) have been addressed in code. The active ZAP scan has not been repeated after the fixes.
- Account creation uses a generic duplicate-email conflict message for insert-time integrity violations; a real concurrent database test is still recommended.
- Actual production hosting must provide HTTPS and equivalent frontend security headers; Vite preview is only for local verification.
- Group messages refresh every four seconds; there are no notifications, attachments or message search.
- The frontend production bundle is larger than 500 kB (build warning only).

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