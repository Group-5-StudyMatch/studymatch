# Postman collection

`StudyMatch.postman_collection.json` contains requests with automated checks for the whole StudyMatch REST API. `StudyMatch-local.postman_environment.json` is the environment template.

## What it covers

| Folder | Content |
|---|---|
| 1. Health and authentication | Health check, ADMIN login (token saved automatically), wrong password, `/api/auth/me` with and without token |
| 2. Users (ADMIN) | Create, list and update accounts, reset a password, log in as TEACHER, duplicate email and short password errors, TEACHER blocked |
| 3. Students | Create, list, read and update students, enroll the new student in the demo course, give the TEACHER a teaching unit (teachers only see students of their courses), create a STUDENT account and log in with it, validation and role checks |
| 4. Skills, courses and course units | The 8 skills, a course with its 8-skill catalogue, course units, skill mappings, validation and role checks |
| 5. Onboarding and competencies | Self-assessment of the 8 skills, competencies before and after |
| 6. Development goals | Add, read and delete goals, duplicate and invalid level, TEACHER blocked |
| 7. Academic records | Add and read grades, invalid grade, onboarding refused after grades |
| 8. Group formation | Create a formation, generate the groups, list and read formations, validation and role checks |
| 9. Manual group adjustment | Move a student and swap two students between groups, invalid group sizes (409), same-group and missing-id errors (400), changes saved, STUDENT blocked |

Every request checks the HTTP status code, and most also check the response data. Requests for ADMIN, TEACHER and STUDENT use the token of that role.

## Import

1. Open Postman and click **Import**.
2. Select both files in this folder.
3. In the top-right environment menu, choose **StudyMatch local**.

## Configure

Open the **StudyMatch local** environment and set:

| Variable | Value |
|---|---|
| `baseUrl` | `http://localhost:8080` (change it if the backend runs elsewhere) |
| `adminEmail` | the `ADMIN_EMAIL` you started the backend with |
| `adminPassword` | the `ADMIN_PASSWORD` you started the backend with |
| `testPassword` | password given to the TEACHER and STUDENT accounts the collection creates (at least 8 characters) |

Leave the other variables empty: the collection fills them in (tokens and IDs). Do not commit the environment with real passwords or tokens.

## Run

1. Start MySQL and the backend (see the main README). The demo dataset must be loaded, because the formation requests use the first 14 students.
2. In Postman, open the collection, click **Run**, keep the folders in order and click **Run StudyMatch API**.

Each run creates its own accounts, student, course and formation with a unique `runId`, so the collection can be run again without resetting the database.

From the command line (Node.js needed):

```bash
npx newman run docs/postman/StudyMatch.postman_collection.json -e docs/postman/StudyMatch-local.postman_environment.json --env-var adminEmail=admin@example.com --env-var adminPassword=your-password
```
