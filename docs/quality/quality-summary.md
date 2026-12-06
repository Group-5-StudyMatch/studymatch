# Quality Summary (Sprint 3)

This report puts together the testing, performance and security results of Sprint 3. All numbers come from the reports listed in section 10. Things that were not done are written as not done.

## 1. Tools and purpose

| Tool | Purpose | Report |
| --- | --- | --- |
| JUnit 5 + Spring test | Backend unit and integration tests | Q1, Q7 |
| JaCoCo 0.8.13 | Line and branch coverage, cyclomatic complexity | Q1, Q7 |
| SonarQube Cloud | Static analysis: bugs, vulnerabilities, code smells, duplication | Q2 |
| Postman | API requests for all main endpoints | `docs/postman/` |
| Apache JMeter 5.6.3 | Response time and load behaviour | Q4 |
| OWASP ZAP 2.16.1 | Automated security scan (spider, passive and active scan) | Q5 |
| Manual security tests (Python script) | Authentication, tokens and role rules | Q6 |

## 2. Unit tests and coverage

Final run of the complete backend suite (6 December 2026, `.\mvnw clean test`, JaCoCo 0.8.13, 127 classes analysed): **393 tests, 0 failures, 0 errors, 0 skipped**, build SUCCESS. This run was made before PR #167 (see section 6), which added more unit tests for the user validation. The suite was not run again for this report.

| Measurement | Lines | Branches |
| --- | --- | --- |
| Baseline (Q1, commit `cd4449f`) | 85.5% | 79% |
| Final run (127 classes) | 86.6% (2,267 of 2,619) | 73.8% (741 of 1,004) |

- Line coverage went up slightly. Branch coverage went down by about 5 points. Most likely cause: the code added after the baseline (R8, R9, R10) has more decision paths than tests. We did not measure which classes caused the drop.
- At the baseline, the only service class below 60% branch coverage was `CourseUnitSkillService` (58.3% in the Q1 baseline). The Q7 report gives 61.54% as its "before" value because it was measured in a separate run. Q7 improved the class (section 7).
- The Q7 report says the JaCoCo report of one run was empty because of a forked JVM timeout. In the final run the report was complete.
- The totals were added up from `jacoco.csv` of the final run.

## 3. SonarQube

Analysis of `main` on SonarQube Cloud (6 December 2026):

| Metric | Result |
| --- | --- |
| Quality gate | Passed |
| Lines of code | about 5,600 |
| Bugs (reliability issues) | 2 (both Medium) |
| Vulnerabilities (security issues) | 0 |
| Code smells (maintainability issues) | 0 |
| Duplicated lines | 0.0% |
| Cyclomatic / cognitive complexity | 1,392 / 573 |
| Coverage in SonarQube | no data (JaCoCo report is not imported) |

The two issues are the same kind: a regular expression with super-linear runtime (backtracking) in `StudentForm.jsx` (line 84) and `UserManagement.jsx` (line 45). Estimated effort is 20 minutes each. Neither was fixed.

## 4. Postman

A Postman collection and a local environment are in `docs/postman/`. They cover health and login, users, students, courses, formations and group adjustment. Each run creates its own test data, so it can be repeated.

A full run of the collection was **not recorded** for this report. The same endpoints are covered by the integration tests (section 2), by the manual security tests and by the ZAP scan (section 6), which sent the requests of the collection through its proxy.

## 5. Performance (JMeter)

Local environment, demo dataset of 23 students, backend, MySQL and JMeter on the same computer. Baseline: 1 user, 20 loops. Load: 20 users, 10 loops, 10 s ramp-up, 500 ms think time. Times in ms.

| Request | Run | Samples | Average | p95 | Errors |
| --- | --- | --- | --- | --- | --- |
| Student listing | Load | 200 | 9 | 18 | 0.0% |
| Competency retrieval | Load | 200 | 24 | 47 | 0.0% |
| Create formation | Load | 200 | 51 | 86 | 0.0% |
| Generate groups | Baseline | 20 | 330 | 576 | 0.0% |
| Generate groups | Load | 200 | 244 | 321 | 0.0% |
| All requests | Baseline | 81 | 124 | 455 | 0.0% |
| All requests | Load | 820 | 83 | 268 | 0.0% |

Generating groups is the slowest request, as expected, because it builds the competency vectors and runs the matching. There were no errors in either run. These tests were run before the R8 and R9 changes were merged, and they were not repeated.

## 6. Security

**Manual security tests (Q6).** 96 requests checked the rules in `docs/auth.md`. All 96 passed: protected endpoints need a token, invalid and expired tokens are rejected, wrong logins and deactivated accounts are rejected, role permissions, students can only see their own data, and no passwords appear in responses. The script can be run again.

Weaknesses found:

| # | Issue | Severity |
| --- | --- | --- |
| 1 | No limit on failed login attempts | Medium |
| 2 | Logout does not revoke the token (valid up to 8 hours) | Low |
| 3 | Token is stored in `localStorage` | Low |
| 4 | Password rule is only 8 characters | Low |

**OWASP ZAP (Q5).** ZAP 2.16.1 recorded the traffic of the Postman collection and of all screens (ADMIN, TEACHER, STUDENT), then ran a spider, a passive scan and a 20-minute active scan of the API