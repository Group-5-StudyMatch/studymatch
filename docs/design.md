# StudyMatch Design Documentation

Final version for Sprint 3. It describes what is implemented in `main`.
Other documents: [auth.md](auth.md), [matching.md](matching.md), [ui-decisions](ui-decisions), [quality/baseline.md](quality/baseline.md), [performance/performance-report.md](performance/performance-report.md), [postman/README.md](postman/README.md).

## 1. Overview

StudyMatch helps teachers form study groups. Each student gets a competency profile (8 competencies, values from 0 to 1). The teacher picks the students and a strategy, and the system builds the groups and explains them. The teacher can then move or swap students by hand.

Roles: `ADMIN`, `TEACHER`, `STUDENT`.

## 2. Architecture

```mermaid
flowchart LR
    Browser["React 19 + MUI + Vite (frontend)"] -->|"REST/JSON + JWT"| API["Spring Boot 4.1.1 (backend, Java 21)"]
    API --> Sec["Security: JWT filter + role rules"]
    API --> Svc["Services: matching, competency, formation, adjustment"]
    Svc --> Repo["Spring Data JPA repositories"]
    Repo --> DB[("MySQL (dev) / H2 (tests)")]
```

Backend layers (package `upt.group5.studymatch`):

| Package | Content |
| --- | --- |
| `controller` | REST endpoints, no business logic |
| `service` | Business logic (matching, scores, formations, group adjustment, users) |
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
- `Skill` is one of the 8 competencies. `CourseUnitSkill` links a course unit to a skill with a weight.
- `Formation` has a name, a strategy (`COMPLEMENTARY` or `SIMILAR`), creation date and the id of the user who created it.
- `StudyGroup` has a number and a score. `GroupMember` has unique constraints so a student is in only one group per formation.
- Group explanations are calculated when needed and are **not stored** in the database.

## 4. Competency calculation

For each of the 8 skills, `CompetencyScoreService` gives one value between 0 and 1:
1. If the student has academic records for course units linked to the skill, the score is the weighted average of the unit grades (average grade of the unit divided by 20, times the weight of the skill in that unit). Source `ACADEMIC`.
2. Otherwise, if the student has a self-assessment, the score is level / 3 (source `SELF_ASSESSMENT`).
3. Otherwise the value is missing. Matching treats a missing value as 0.

A student can be used in a formation if they have academic records or a completed self-assessment. `StudentCompetencyVectorService` builds the vector used by the algorithm.

## 5. Group formation

Flow:

```mermaid
sequenceDiagram
    participant T as Teacher
    participant F as Frontend
    participant B as Backend
    T->>F: choose students + strategy
    F->>B: POST /api/formations
    F->>B: POST /api/formations/{id}/generate
    B->>B: build vectors, run algorithm, save groups
    B-->>F: groups with scores
    T->>F: move / swap a student (optional)
    F->>B: POST /api/formations/{id}/groups/move or /swap
    B-->>F: changed groups with new score
```

Algorithm (`MatchingAlgorithm`, details in [matching.md](matching.md)):
1. `GroupSizeDistributor` decides the group sizes.
2. Students are sorted by id, so the result is always the same for the same input.
3. Each group starts with the first remaining student and adds the student that gives the best group score.
4. A final step tries swaps between groups while the total score improves.

Strategies:
- `COMPLEMENTARY`: group score = mean over the 8 competencies of the best member score. It rewards groups that cover many competencies.
- `SIMILAR`: group score = 1 − average pairwise difference. It rewards groups with similar levels.
- The formation score is the mean of its group scores. A competency is "weak" in a group if no member reaches 0.5.

**Group size (decision).** The implementation uses fixed sizes between 4 and 5: `g = ceil(n / 5)` groups, sizes spread as evenly as possible, and fewer than 4 students is rejected (`InvalidGroupConfigurationException`). The teacher cannot choose a custom size. `matching.md` describes a teacher-chosen size from 2 to 5. That was the original idea, and the code does not do it. Manual moves and swaps (G10) also keep groups between 4 and 5.

Manual adjustment (`GroupAdjustmentService`): runs in one transaction, locks the formation, validates before changing anything, then recalculates the score and explanation of the changed groups. Errors: 400 invalid request, 404 not found, 409 group size violation.

## 6. REST API

