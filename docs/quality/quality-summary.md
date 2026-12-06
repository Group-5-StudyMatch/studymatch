# Quality Summary (Sprint 3)

This report puts together the testing, performance and security results of Sprint 3. The measurements are drawn from the assessment reports and PR evidence listed in section 10. Results refer to the tested revisions, not automatically to the final release. Unperformed or unverified checks are identified explicitly.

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
| Node test runner, ESLint and Vite | Frontend regression tests, static checks and production build | G12, F5, #165 |
| axe-core and manual browser checks | Responsive layout, accessibility and navigation | F5, G12 |
| curl | Verify HTTP security response headers | #165 |

## 2. Unit tests and coverage

Recorded complete backend suite (6 December 2026, `mvnw.cmd clean test`, JaCoCo 0.8.13, 127 classes analysed): **393 tests, 0 failures, 0 errors, 0 skipped**, build SUCCESS. This is the Q7-era coverage measurement, before PR #167. The author of merged PR #167 subsequently reported **401 passing backend tests** after adding account validation tests. No new full-suite coverage measurement accompanies that PR. A release-candidate run is still required (section 9).

| Measurement | Lines | Branches |
| --- | --- | --- |
| Baseline (Q1, commit `cd4449f`) | 85.5% | 79% |
| Recorded post-Q7 run (127 classes) | 86.6% (2,267 of 2,619) | 73.8% (741 of 1,004) |

- Line coverage went up slightly. Branch coverage went down by about 5 points. Most likely cause: the code added after the baseline (R8, R9, R10) has more decision paths than tests. We did not measure which classes caused the drop.
- At the baseline, the only service class below 60% branch coverage was `CourseUnitSkillService` (58.3% in the Q1 baseline). The Q7 report gives 61.54% as its "before" value because it was measured in a separate run. Q7 improved the class (section 7).
- The Q7 report says the JaCoCo report of one run was empty because of a forked JVM timeout. The later Q8 coverage measurement was reported as complete.
- The totals were added up from `jacoco.csv` of the recorded 127-class run. They are retained as the Q8 author's measurement rather than combined with screenshots from other runs.

## 3. SonarQube

Captured analysis of `main` on SonarQube Cloud (6 December 2026; exact analysed commit not recorded). Docker was unavailable, so the planned local SonarQube scan and JaCoCo import were not completed:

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

The two issues are the same kind: a regular expression with super-linear runtime (backtracking) in `StudentForm.jsx` (line 84) and `UserManagement.jsx` (line 45). Estimated effort is 20 minutes each. Neither was fixed in the captured analysis; their status on the release candidate should be rechecked.

## 4. Postman

A Postman collection and a local environment are in `docs/postman/`. They cover health and login, users, students, courses, formations and group adjustment. Each run creates its own test data. Use a disposable database with the original 23-student seed and suitable cohort/catalogue; do not run mutation-heavy checks on the presentation database.

The initial collection in PR #137 contained 59 requests. After teaching-scope and catalogue changes, PR #154 expanded it to nine folders, including move/swap and negative authorization cases. The PR author reported the following Newman results on the then-current main:

| Requests | Assertions | Failures |
| --- | --- | --- |
| 74 | 121 | 0 |

The author also reported a successful second run on the same database. This is recorded PR evidence, not a new execution by the Q8 author. A final-release rerun has not been recorded here. ZAP traffic recording is a separate assessment, not evidence that Postman assertions passed.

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

Generating groups is the slowest request, as expected, because it builds the competency vectors and runs the matching. There were no errors in either run. Throughput was 1.59 requests/s at baseline and 24.64 requests/s under load (about 15.5 times higher); all 901 samples completed without recorded errors. The cold JVM baseline and warmer load run confound latency comparisons. These tests predate the R8/R9 changes and have not been repeated against the release candidate. Results do not establish maximum capacity or performance with larger datasets.

## 6. Security

**Manual security tests (Q6, commit `cb9fdd4`).** 96 requests checked the rules in `docs/auth.md`. All 96 passed: protected endpoints need a token, invalid and expired tokens are rejected, wrong logins and deactivated accounts are rejected, role permissions, students can only see their own data, and no passwords appear in responses. The script can be run again.

Weaknesses found:

| # | Issue | Severity |
| --- | --- | --- |
| 1 | No limit on failed login attempts | Medium |
| 2 | Logout does not revoke the token (valid up to 8 hours) | Low |
| 3 | Token is stored in `localStorage` | Low |
| 4 | Password rule is only 8 characters | Low |

**OWASP ZAP (Q5).** ZAP 2.16.1 recorded the traffic of the Postman collection and of all screens (ADMIN, TEACHER, STUDENT), then ran a spider, a passive scan and a 20-minute active scan of the API using an ADMIN token. The assessment used commit `b1b393f`, a local MariaDB database with 23 fictional students, and the Vite development server. The report records 2,282 frontend requests and approximately 27,500 API requests.

