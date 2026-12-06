# OWASP ZAP security assessment (Q5)

This document summarises an OWASP ZAP assessment of StudyMatch. The full ZAP export is [`zap-report.html`](zap-report.html) in this folder.

## Scope and environment

| Item | Value |
|---|---|
| Date | 6 December 2026 |
| Code | `main` at commit `b1b393f` |
| Tool | OWASP ZAP 2.16.1 (daemon mode), default active scan policy |
| Backend (API) | `http://127.0.0.1:8080`, Spring Boot started with `./mvnw spring-boot:run` |
| Frontend | `http://127.0.0.1:5173`, Vite development server (`npm run dev`) |
| Data | Local test database with the 23 fictional demo students and fictional test accounts only |

What was done:

1. **Traffic recording.** The Postman collection (`docs/postman`, 74 requests for ADMIN, TEACHER and STUDENT) was sent through the ZAP proxy, and every screen was opened through the proxy as ADMIN, TEACHER and STUDENT. ZAP recorded 2,282 frontend requests and all API endpoints.
2. **Spider** of the frontend.
3. **Passive scan** of all recorded traffic (headers, cookies, information leaks).
4. **Active scan** of the API with an ADMIN token (injection, path traversal, buffer overflow, format string, XSS and other attacks), limited to 20 minutes. In total ZAP sent and recorded about 27,500 requests to the API.

## Limitations

- The frontend was scanned on the **Vite development server**. Some header findings come from that server and would depend on the real hosting of the built frontend.
- The active scan used an **ADMIN token**. Role checks for TEACHER and STUDENT were tested separately in the manual security tests (Q6, `manual-security-tests.md`, 96/96 passed).
- The local database was MariaDB instead of MySQL. This does not change the findings below.
- No denial-of-service or load testing (see the JMeter report for performance).
- Results from an automated scanner are not a full penetration test.

## Results overview

ZAP reported 741 alert instances in 14 alert types:

| Risk (as reported by ZAP) | Alert types | Instances |
|---|---|---|
| High | 1 | 1 |
| Medium | 4 | 96 |
| Low | 3 | 159 |
| Informational | 6 | 485 |

After reviewing each alert, the results are:

| Alert (ZAP risk) | Where | Verdict | Reason |
|---|---|---|---|
| Path Traversal (High, low confidence) | `POST /api/users`, parameter `email` | **False positive**, but it revealed finding 2 | ZAP sent `users` as the email and got `201 Created`. No file was read: the backend simply created an account with that text as its email. |
| Buffer Overflow (Medium) | `PUT /api/users/{id}`, `PUT /api/users/{id}/password`, `POST /api/users` | **Reclassified**: confirmed as finding 1 | Java is memory-safe, so there is no buffer overflow. The real cause of the 500 errors is missing length validation (see finding 1). |
| Format String Error (Medium) | same endpoints | **Reclassified**: finding 1 | Same 500 errors caused by long input, not by format strings. |
| Content Security Policy header not set (Medium) | frontend pages | **Confirmed** for deployment: finding 4 | The API sends security headers; the frontend server does not. |
| Missing anti-clickjacking header (Medium) | frontend pages | **Confirmed** for deployment: finding 4 | Same as above. The API already sends `X-Frame-Options: DENY`. |
| X-Content-Type-Options header missing (Low) | frontend files | **Confirmed** for deployment: finding 4 | Same as above. The API already sends `nosniff`. |
| Cross Site Scripting Weakness, persistent in JSON (Low) | `GET /api/courses`, `/api/course-units`, `/api/formations` | **False positive** (no exploit) | Text like `<script>alert(1);</script>` is stored and returned in JSON, but the responses are `application/json`, and React escapes all text. Checked in the browser: the pages show the text literally and no script runs. |
| Timestamp Disclosure (Low) | Vite library files | **False positive** | Numbers inside third-party development bundles, not server data. |
| Sensitive Information in URL (Info) | `/?token=…` | **False positive** | The token is the Vite development server's hot-reload token, not a login token. Login tokens are never put in URLs. |
| Suspicious Comments (Info) | development source files | **False positive** | Comments in unminified development files; the production build removes them. |
| Authentication Request / Session Management Response Identified, Modern Web Application, User Agent Fuzzer (Info) | various | **Informational** | ZAP describing the application; no vulnerability. |

## Confirmed findings and recommendations

| # | Finding | Severity | Evidence | Recommendation |
|---|---|---|---|---|
| 1 | Long input causes **500 Internal Server Error** instead of 400 on the user endpoints. | Medium | A password longer than 72 bytes fails in BCrypt (`password cannot be more than 72 bytes`); a name or email longer than 255 characters fails in the database (`Data too long for column`). The response does not leak a stack trace, but the error is not handled. | Validate lengths before saving: password 8 to 72 characters, name and email at most 255, and return 400 with a clear message. |
| 2 | The backend does **not check the email format** when an account is created. | Low | `POST /api/users` accepted `users` and `/etc/passwd` as emails; after the scan 135 accounts had no `@` in their email. The frontend form checks the format, but the API does not. | Add `@Email` and `@NotBlank` validation to the account request DTO. |
| 3 | Two requests that create the same email at the same time return **500 instead of 409**. | Low | During the scan, parallel requests hit the database unique key on `users.email` (`Duplicate entry`). | Catch `DataIntegrityViolationException` when saving a user and return 409. |
| 4 | The frontend is served **without security headers** (Content-Security-Policy, X-Frame-Options, X-Content-Type-Options). | Medium | Reported on all frontend pages. The API responses already include `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` and `Cache-Control: no-store`. | Add the headers where the built frontend is hosted (web server or `preview.headers`/`server.headers` in `vite.config.js`), starting with `Content-Security-Policy: default-src 'self'`. |

Related finding from the manual security tests (Q6): there is no limit on failed login attempts. ZAP does not test for this.

## Issues to create

Findings 1 to 4 need code or configuration changes. Each should be a separate GitHub issue:

1. **Validate input lengths on the user endpoints and return 400 instead of 500** (finding 1).
2. **Validate the email format in the account API** (finding 2).
3. **Return 409 instead of 500 when two requests create the same email** (finding 3).
4. **Add security headers to the served frontend** (finding 4).

## Unresolved findings for the quality summary (Q8)

Until those issues are closed, the following remain open: findings 1 to 4 above, plus the missing login attempt limit (Q6). None of them allows a user to read or change data they are not authorised to.

## Credentials

No real credentials, tokens or personal data are included. All accounts were fictional test accounts; login tokens and test passwords were replaced with `[redacted]` in the exported ZAP report.
