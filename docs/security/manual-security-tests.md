# Manual security tests (Q6)

This report checks that StudyMatch enforces the authentication, authorisation and access rules defined in [`docs/auth.md`](../auth.md).

## Test environment

| Item | Value |
|---|---|
| Date | 6 December 2026 |
| Code | `main` at commit `cb9fdd4` (after #144, #146, #147 and #151 were merged) |
| Backend | Spring Boot on `http://localhost:8080`, started with `./mvnw spring-boot:run` |
| Database | Local test database with the demo dataset of 23 fictional students (B2) |
| Accounts | Fictional accounts created for the test: one ADMIN (from `ADMIN_EMAIL`/`ADMIN_PASSWORD`), one TEACHER assigned to one course unit of the demo course, two STUDENT accounts linked to two different demo students, and one TEACHER account that is deactivated during the test |
| Method | Each scenario is one HTTP request; the expected status comes from `docs/auth.md`. The requests are in [`run-security-tests.py`](run-security-tests.py), so the whole test can be repeated. |

No real credentials or tokens appear in this report. The passwords in the script are placeholders for local test accounts, and the JWT secret and administrator password are read from environment variables.

## Summary

| Area | Requirement | Tests | Passed |
|---|---|---|---|
| Authentication | Protected endpoints require authentication | 8 | 8 |
| Tokens | Invalid and expired tokens are rejected | 8 | 8 |
| Login | Incorrect login credentials are rejected | 6 | 6 |
| Deactivated accounts | Deactivated accounts cannot authenticate | 3 | 3 |
| Role permissions | Permissions of ADMIN, TEACHER and STUDENT | 33 | 33 |
| Student data | Students can only access their own personal information | 14 | 14 |
| User management | Only administrators manage user accounts | 9 | 9 |
| Group formation | Only administrators and teachers manage group formations | 7 | 7 |
| Password exposure | No passwords or password hashes in API responses | 7 | 7 |
| Other | Other checks | 1 | 1 |
| **Total** | | **96** | **96** |

All authorisation rules from `docs/auth.md` are enforced. The issues below are weaknesses that the tests revealed or confirmed; none of them lets a user read or change data they are not allowed to.

## Security issues and recommended corrections

| # | Issue | Severity | Evidence | Recommended correction |
|---|---|---|---|---|
| 1 | No protection against password guessing: there is no lockout, delay or rate limit on `POST /api/auth/login`. | Medium | 30 wrong passwords in a row for the same account were all answered with 401, and the correct password still worked immediately afterwards. | Limit failed attempts per account and per IP address (for example 5 per 15 minutes) and answer with 429 when the limit is reached. |
| 2 | Logout does not revoke the token. A copied token stays valid until it expires (up to 8 hours). | Low (known, documented in `docs/auth.md`) | The backend has no token blacklist; logout only clears `localStorage`. | Keep a list of revoked token ids until they expire, or use shorter tokens with a refresh token. |
| 3 | The token is stored in `localStorage`, so any XSS vulnerability could steal it. | Low (known, documented in `docs/auth.md`) | Design decision D3. | Keep escaping all user input (React does this by default); consider `HttpOnly` cookies in a later version. |
| 4 | The password rule is only "at least 8 characters". | Low | `POST /api/users` accepts any 8-character password. | Also require letters and digits, or check against a list of common passwords. |

Things that work well and are worth keeping:

- Tokens are checked on every request: changed signatures, other secrets, `alg: none`, a changed role claim and expired tokens are all rejected (TOK-1 to TOK-6).
- A deactivated account is rejected even with a token issued before the deactivation (DEACT-2), because the backend checks the account on every request.
- The login message is the same for an unknown email and a wrong password, so accounts cannot be discovered (LOGIN-3).
- Teachers only see students of the courses they teach, and students only see their own data (OWN tests).
- Responses include `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` and `Cache-Control: no-store`, and requests from another origin are not allowed by CORS.

## Results

Each line is one scenario: what was done, the expected result, the actual result and whether it passed.

### Authentication

Protected endpoints require authentication.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| AUTH-1 | GET /api/students without a token | 401 | 401 | Pass |
| AUTH-2 | GET /api/students/1 without a token | 401 | 401 | Pass |
| AUTH-3 | GET /api/users without a token | 401 | 401 | Pass |
| AUTH-4 | GET /api/formations without a token | 401 | 401 | Pass |
| AUTH-5 | GET /api/stats without a token | 401 | 401 | Pass |
| AUTH-6 | GET /api/auth/me without a token | 401 | 401 | Pass |
| AUTH-7 | POST /api/formations without a token | 401 | 401 | Pass |
| AUTH-8 | GET /api/health without a token (public) | 200 | 200 | Pass |

### Tokens

Invalid and expired tokens are rejected.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| TOK-1 | Malformed token ("abc") on GET /api/auth/me | 401 | 401 | Pass |
| TOK-2 | Token with a changed signature on GET /api/auth/me | 401 | 401 | Pass |
| TOK-3 | Token signed with another secret on GET /api/auth/me | 401 | 401 | Pass |
| TOK-4 | Token with alg "none" (unsigned) on GET /api/auth/me | 401 | 401 | Pass |
| TOK-5 | Expired token (correct signature, expired 1 hour ago) on GET /api/auth/me | 401 | 401 | Pass |
| TOK-6 | Token whose role claim was changed from STUDENT to ADMIN on GET /api/auth/me | 401 | 401 | Pass |
| TOK-7 | Basic authentication header instead of a bearer token | 401 | 401 | Pass |
| TOK-8 | Token lifetime (exp - iat) | 8 hours (28800 s) | 28800 s | Pass |

### Login

Incorrect login credentials are rejected.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| LOGIN-1 | Correct email, wrong password | 401 | 401 | Pass |
| LOGIN-2 | Unknown email | 401 | 401 | Pass |
| LOGIN-3 | Same message for unknown email and wrong password (no account enumeration) | Identical messages | "Invalid email or password" / "Invalid email or password" | Pass |
| LOGIN-4 | Empty password | 401 | 401 | Pass |
| LOGIN-5 | Empty body | 400 or 401 | 401 | Pass |
| LOGIN-6 | Correct password, email in upper case | Documented behaviour | 200 | Pass |

### Deactivated accounts

Deactivated accounts cannot authenticate.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| DEACT-1 | Login after the account is deactivated | 401 | 401 | Pass |
| DEACT-2 | Token issued before deactivation is used afterwards | 401 | 401 | Pass |
| DEACT-3 | ADMIN tries to deactivate their own account | 400 | 400 | Pass |

### Role permissions

Permissions of ADMIN, TEACHER and STUDENT.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| ROLE-1 | ADMIN: GET /api/users | 200 | 200 | Pass |
| ROLE-2 | TEACHER: GET /api/users | 403 | 403 | Pass |
| ROLE-3 | STUDENT: GET /api/users | 403 | 403 | Pass |
| ROLE-4 | ADMIN: POST /api/users | 400 (validation; access allowed) | 400 | Pass |
| ROLE-5 | TEACHER: POST /api/users | 403 | 403 | Pass |
| ROLE-6 | STUDENT: POST /api/users | 403 | 403 | Pass |
| ROLE-7 | ADMIN: GET /api/students | 200 | 200 | Pass |
| ROLE-8 | TEACHER: GET /api/students | 200 | 200 | Pass |
| ROLE-9 | STUDENT: GET /api/students | 403 | 403 | Pass |
| ROLE-10 | ADMIN: POST /api/students | 400 (validation; access allowed) | 400 | Pass |
| ROLE-11 | TEACHER: POST /api/students | 403 | 403 | Pass |
| ROLE-12 | STUDENT: POST /api/students | 403 | 403 | Pass |
| ROLE-13 | ADMIN: GET /api/stats | 200 | 200 | Pass |
| ROLE-14 | TEACHER: GET /api/stats | 200 | 200 | Pass |
| ROLE-15 | STUDENT: GET /api/stats | 403 | 403 | Pass |
| ROLE-16 | ADMIN: GET /api/formations | 200 | 200 | Pass |
| ROLE-17 | TEACHER: GET /api/formations | 200 | 200 | Pass |
| ROLE-18 | STUDENT: GET /api/formations | 403 | 403 | Pass |
| ROLE-19 | ADMIN: GET /api/courses | 200 | 200 | Pass |
| ROLE-20 | TEACHER: GET /api/courses | 200 | 200 | Pass |
| ROLE-21 | STUDENT: GET /api/courses | 403 | 403 | Pass |
| ROLE-22 | ADMIN: POST /api/courses | 400 (validation; access allowed) | 400 | Pass |
| ROLE-23 | TEACHER: POST /api/courses | 403 | 403 | Pass |
| ROLE-24 | STUDENT: POST /api/courses | 403 | 403 | Pass |
| ROLE-25 | ADMIN: GET /api/course-units | 200 | 200 | Pass |
| ROLE-26 | TEACHER: GET /api/course-units | 200 | 200 | Pass |
| ROLE-27 | STUDENT: GET /api/course-units | 403 | 403 | Pass |
| ROLE-28 | ADMIN: GET /api/skills | 200 | 200 | Pass |
| ROLE-29 | TEACHER: GET /api/skills | 200 | 200 | Pass |
| ROLE-30 | STUDENT: GET /api/skills | 200 | 200 | Pass |
| ROLE-31 | ADMIN: GET /api/academic-admin/teachers | 200 | 200 | Pass |
| ROLE-32 | TEACHER: GET /api/academic-admin/teachers | 403 | 403 | Pass |
| ROLE-33 | STUDENT: GET /api/academic-admin/teachers | 403 | 403 | Pass |

### Student data

Students can only access their own personal information.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| OWN-1 | STUDENT reads own /api/students/1 | 200 | 200 | Pass |
| OWN-2 | STUDENT reads own /api/students/1/competencies | 200 | 200 | Pass |
| OWN-3 | STUDENT reads own /api/students/1/academic-records | 200 | 200 | Pass |
| OWN-4 | STUDENT reads own /api/students/1/goals | 200 | 200 | Pass |
| OWN-5 | STUDENT reads another student's /api/students/2 | 403 | 403 | Pass |
| OWN-6 | STUDENT reads another student's /api/students/2/competencies | 403 | 403 | Pass |
| OWN-7 | STUDENT reads another student's /api/students/2/academic-records | 403 | 403 | Pass |
| OWN-8 | STUDENT reads another student's /api/students/2/goals | 403 | 403 | Pass |
| OWN-9 | STUDENT reads another student's /api/students/2/skills | 403 | 403 | Pass |
| OWN-10 | STUDENT updates another student's record | 403 | 403 | Pass |
| OWN-11 | STUDENT changes own email (only the name is allowed) | 403 | 403 | Pass |
| OWN-12 | STUDENT adds a goal for another student | 403 | 403 | Pass |
| OWN-13 | STUDENT submits onboarding for another student | 403 | 403 | Pass |
| OWN-14 | TEACHER reads a student of an assigned course | 200 | 200 | Pass |

### User management

Only administrators manage user accounts.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| USER-1 | TEACHER: GET /api/users | 403 | 403 | Pass |
| USER-2 | TEACHER: POST /api/users | 403 | 403 | Pass |
| USER-3 | TEACHER: PUT /api/users/1 | 403 | 403 | Pass |
| USER-4 | TEACHER: PUT /api/users/1/password | 403 | 403 | Pass |
| USER-5 | STUDENT: GET /api/users | 403 | 403 | Pass |
| USER-6 | STUDENT: POST /api/users | 403 | 403 | Pass |
| USER-7 | STUDENT: PUT /api/users/1 | 403 | 403 | Pass |
| USER-8 | STUDENT: PUT /api/users/1/password | 403 | 403 | Pass |
| USER-9 | ADMIN creates an account | 201 | 201 | Pass |

### Group formation

Only administrators and teachers manage group formations.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| FORM-1 | TEACHER creates a formation (assigned course) | 201 | 201 | Pass |
| FORM-2 | TEACHER generates groups | 200 | 200 | Pass |
| FORM-3 | STUDENT creates a formation | 403 | 403 | Pass |
| FORM-4 | STUDENT reads a formation | 403 | 403 | Pass |
| FORM-5 | STUDENT swaps students | 403 | 403 | Pass |
| FORM-6 | STUDENT generates groups | 403 | 403 | Pass |
| FORM-7 | ADMIN creates a formation | 201 | 201 | Pass |

### Password exposure

No passwords or password hashes in API responses.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| PWD-1 | GET /api/users contains no password or hash | No password fields | None found | Pass |
| PWD-2 | POST /api/users (response) contains no password or hash | No password fields | None found | Pass |
| PWD-3 | POST /api/auth/login contains no password or hash | No password fields | None found | Pass |
| PWD-4 | GET /api/auth/me contains no password or hash | No password fields | None found | Pass |
| PWD-5 | GET /api/academic-admin/teachers contains no password or hash | No password fields | None found | Pass |
| PWD-6 | GET /api/students contains no password or hash | No password fields | None found | Pass |
| PWD-7 | JWT payload contains only id, role and times | sub, role, iat, exp | sub, role, iat, exp | Pass |

### Other

Other checks.

| ID | Scenario | Expected | Actual | Result |
|---|---|---|---|---|
| MISC-1 | Unknown /api path with a valid token | 403 or 404 (no stack trace) | 403, stack trace: no | Pass |

Note on LOGIN-6: login also succeeds when the email is typed in upper case, because the database compares emails without regard to case. This is acceptable, since emails are not case-sensitive in practice.

## How to repeat the test

1. Start MySQL and the backend with a fresh database (see the main README), with `ADMIN_EMAIL`, `ADMIN_PASSWORD` and `JWT_SECRET` set.
2. In a second terminal, set the same three values and run the script:

```powershell
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="your-admin-password"
$env:JWT_SECRET="the-same-secret-as-the-backend"
python docs/security/run-security-tests.py
```

The script prints every scenario with its result and ends with the number of failed tests. It creates its own test accounts, so run it on a test database, not on real data.