| Original ZAP risk | Alert types | Instances |
| --- | --- | --- |
| High | 1 | 1 |
| Medium | 4 | 96 |
| Low | 3 | 159 |
| Informational | 6 | 485 |
| Total | 14 | 741 |

These are scanner alerts, not confirmed vulnerabilities. The high-risk path traversal alert was classified as a false positive because the input was saved as an email rather than used to read a file. Buffer overflow and format-string alerts were reclassified as input-validation errors. Stored script-like text returned as JSON did not execute in the browser in the reported check. Timestamp and Vite hot-reload token alerts were classified as development artefacts. See the original assessment for the complete review. An active scan using an administrator token does not establish that other roles are safe; Q6 and integration tests provide separate evidence.

### Security remediation after Q5

| Finding | Original severity | Issue / evidence | Status |
| --- | --- | --- | --- |
| Excessive input length caused HTTP 500 | Medium | #162, merged PR #167 | Fixed in code: name/email length limits and BCrypt 72-byte limit; invalid input returns 400. |
| Missing account email validation | Low | #163, merged PR #167 | Fixed in code: invalid format rejected with 400. |
| Concurrent duplicate email creation returns 500 instead of 409 | Low | #164, merged PR #171 | Fixed in code: saveAndFlush detects insert-time integrity violations and the service returns HTTP 409. A mocked regression test covers the failure path; actual concurrent database execution is not yet demonstrated. |
| Missing frontend security headers | Medium | #165, merged PR #168 | Fixed for local Vite development and built preview; actual deployment must provide equivalent headers. |

PR #167 reports nine new validation tests and 401 passing backend tests. The Q7-era suite had 393 passing tests; the counts are reported from distinct runs, not assumed to be additive. PR #171 adds one mocked regression test for an insert-time integrity violation; a new complete suite result must be recorded before release. All four Q5 remediation issues (#162–#165) are now closed. A repeat active ZAP scan has not been recorded.

For #165, four policy-construction tests were added. The author verified the built preview using `curl.exe -I http://localhost:4173/` on 6 December 2026, receiving HTTP 200 and all three required headers:

```text
Content-Security-Policy: default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:; connect-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'; form-action 'self'
X-Frame-Options: DENY
X-Content-Type-Options: nosniff
```

The PR author also reported successful manual application checks, including preservation of styles and API communication. The inline style exception supports Material UI; inline scripts are not permitted in the preview policy. This is direct header evidence, not a claim that the full ZAP scan was repeated. Development and production hosting require their own appropriate policies; static files in `dist` do not carry HTTP headers by themselves.

## 7. Measured quality improvements (Q7)

### Improvement 1: CourseUnitSkillService test coverage

Ten unit tests were added to cover invalid weights, missing entities, association retrieval, creation and updates. Production behavior was unchanged.

| Metric | Before | After | Change |
| --- | --- | --- | --- |
| Line coverage | 80.56% (29/36) | 97.22% (35/36) | +16.66 pp |
| Branch coverage | 61.54% (16/26) | 88.46% (23/26) | +26.92 pp |
| Instruction coverage | 70.65% | 94.03% | +23.38 pp |
| Method coverage | 44.44% (4/9) | 100% (9/9) | +55.56 pp |

The initial coverage was obtained from the complete suite; the final class coverage was measured in a targeted run of CourseUnitSkillServiceTest and OnboardingServiceTest after a forked-JVM shutdown timeout produced invalid full-suite coverage. Therefore these figures demonstrate improved exercised paths but are not a controlled full-suite before/after comparison. Remaining uncovered branches are in `requireCatalogueSkill`.

### Improvement 2: OnboardingService maintainability

`submitOnboarding` was split into focused validation, retrieval and persistence helpers while retaining the transactional boundary.

| Metric | Before | After | Change |
| --- | --- | --- | --- |
| submitOnboarding cyclomatic complexity | 18 | 1 | -94.44% |
| Maximum method complexity | 18 | 9 | -50% |
| Total class complexity | 25 | 32 | +7 |
| Complete backend tests passed | 383 | 393 | +10 tests; no reported failures |

Class complexity increased because each extracted method carries a base complexity. The improvement is smaller, more focused methods, not removal of business rules. Structural complexity measurements remain comparable despite the coverage-run limitation. The original Q7 report provides further details.

## 8. Remaining quality issues and recommendations

