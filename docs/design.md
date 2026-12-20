# StudyMatch Design Documentation

Final version for Sprint 3. It describes what is implemented in `main`.
Other documents: [auth.md](auth.md), [matching.md](matching.md), [academic-management.md](academic-management.md), [course-competencies.md](course-competencies.md), [student-workspace.md](student-workspace.md), [ui-decisions](ui-decisions), [quality/baseline.md](quality/baseline.md), [performance/performance-report.md](performance/performance-report.md), [postman/README.md](postman/README.md).

## 1. Overview

StudyMatch helps teachers form study groups. Each student gets a competency profile (8 competencies, values from 0 to 1). The teacher picks the students and a strategy, and the system builds the groups and explains them. The teacher can then move or swap students by hand. Students see their own groups, can chat with teammates and can follow the activity in their workspace.

Students are enrolled in one degree (course). Each degree has its own 8 competencies. Teachers are assigned to curricular units and only see the students and formations of their own degrees (see [academic-management.md](academic-management.md)).

Roles: `ADMIN`, `TEACHER`, `STUDENT`.

## 2. Architecture

```mermaid
flowchart LR
    Browser["React 19 + MUI + Vite (frontend)"] -->|"REST/JSON + JWT"| API["Spring Boot 4.1.1 (backend, Java 21)"]
    API --> Sec["Security: JWT filter + role rules"]
    API --> Svc["Services: matching, competency, formation, adjustment, academic scope, workspace"]
    Svc --> Repo["Spring Data JPA repositories"]
    Repo --> DB[("MySQL (dev) / H2 (tests)")]
```

Backend layers (package `upt.group5.studymatch`):

| Package | Content |
| --- | --- |
| `controller` | REST endpoints, no business logic |
| `service` | Business logic (matching, scores, formations, group adjustment, users, academic scope, student workspace) |
| `repository` | Spring Data JPA interfaces |
| `model` | JPA entities, enums and the in-memory `StudentCompetencyVector` |
| `dto` | Request/response objects (many are Java records) |
| `security`, `config` | JWT filter and service, `SecurityConfig`, demo data seeder |
| `exception` | `ApiExceptionHandler`, returns `{status, message}` |

Frontend (`frontend/src`): `pages/` (one file per screen), `components/` (layout, route guards, `ui/` shared kit), `api/` (axios calls), `hooks/` (`useFetch`, `useCurrentUser`, `useToast`), `context/` (auth), `theme/` (MUI theme), `utils/` (pure functions with tests).

## 3. Data model

```mermaid
erDiagram
    USER }o--o| STUDENT : "linked to (STUDENT accounts)"
    USER }o--o{ COURSE_UNIT : "teaches (teacher_course_units)"
    COURSE ||--o{ STUDENT : "enrolled in"
    COURSE }o--o{ SKILL : "8 skills per degree (course_skills)"
    FORMATION }o--o| COURSE_UNIT : "activity unit (optional)"
    STUDY_GROUP ||--o{ GROUP_MESSAGE : has
    STUDENT ||--o{ GROUP_MESSAGE : sends
    STUDENT ||--o{ ACADEMIC_RECORD : has
    COURSE_UNIT ||--o{ ACADEMIC_RECORD : "graded in"
    COURSE ||--o{ COURSE_UNIT : contains
    COURSE_UNIT ||--o{ COURSE_UNIT_SKILL : "teaches (weight)"
    SKILL ||--o{ COURSE_UNIT_SKILL : ""
    STUDENT ||--o{ SELF_ASSESSMENT : answers
    SKILL ||--o{ SELF_ASSESSMENT : ""
    STUDENT ||--o{ DEVELOPMENT_GOAL : sets
    SKILL ||--o{ DEVELOPMENT_GOAL : ""
    FORMATION ||--o{ FORMATION_STUDENT : selects
    STUDENT ||--o{ FORMATION_STUDENT : ""
    FORMATION ||--o{ STUDY_GROUP : produces
    STUDY_GROUP ||--o{ GROUP_MEMBER : has
    STUDENT ||--o{ GROUP_MEMBER : ""
```

Main points:
- `User` has email, password hash (BCrypt), role, active flag and an optional link to a `Student`.
- `Skill` is a competency. Each `Course` (degree) has its own set of 8 skills (`course_skills`). `CourseUnitSkill` links a course unit to a skill with a weight.
- `Student` is enrolled in one `Course`. A teacher `User` has a set of assigned course units (`teacher_course_units`).
- `Formation` has a name, a strategy (`COMPLEMENTARY` or `SIMILAR`), creation date, the id of the user who created it, an optional course unit (the activity) and an optional completion date.
- `GroupMessage` is a chat message of a group (text, sender, time).
- `StudyGroup` has a number and a score. `GroupMember` has unique constraints so a student is in only one group per formation.
- Group explanations are calculated when needed and are **not stored** in the database.

## 4. Competency calculation

