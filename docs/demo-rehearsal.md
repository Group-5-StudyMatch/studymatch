# R5 — Final demonstration and rehearsal (#117)

**Status:** Prepared; rehearsal evidence pending. This document is a plan until the team records the actual run.

## Setup

- Use a separate rehearsal copy of the fictional `studymatch_final` SQL fixture (74 students, four degrees, 16 saved formations). This supersedes the original 23-student rehearsal minimum; retain the original B2 dataset for legacy quality checks. Do not run mutation-heavy tests on the presentation database.
- Stop the backend before switching databases. Use the README startup procedure, existing local DB credentials and JWT secret, and set `SPRING_DATASOURCE_URL` to the rehearsal database in the backend terminal. Keep application security enabled. Start the frontend separately.
- Verify `/api/health`, frontend login, and fixture counts before the rehearsal. Use separate browser profiles for simultaneous student logins. Do not expose tokens or personal credentials.
- The accounts below are fictional; use the shared local fixture password distributed separately with the database. Do not commit credentials or secrets.

## Quality-first presentation and responsibilities

The teacher prioritizes software quality, test competence and whole-system understanding. Each team member must show application behavior, personally execute a relevant test, explain its expected result and assertions, and understand the full architecture. The proposed ten-minute speaking allocation below is adjustable; actual rehearsal duration must include test execution and transitions. Allow additional time if the teacher's allocation permits. Pre-download dependencies, warm the build, keep prepared consoles open, and retain actual full-suite evidence as a fallback if a live run is slow. Never present an earlier test result as a new run.

| Time | Presenter | Feature and test demonstration | What to explain |
|---|---|---|---|
| 0:00–2:30 | Carlos | Introduce architecture, administrator dashboard and academic management. Demonstrate course-specific skills using Psychology versus Engineering. Execute `CourseSkillApiTest#teacherCannotPublishCatalogue` or another prepared course-scope test. | HTTP request → security/controller → service → repository; expected 403 for an unauthorized operation; integration test versus unit test; JaCoCo coverage limitations. |
| 2:30–5:00 | Beatriz | Open both saved strategies; generate one live formation if time permits; explain scores and exclusions. Execute `MatchingAlgorithmTest#shouldAssignEveryStudentExactlyOnce`; present actual Q7 before/after evidence for both improvements. | Deterministic matching, invariants, expected vs actual behavior, edge cases, why a passing regression suite matters. |
| 5:00–7:30 | Dilay | Show two student teammates communicating and project lifecycle. Execute `StudentWorkspaceApiTest#nonMemberCannotReadOrSendEvenInSameFormation`; explain the negative security assertion. Present Q6/Q5 actual evidence and the remaining weaknesses. | Authentication versus authorization, server-side membership checks, persistence, why passing negative tests does not establish absolute security. |
| 7:30–10:00 | Eylul | Show actual JaCoCo, SonarCloud, Postman and JMeter evidence and the Q8 summary. Execute `node --test tests/formationWizard.test.js` and explain the draft retry assertion. | Line vs branch coverage; static analysis vs executable tests; API vs performance vs security tests; quality gate and measurement limitations. |

Every presenter must be ready to answer questions about **all** layers and tests, not only their own area. Reserve a question period if permitted. If the actual allocation is longer, demonstrate both live strategies, manual move/swap, onboarding with student55, portfolio export and more negative test cases instead of rushing.

## Executable test cards (one per presenter)

In a separate PowerShell terminal from the running demo backend, start at repository root. Remove the datasource override before any Maven test invocation so the test profile uses H2, not the presentation database. The commands below reference test classes and methods present on the inspected main branch. Reverify after merging Q7. For timing, use individual methods during the presentation; run the full suites beforehand. Record actual output, including failures.

### Carlos — Academic authorization and validation

```powershell
cd backend
Remove-Item Env:SPRING_DATASOURCE_URL -ErrorAction SilentlyContinue
.\mvnw.cmd '-Dtest=CourseSkillApiTest#teacherCannotPublishCatalogue' test
```

Explain the test fixture, restricted role, request, expected 403 and assertion; demonstrate that an admin can legitimately configure a catalogue. Backup: run the complete `CourseSkillApiTest` class, including `onboardingRejectsOtherDegreeAndBuildsEightCorrectAxes` and `adminCannotMixDegrees`.

### Beatriz — Matching algorithm and regression

```powershell
cd backend
Remove-Item Env:SPRING_DATASOURCE_URL -ErrorAction SilentlyContinue
.\mvnw.cmd '-Dtest=MatchingAlgorithmTest#shouldAssignEveryStudentExactlyOnce' test
```

Explain the Arrange–Act–Assert structure, unique assignment, expected group sizes and why both matching strategies need tests. Backup: run `MatchingAlgorithmTest` and `GroupAdjustmentApiTest`. Present Q7's actual comparable before/after metrics; do not assume improvements before measurement.