| Priority | Issue or limitation | Recommended action |
| --- | --- | --- |
| High | Login attempts are not rate limited (Q6) | Introduce rate limiting and regression tests for repeated failed attempts. |
| Medium | Residual limitation of #164 | The merged fix maps insert-time integrity violations to 409 with a duplicate-email message. Distinguish other constraint violations (e.g. duplicate student linkage) and add a real concurrent database integration test in a future iteration. |
| High | Production deployment security | Configure HTTPS and equivalent frontend headers on the actual hosting server; repeat a scoped ZAP assessment. |
| Medium | JWT in localStorage and no immediate logout revocation | Evaluate shorter token lifetimes, revocation and secure HttpOnly cookie architecture, with appropriate CSRF protection if adopted. |
| Medium | Basic password-strength rule | Evaluate stronger password policy and common-password screening; retain BCrypt byte-length validation. |
| Medium | Overall branch coverage 73.8% in the recorded run | Add tests for uncovered decision paths, prioritizing authorization and core matching services. |
| Medium | Two regex reliability findings in the captured Sonar analysis | Review current regexes, test long invalid inputs and rerun static analysis. |
| Medium | Group generation is the main measured performance bottleneck | Profile database access and test batched retrieval and larger cohorts after JVM warm-up. |
| Medium | Incomplete final-revision verification | Record release commit, rerun backend/frontend regressions and API checks; obtain current quality-gate and coverage evidence. |
| Medium | Local SonarQube and coverage import unavailable | Configure CI analysis with JaCoCo XML and record the analyzed commit. |
| Lower | Accessibility checks are limited to tested screens and viewports | Repeat axe and keyboard checks after frontend changes; include assistive-technology testing. |

Passing tests and a passing historical quality gate do not prove the absence of vulnerabilities or defects. The original performance and security results are constrained by the test dataset, environment, role coverage and revision. Formation explanations can also depend on current competency data; the system is not a permanent snapshot of every historical input.

## 9. Frontend and final release validation

F5 (PR #160) reports checks at 360, 768 and 1280 px using axe-core, keyboard navigation, focus, labels, contrast, document titles and browser-console inspection. It includes a screen-by-screen results matrix and reports successful lint/build. G12 (PR #166) reports comparison-screen responsiveness, accessibility and unit tests; score-comparison corrections were added before merge. #165 adds four security-policy tests. These are reported feature-level checks, not a new full frontend suite run.

The final release verification should be performed against the same candidate commit that will be tagged for R4. Do not mix a running presentation database with Maven's H2 test profile. In separate PowerShell terminals, from the repository root:

```powershell
# Backend: stop the running application first; use the isolated test profile.
cd backend
Remove-Item Env:SPRING_DATASOURCE_URL -ErrorAction SilentlyContinue
.\mvnw.cmd clean verify
```

```powershell
# Frontend (separate terminal from repository root)
cd frontend
node --test tests/*.test.js
npm run lint
npm run build
```

Record the actual release evidence below before tagging. Re-run Newman and security scripts only against a suitable disposable database; keep tokens and credentials out of evidence. A failed or unperformed check must not be recorded as passed.

| Release check | Actual final result |
| --- | --- |
| Release candidate commit / date | Pending |
| Backend tests / failures / errors / skipped | Pending |
| JaCoCo line and branch coverage (valid complete-suite report) | Pending |
| Frontend tests / failures | Pending |
| ESLint / production build | Pending |
| SonarCloud gate and analyzed commit | Pending |
| Postman/Newman final-revision assertions | Pending |
| Manual role-based workflows and built-preview security headers | Pending |
| Rehearsal and UX review evidence (R5/R6) | Pending actual execution record |
| Packaged backend JAR | Pending |

## 10. References and supporting evidence

- Q1/Q2: [Coverage and static analysis baseline](baseline.md), [JaCoCo screenshot](jacoco-baseline.png), [Sonar overview](sonarcloud-overview.png), [issue evidence](sonarcloud-issues.png), [quality counts](sonarcloud-quality-counts.png), [duplication](sonarcloud-duplications.png), [complexity](sonarcloud-complexity.png).
- Q3: [Postman collection instructions](../postman/README.md), [PR #137](https://github.com/Group-5-StudyMatch/studymatch/pull/137), [PR #154 with Newman results](https://github.com/Group-5-StudyMatch/studymatch/pull/154).
- Q4: [Performance report](../performance/performance-report.md), [measured results](../performance/results/summary.md), [baseline statistics](../performance/results/baseline-statistics.json), [load statistics](../performance/results/load-statistics.json).
- Q5: [ZAP assessment](../security/zap-assessment.md), [scanner export](../security/zap-report.md).
- Q6: [Manual security test results](../security/manual-security-tests.md), [reproducible script](../security/run-security-tests.py), [authentication design](../auth.md).
- Q7: [Measured quality improvements](improvements.md), [PR #159](https://github.com/Group-5-StudyMatch/studymatch/pull/159).
- Security fixes: [PR #167](https://github.com/Group-5-StudyMatch/studymatch/pull/167), [PR #168](https://github.com/Group-5-StudyMatch/studymatch/pull/168), [frontend header policy and verification](../security/frontend-headers.md), [PR #171, concurrent account creation fix](https://github.com/Group-5-StudyMatch/studymatch/pull/171).
- UI and release checks: [F5 PR #160](https://github.com/Group-5-StudyMatch/studymatch/pull/160), [G12 PR #166](https://github.com/Group-5-StudyMatch/studymatch/pull/166), [UX review](../ux-review.md), [demo rehearsal](../demo-rehearsal.md).

The Sprint 3 assessments demonstrate a documented quality cycle: measure, identify issues, implement targeted improvements, add regression tests and retain evidence. The latest release-candidate results remain to be recorded; no final-release pass is asserted by this summary alone.
