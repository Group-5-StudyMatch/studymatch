# Test coverage baseline

Measured with JaCoCo (`./mvnw clean test`) before any refactoring.

- Date: 2026-12-06
- Commit: cd4449f

| Scope | Line coverage | Branch coverage |
|---|---|---|
| Overall | 85.5% | 79% |
| Package `service` | 96% | 85.6% |

## Service classes below 60% coverage

A class is listed when its line or branch coverage is below 60% (n/a = no branches).

| Class | Line | Branch |
|---|---|---|
| CourseUnitSkillService | 86.4% | 58.3% |

## Report

![JaCoCo report](jacoco-baseline.png)
## Q2 — SonarQube static analysis

### Assessment scope and method

- Evidence captured on 6 December 2026 from the StudyMatch SonarQube Cloud project, `main`, overall code where indicated in the screenshots.
- [SonarQube Cloud project](https://sonarcloud.io/project/overview?id=Group-5-StudyMatch_studymatch).
- The original Q2 procedure specified a local SonarQube Community Build in Docker and importing JaCoCo XML. Docker could not be run in the available environment; the existing cloud analysis was used instead. The local scan and XML import were not completed.
- The overview showed that the most recent analysis was approximately one hour old when captured. The analyzed commit SHA was not recorded, so these results must not be presented as a verified scan of the final release commit.
- Method-level cyclomatic complexity was obtained from the local backend JaCoCo XML report by summing covered and missed `COMPLEXITY` counters. These measurements are distinct from SonarQube's project-wide metrics. No tokens or credentials are included in this report.

### Static analysis results

| Metric | Observed result |
|---|---:|
| Quality gate | Passed |
| Lines of code (rounded by UI) | 5.6k |
| Open/confirmed issues (overview) | 2 |
| Overall cyclomatic complexity | 1,392 |
| Overall cognitive complexity | 573 |
| Overall duplicated lines density | 0.0% |
| Overall duplicated lines / blocks / files | 0 / 0 / 0 |
| New code duplicated lines density | 0.0% |
| SonarQube coverage | Not available in the captured analysis |

The earlier JaCoCo baseline above is retained separately. The passing cloud quality gate does not imply complete test coverage or the absence of all security weaknesses.

### Three highest-complexity backend methods (JaCoCo)

| Class | Method | Cyclomatic complexity |
|---|---|---:|
| `OnboardingService` | `submitOnboarding` | 18 |
| `CompetencyScoreService` | `calculateScores` | 17 |
| `FormationService` | `generateFormation` | 16 |

These methods contain multiple decision paths and are candidates for targeted regression tests or behavior-preserving refactoring. Complexity is not itself proof of a defect.

### Issue evidence

The captured issue list was filtered to open/confirmed Security and Reliability findings of Blocker, High or Medium severity. It displayed two Medium Reliability issues (40 minutes total estimated effort):

| File and line | Software quality | Severity | Finding | Suggested action |
|---|---|---|---|---|
| `frontend/src/pages/StudentForm.jsx:84` | Reliability | Medium | Super-linear regular expression runtime due to backtracking | Review the validation regex; simplify it while retaining valid/invalid input behavior and add regression cases. |
| `frontend/src/pages/UserManagement.jsx:45` | Reliability | Medium | Super-linear regular expression runtime due to backtracking | Apply the same review to account validation and test normal and long invalid inputs. |

A subsequent screenshot shows the All issues view on `main` with only the two status filters (Open and Confirmed). The software-quality facet reports Security 0, Reliability 2, and Maintainability 0. Together with the two Medium Reliability findings above, this supports the following breakdown for the captured analysis:

| Severity | Security | Reliability | Maintainability |
|---|---:|---:|---:|
| Blocker | 0 | 0 | 0 |
| High | 0 | 0 | 0 |
| Medium | 0 | 2 | 0 |
| Low | 0 | 0 | 0 |
| Info | 0 | 0 | 0 |
| **Total** | **0** | **2** | **0** |

Zero maintainability findings means none were reported by this analysis for the selected statuses, not that the code has no possible maintainability problems.

Q2 requested five relevant Sonar findings. Only two actual findings were supplied in the captured evidence. The three complex methods above are additional **review priorities**, not three additional Sonar issues. This distinction avoids inventing findings.

### Evidence and follow-up

- [Project overview and quality gate](sonarcloud-overview.png)
- [Duplication metrics](sonarcloud-duplications.png)
- [Complexity metrics](sonarcloud-complexity.png)
- [Filtered issue list](sonarcloud-issues.png)
- [Software-quality counts, including maintainability](sonarcloud-quality-counts.png)

Before claiming all Q2 criteria are met, record the analyzed commit and obtain an approved substitute for the unavailable local scan or complete the local scan and JaCoCo import. The two observed findings and the method-level complexity measurements can inform Q7; any before/after comparison must use comparable metrics and clearly identified revisions.