For each of the 8 skills, `CompetencyScoreService` gives one value between 0 and 1:
1. If the student has academic records for course units linked to the skill, the score is the weighted average of the unit grades: the sum of (average grade of the unit / 20 × weight of the skill in that unit), divided by the sum of the weights. Source `ACADEMIC`.
2. Otherwise, if the student has a self-assessment, the score is level / 3 (source `SELF_ASSESSMENT`).
3. Otherwise the value is missing. Matching treats a missing value as 0.

The 8 skills are the ones of the student's degree. A student can be used in a formation if they have academic records or a complete self-assessment of the 8 skills of their degree (`GET /api/formations/eligibility` lists the eligible students). `StudentCompetencyVectorService` builds the vector used by the algorithm.

## 5. Group formation

Flow:

```mermaid
sequenceDiagram
    participant T as Teacher
    participant F as Frontend
    participant B as Backend
    T->>F: choose students + strategy
    F->>B: GET /api/formations/eligibility
    F->>B: POST /api/formations
    F->>B: POST /api/formations/{id}/generate
    B->>B: build vectors, run algorithm, save groups
    B-->>F: groups with scores and explanations
    T->>F: move / swap a student (optional)
    F->>B: POST /api/formations/{id}/groups/move or /swap
    B-->>F: changed groups with new score
```

Algorithm (`MatchingAlgorithm`, details in [matching.md](matching.md)):
1. `GroupSizeDistributor` decides the group sizes.
2. Students are sorted by id, so the result is always the same for the same input.
3. Each group starts with the first remaining student and adds the student that gives the best group score.
4. A final step tries swaps between groups while the total score improves.

The response of `generate` contains the groups, their scores and the explanation of each group.

Strategies:
- `COMPLEMENTARY`: group score = mean over the 8 competencies of the best member score. It rewards groups that cover many competencies.
- `SIMILAR`: group score = 1 − average pairwise difference. It rewards groups with similar levels.
- The formation score is the mean of its group scores. A competency is "weak" in a group if no member reaches 0.5.

**Group size (decision).** The implementation uses fixed sizes between 4 and 5: `g = ceil(n / 5)` groups, sizes spread as evenly as possible, and totals that cannot be split into groups of 4 or 5 are rejected (`InvalidGroupConfigurationException`). The invalid totals are 0 to 3, 6, 7 and 11; every other total from 4 upwards works. The teacher cannot choose a custom size. `matching.md` still describes a teacher-chosen size; that was the original idea and the code does not do it. Manual moves and swaps (G10) also keep groups between 4 and 5.

Manual adjustment (`GroupAdjustmentService`): runs in one transaction, locks the formation, validates before changing anything, then recalculates the score and explanation of the changed groups. A completed project cannot be adjusted. Errors: 400 invalid request, 404 not found, 409 group size violation.

## 6. REST API

| Area | Endpoints | Roles |
| --- | --- | --- |
| Health | `GET /api/health`, `GET /api/status` | public |
| Auth | `POST /api/auth/login`, `GET /api/auth/me` | login public, `me` any logged-in user |
| Users | `GET/POST /api/users`, `PUT /api/users/{id}`, `PUT /api/users/{id}/password` | ADMIN |
| Students | `POST /api/students`, `GET /api/students`, `GET /api/students/{id}`, `PUT /api/students/{id}` | create ADMIN, list ADMIN/TEACHER, read ADMIN/TEACHER (own scope)/own student, update ADMIN or own student |
| Academic records | `POST /api/students/{id}/academic-records`, `GET` same path | create ADMIN, or a TEACHER of the student's degree for an assigned unit; read ADMIN/TEACHER (own scope)/own student |
| Competencies | `GET /api/students/{id}/competencies`, `GET /api/students/{id}/skills` | ADMIN/TEACHER (own scope)/own student |
| Onboarding | `POST /api/students/{id}/onboarding` | own student only |
| Goals | `GET`, `POST /api/students/{id}/goals`, `DELETE .../{goalId}` | read ADMIN/TEACHER/own student, create and delete own student only |
| Courses, units | `POST/GET /api/courses`, `GET /api/courses/{id}/skills`, `POST/GET /api/course-units` | create ADMIN, read ADMIN/TEACHER |
| Unit skills | `POST/PUT/GET /api/course-units/{id}/skills` | write ADMIN or the assigned teacher, read ADMIN/TEACHER |
| Skills | `GET /api/skills` | all roles |
| Academic admin | `PUT /api/academic-admin/students/{id}/course`, `PUT /api/academic-admin/students/unassigned/course`, `GET /api/academic-admin/teachers`, `PUT /api/academic-admin/teachers/{id}/units`, `PUT /api/academic-admin/courses/{id}/skills` | ADMIN |
| Formations | `POST/GET /api/formations`, `GET /api/formations/eligibility`, `GET /api/formations/{id}`, `POST /api/formations/{id}/generate` | ADMIN/TEACHER |
| Adjustment | `POST /api/formations/{id}/groups/move`, `.../swap` | ADMIN/TEACHER |
| Activity | `PUT /api/formations/{id}/activity/unit`, `PUT /api/formations/{id}/activity/status` | ADMIN/TEACHER |
| Student workspace | `GET /api/me/activities`, `GET/POST /api/me/groups/{groupId}/messages` | STUDENT (group members) |
| Stats | `GET /api/stats` | ADMIN/TEACHER |