| Area | Endpoints | Roles |
| --- | --- | --- |
| Auth | `POST /api/auth/login`, `GET /api/auth/me` | login public, `me` any logged-in user |
| Users | `GET/POST /api/users`, `PUT /api/users/{id}`, `PUT /api/users/{id}/password` | ADMIN |
| Students | `POST /api/students`, `GET /api/students`, `GET /api/students/{id}`, `PUT /api/students/{id}` | create ADMIN, list ADMIN/TEACHER, read ADMIN/TEACHER/own student, update ADMIN or own student |
| Academic records | `POST /api/students/{id}/academic-records`, `GET` same path | create ADMIN, read ADMIN/TEACHER/own student |
| Competencies | `GET /api/students/{id}/competencies` | ADMIN/TEACHER/own student |
| Onboarding | `POST /api/students/{id}/onboarding` | own student only |
| Goals | `GET`, `POST /api/students/{id}/goals`, `DELETE .../{goalId}` | read ADMIN/TEACHER/own student, create and delete own student only |
| Courses, units | `POST/GET /api/courses`, `/api/course-units`, `/api/course-units/{id}/skills` | create ADMIN, read ADMIN/TEACHER |
| Skills | `GET /api/skills` | all roles |
| Formations | `POST/GET /api/formations`, `GET /api/formations/{id}`, `POST /api/formations/{id}/generate` | ADMIN/TEACHER |
| Adjustment | `POST /api/formations/{id}/groups/move`, `.../swap` | ADMIN/TEACHER |
| Stats | `GET /api/stats` | ADMIN/TEACHER |

Any `/api/**` path that has no rule is denied (`denyAll`). A Postman collection with all main requests is in [postman/](postman).

## 7. Security

Full rules are in [auth.md](auth.md). Summary:
- Login with email and password. Passwords are stored as BCrypt hashes.
- JWT valid for 8 hours, sent as `Authorization: Bearer <token>`. The server is stateless (no sessions, CSRF disabled because no cookies are used).
- Secrets come from environment variables: `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`. Nothing is committed.
- Permissions are checked in the backend. The frontend also hides links and guards routes, but that is only for user experience.
- Students can only read or change their own data (`StudentAuthorizationService`).
- Known limitations: the token is kept in `localStorage` (risk if there is an XSS bug) and logout does not revoke the token on the server.

## 8. Frontend

- Stack: React 19, Vite, MUI, react-router-dom 7. Decisions about colors, font and navigation are in [ui-decisions](ui-decisions).
- Routes are protected with `RequireRole`. A student without competency data is sent to the onboarding questionnaire (`RequireOnboarding`) before the other student pages. After login, students go to `/me/profile`, admin and teacher go to `/` (home page, the dashboard is not built yet).
- Shared UI kit in `components/ui`: `DataTable`, `EmptyState`, `ErrorState`, `PageSkeleton`, `StatusChip`, `FormField`, `ConfirmDialog`. The main screens use these for loading, empty and error states.
- Navigation (`navigation.js`) only shows links of screens that exist (`ready: true`).

Screens:

| Role | Screens |
| --- | --- |
| Admin | Users, Students (list, create, edit), Formations, student profile and history |
| Teacher | Students, Formations (history, detail, new), student profile and history |
| Student | Onboarding, My profile, My history, My goals, My portfolio |

## 9. Quality and testing

- Backend: JUnit 5 and Spring test (H2). Coverage is measured with JaCoCo, the numbers are in [quality/baseline.md](quality/baseline.md).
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
| Fixed group size 4–5 | Keeps the algorithm and the manual adjustment rules simple |
| Row lock on the formation when adjusting | Two teachers cannot break the groups at the same time |
| MUI as the only UI library | One consistent look, less custom CSS |

## 11. Known limitations

- The formation wizard (`FormationWizard.jsx`) still calls `POST /formations/generate`, which does not exist. The backend flow is `POST /api/formations` followed by `POST /api/formations/{id}/generate`. So new formations can be created through the API (Postman), but the wizard screen is not connected yet. Formation history and detail screens work.
- Group explanations are not stored. They are recalculated when groups are adjusted, but the generate response does not include them.
- The group size cannot be chosen (4–5 only), unlike the description in `matching.md`.
- Missing competency data counts as 0 in matching.
- JWT in `localStorage` and no server-side logout.
- Dashboard, courses, course units and academic records admin screens are not built. The API for them exists (and `GET /api/stats`), and their links are hidden in the navigation.