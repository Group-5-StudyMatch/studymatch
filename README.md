# StudyMatch

StudyMatch is a full-stack web application that helps teachers form balanced study groups. Instead of random grouping, it matches students using their academic history and a self-assessment of eight skills, and explains why each group was formed.

## Main features

- **Login and roles:** email and password login with JWT; separate access for administrators, teachers and students.
- **Student management:** list, search, create and edit student records.
- **Academic history:** course units and grades for each student.
- **Competency profile:** a score for each of the 8 skills, calculated from grades or, when a student has no grades, from the onboarding questionnaire.
- **Onboarding questionnaire:** new students rate themselves on the 8 skills the first time they log in.
- **Group formation:** a wizard to choose students and a matching strategy, and a results screen that explains each group's competencies.
- **Group adjustment and comparison:** move or swap students between groups (groups stay between 4 and 5 students), and compare two saved formations side by side.
- **Formation history:** search and filter saved formations.
- **Courses and competencies:** each degree has its own eight competencies; teachers set the weights of their curricular units.
- **Academic management:** administrators enrol students in degrees and assign teachers to curricular units.
- **Dashboard:** number of students, ready profiles, cold-start students and formations, and the latest formations.
- **User management:** administrators create and edit accounts, activate or deactivate them and reset passwords.
- **Student area:** development goals, a portfolio that can be saved as PDF, and "My activities" with projects, teammates and group messages.

## User roles

| Role | Main permissions |
|---|---|
| `ADMIN` | Manages user accounts, student records, courses and academic records. Can do everything a teacher can. |
| `TEACHER` | Reads student records within assigned degrees, records grades for assigned curricular units, and creates and adjusts authorized group formations. See [academic management](docs/academic-management.md). |
| `STUDENT` | Sees their own profile, history, competencies, goals, portfolio and activities, completes the onboarding questionnaire once, and writes in their group's messages. |

Full rules: [`docs/auth.md`](docs/auth.md).

## Technologies

| Part | Technology | Required version |
|---|---|---|
| Backend | Java, Spring Boot, Spring Security, JPA | Java 21, Spring Boot 4.1 |
| Build | Maven (wrapper included, no install needed) | — |
| Database | MySQL (XAMPP works) | MySQL 8 |
| Frontend | React, Vite, Material UI | Node.js 20.19+ and npm |

## Setup

### 1. Clone the repository

```bash
git clone https://github.com/Group-5-StudyMatch/studymatch.git
cd studymatch
```

### 2. Database

Start MySQL (for example from the XAMPP Control Panel) and create the database:

```sql
CREATE DATABASE studymatch_db;
```

The tables are created automatically the first time the backend starts.

### 3. Environment variables

The backend reads its settings from environment variables. Use your own values; the ones below are placeholders.

| Variable | Required | Description |
|---|---|---|
| `DB_USERNAME` | No (default `root`) | MySQL user |
| `DB_PASSWORD` | Yes | MySQL password (leave empty if your user has none) |
| `JWT_SECRET` | Yes | Secret used to sign login tokens, at least 32 characters |
| `ADMIN_EMAIL` | First run | Email of the first administrator account |
| `ADMIN_PASSWORD` | First run | Password of the first administrator account |

The administrator account is only created when the database has no users yet.

Windows (PowerShell), in the same terminal you will start the backend from:

```powershell
$env:DB_PASSWORD="your-db-password"
$env:JWT_SECRET="replace-with-a-random-string-of-32-or-more-characters"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="change-me"
```

macOS / Linux:

```bash
export DB_PASSWORD="your-db-password"
export JWT_SECRET="replace-with-a-random-string-of-32-or-more-characters"
export ADMIN_EMAIL="admin@example.com"
export ADMIN_PASSWORD="change-me"
```

### 4. Start the backend

```bash
cd backend
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. The API runs on http://localhost:8080.

### 5. Start the frontend

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Requests to `/api` are forwarded to the backend on port 8080.

## Demo dataset

On startup the backend seeds:

- the 8 skills,
- a demo course with course units and skill mappings,
- 23 demo students: 16 with academic records and 7 "cold-start" students who only have questionnaire answers.

The students are only seeded when the students table is empty, so restarting the backend does not create duplicates.

**Reset the demo data:** stop the backend, then drop and recreate the database and start the backend again.

```sql
DROP DATABASE studymatch_db;
CREATE DATABASE studymatch_db;
```

This also deletes all user accounts, so set `ADMIN_EMAIL` and `ADMIN_PASSWORD` again before restarting.

## Tests and code quality

Backend tests use an in-memory H2 database, so MySQL does not need to be running:

```bash
cd backend
./mvnw test
```

Frontend (inside `frontend`):

```bash
npm run lint    # ESLint, should print no errors
npm run build   # production build in frontend/dist
node --test     # unit tests in frontend/tests
```

## Documentation

- [`docs/auth.md`](docs/auth.md): authentication, roles and permissions
- [`docs/matching.md`](docs/matching.md): matching algorithm and group formation
- [`docs/ui-decisions/`](docs/ui-decisions): UI and navigation decisions
- [`docs/design.md`](docs/design.md): final design (architecture, data model, API, security)
- [`docs/academic-management.md`](docs/academic-management.md) and [`docs/course-competencies.md`](docs/course-competencies.md): degrees, teaching assignments and competency catalogues
- [`docs/student-workspace.md`](docs/student-workspace.md): student workspace and group messages
- [`docs/postman/`](docs/postman): Postman collection for the main API endpoints
- [`docs/quality/`](docs/quality): JaCoCo and SonarQube baselines and quality improvements; [consolidated Sprint 3 quality summary](docs/quality/quality-summary.md)
- [`docs/performance/`](docs/performance): JMeter baseline and load tests
- [`docs/security/`](docs/security): manual security tests and OWASP ZAP assessment
- [`docs/ux-review.md`](docs/ux-review.md) and [`docs/demo-rehearsal.md`](docs/demo-rehearsal.md): UX review and demo plan
- [`CHANGELOG.md`](CHANGELOG.md) and [`docs/release-notes-v1.0.0.md`](docs/release-notes-v1.0.0.md): changes and release notes

## Development workflow

- Every change starts from an issue.
- Branch names: `feature/<issue-number>-short-description` or `bugfix/<issue-number>-short-description`.
- No direct commits to `main`. Open a pull request; another team member must review and approve it before it is merged. Delete the branch after the merge.

## Troubleshooting

- **Backend stops with "Communications link failure":** MySQL is not running, or `DB_PASSWORD` is wrong.
- **Backend stops with "JWT secret must contain at least 32 bytes":** set `JWT_SECRET` to a longer value.
- **Cannot log in on a fresh database:** `ADMIN_EMAIL` and `ADMIN_PASSWORD` were not set the first time the backend started. Drop and recreate the database and start again with both set.
- **`npm install` fails:** check your Node.js version with `node -v`.
- **No data in the frontend:** make sure the backend is running on port 8080.

### Course-specific competencies

Open Academic management → Configure course competencies to publish eight skills for each degree. Assigned teachers can configure curricular-unit weights through Students → Course competencies and subject weights. Students see the skills of their own degree. See [course competency documentation](docs/course-competencies.md).