Any `/api/**` path that has no rule is denied (`denyAll`). A Postman collection with all main requests is in [postman/](postman).

## 7. Security

Full rules are in [auth.md](auth.md). Summary:
- Login with email and password. Passwords are stored as BCrypt hashes.
- JWT valid for 8 hours, sent as `Authorization: Bearer <token>`. The server is stateless (no sessions, CSRF disabled because no cookies are used).
- Secrets come from environment variables: `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`. Nothing is committed.
- Permissions are checked in the backend. The frontend also hides links and guards routes, but that is only for user experience.
- Students can only read or change their own data (`StudentAuthorizationService`). Teachers only see students and formations of the degrees of their assigned units, and can grade only their own units. A formation linked to a curricular unit can only be created, and its activity unit or status changed, by an admin or by a teacher assigned to that unit (otherwise 403), and all selected students must belong to that unit's degree (otherwise 400).
- Input limits on user accounts: name and e-mail up to 255 characters, valid e-mail format, password at least 8 characters and at most 72 UTF-8 bytes (BCrypt limit). Invalid input returns 400, a duplicate e-mail returns 409.
- The Vite development server and the preview server both send security headers (CSP, X-Frame-Options, X-Content-Type-Options), see [security/frontend-headers.md](security/frontend-headers.md).
- Known limitations: the token is kept in `localStorage` (risk if there is an XSS bug), logout does not revoke the token on the server and there is no limit on failed logins.

## 8. Frontend

- Stack: React 19, Vite, MUI, react-router-dom 7. Decisions about colors, font and navigation are in [ui-decisions](ui-decisions).
- Routes are protected with `RequireRole`. A student without competency data is sent to the onboarding questionnaire (`RequireOnboarding`) before the other student pages. After login, students go to `/me/activities` (their workspace) and admin and teacher go to `/dashboard`.
- Shared UI kit in `components/ui`: `DataTable`, `EmptyState`, `ErrorState`, `PageSkeleton`, `StatusChip`, `FormField`, `ConfirmDialog`. The main screens use these for loading, empty and error states.
- Navigation (`navigation.js`) only shows links of screens that exist (`ready: true`).
- The formation wizard (`FormationWizard.jsx`) loads the eligible students, creates the formation and generates the groups (`POST /api/formations`, then `POST /api/formations/{id}/generate`).

Screens:

| Role | Screens |
| --- | --- |
| Admin | Dashboard, Users, Academic management (enrollment, teacher units), Course competencies, Students (list, create, edit), Formations, student profile, history, goals and portfolio |
| Teacher | Dashboard, Students, Course competencies (own units), Formations (history, compare, detail, new wizard), student profile, history and portfolio |
| Student | My activities (workspace and group chat), Onboarding, My profile, My history, My goals, My portfolio |

## 9. Quality and testing

- Backend: 402 JUnit 5 tests (Spring test, H2). Coverage is measured with JaCoCo, the numbers are in [quality/baseline.md](quality/baseline.md).
- Frontend: ESLint, production build, and `node --test` tests for the utility functions.
- SonarCloud runs on every pull request, and merging needs a teammate review.
- Performance: JMeter test plan in `docs/performance` (see the report there).
- API checks: Postman collection in `docs/postman`.

## 10. Technical decisions

| Decision | Reason |
| --- | --- |
| Spring Boot + React as two separate apps | Clear split between API and UI, each can be tested alone |
| JWT, stateless | No server session, simple for a REST API |
| MySQL for dev, H2 for tests | Real database for the app, fast and isolated tests |
| Competency vector with 8 values | Same format for academic and self-assessed data, easy to compare |
| Academic score before self-assessment | Grades are more reliable than a self-estimate |
| Deterministic algorithm (sort by id, tie-break by id) | Same input always gives the same groups, which makes it testable |
| Greedy build + swap improvement | Simple, fast for class-size inputs, and good enough scores |
| Degree-level enrollment and per-degree competencies | Teachers see only their own degrees, and each degree is graded on its own 8 skills |
| Fixed group size 4–5 | Keeps the algorithm and the manual adjustment rules simple |
| Row lock on the formation when adjusting | Two teachers cannot break the groups at the same time |
| MUI as the only UI library | One consistent look, less custom CSS |

## 11. Known limitations

- The group size cannot be chosen (4–5 only), unlike the description in `matching.md`.
- Missing competency data counts as 0 in matching.
- JWT in `localStorage`, no server-side logout and no limit on failed logins.
- Standalone admin screens for courses, course units and academic records are not built (their links are hidden in the navigation). Enrollment and teacher assignment are in Academic management.
- Enrollment is at degree level, not per term, class or curricular unit. Formation access is based on the current enrollment, not on a snapshot ([academic-management.md](academic-management.md)).
- Dashboard statistics are global (not limited to the teacher's degrees).
- Group chat is text only. The open conversation refreshes every four seconds; there are no notifications or WebSockets ([student-workspace.md](student-workspace.md)).