### Dilay — Workspace authorization and negative testing

```powershell
cd backend
Remove-Item Env:SPRING_DATASOURCE_URL -ErrorAction SilentlyContinue
.\mvnw.cmd '-Dtest=StudentWorkspaceApiTest#nonMemberCannotReadOrSendEvenInSameFormation' test
```

Explain why being in the same formation does not grant access to another group's chat. Expected rejection of reading and sending, not merely a hidden button. Backup: `StudentWorkspaceApiTest#completedProjectIsReadOnlyAndCanBeReopened`. Q6's older script needs unlinked demo students; run it only against a suitable disposable test database, not the final fixture. State the actual scope of the Q5 and Q6 reports.

### Eylul — Frontend regression and quality evidence

```powershell
cd frontend
node --test tests/formationWizard.test.js
```

Explain the retry test: a failed generation should reuse the existing saved formation ID rather than create a duplicate. Explain the test doubles and how this differs from an actual browser E2E run. Show final JaCoCo line/branch coverage, SonarCloud findings, API assertions, load test results and security limitations, with commit/environment references where available.

## Full regression and evidence before presenting

From repository root, use a dedicated test terminal:

```powershell
 git rev-parse --short HEAD
 cd backend
 Remove-Item Env:SPRING_DATASOURCE_URL -ErrorAction SilentlyContinue
 .\mvnw.cmd clean test
 cd ..\frontend
 node --test tests/*.test.js
 npm run lint
 npm run build
```

Record the actual test totals, failures, errors and skipped tests; preserve the JaCoCo report at `backend/target/site/jacoco/index.html` or a screenshot. Do not run mutation-heavy Newman/security scripts against the presentation database. Use the existing quality reports for historical evidence, label their revisions, and distinguish them from final release evidence. No secrets, tokens or real student information in evidence.

| Presenter | Test run / method | Expected assertion explained | Actual output / result | Can explain other layers? |
|---|---|---|---|---|
| Carlos | Pending | Pending | NT | Pending |
| Beatriz | Pending | Pending | NT | Pending |
| Dilay | Pending | Pending | NT | Pending |
| Eylul | Pending | Pending | NT | Pending |

## Technical questions to prepare (every teammate)

- Trace a request from React through the API client, JWT checks, controller, service, repository and MySQL. Describe how a failed request becomes a visible UI error.
- Explain unit, integration, API, UI regression, manual security, load and static analysis tests. What can each detect, and what can it not establish?
- Explain Arrange–Act–Assert, positive versus negative cases, boundary values, mocks versus a real test database, and why H2 is isolated from the demonstration database.
- Explain line/branch coverage, cyclomatic complexity, duplicate code, response-time percentiles, throughput and false positives. A passing gate is not proof of no defects.
- Know how to reproduce a failing test, inspect an assertion, identify the code path and run the complete regression suite after a fix.

- Why eight competencies per degree? How are skill scores calculated? Academic weighted evidence takes priority; self-assessment fills missing scores.
- How do complementary and similar matching differ? Coverage uses average of skill maxima; similarity uses one minus mean pairwise normalized absolute distance. Matching uses deterministic greedy grouping and swap improvement, not a guarantee of global optimality.
- Why only groups of four or five? Which cohort sizes are infeasible? Why are students without evidence excluded?
- How do JWT, role checks, teacher assignments and group membership restrict access? How does completion enforce read-only chat and block adjustments?
- What is the distinction between course catalogue and individual semester enrollment? What are the remaining limitations?

## Actual rehearsal record (complete after running)

| Field | Actual value |
|---|---|
| Date/time | Pending |
| Commit SHA (`git rev-parse --short HEAD`) | Pending |
| Participants present | Pending |
| Database / observed student count | Pending |
| Backend and frontend startup | Pending |
| Allocated time / measured rehearsal duration | Pending |
| Administrator flow | Not run |
| Teacher: both live strategies and explanations | Not run |
| Student: onboarding, profile, portfolio, goals, chat | Not run |
| Manual move/swap and lifecycle | Not run |
| Quality results presentation | Not run |
| Team technical questions (all four presenters) | Not run |
| Individual live test demonstrations (all four presenters) | Not run |
| Full regression test results and evidence | Pending |

### Problems encountered and follow-up

| Problem | Impact | Owner / issue | Resolution or limitation |
|---|---|---|---|
| Pending actual rehearsal | — | — | — |

### Completion decision

Pending: record who participated, actual results and duration. Do not mark the rehearsal complete until it has taken place. If any acceptance criterion was not met, document it as outstanding. Reset/recreate the rehearsal copy from the original SQL before repeating a mutable scenario.
