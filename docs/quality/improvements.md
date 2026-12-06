# Q7 – Backend Quality Improvements

## 1. Objective

This document presents two measurable backend quality improvements implemented during Sprint 3 as part of issue #110.

The improvements focus on test coverage and code maintainability while preserving the expected application behaviour.

## 2. Quality Assessment Findings

The Sprint 3 quality assessment activities considered test coverage, maintainability, performance and security.

JaCoCo identified insufficient branch coverage in CourseUnitSkillService and high cyclomatic complexity in OnboardingService.

These two issues were selected because they could be addressed without introducing significant architectural changes or modifying the expected application behaviour.

Performance and security were not selected as implementation targets for this issue. No new performance or security improvement is claimed.

## 3. Initial Baseline

The initial baseline was collected on 6 December 2026 using:

`mvnw.cmd clean test`

The complete backend test suite produced the following results:

| Metric | Baseline |
|---|---:|
| Tests executed | 383 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build result | SUCCESS |

JaCoCo version 0.8.13 was used to collect coverage and cyclomatic complexity metrics.

## 4. Improvement 1 – Test Coverage

### 4.1 Initial Problem

CourseUnitSkillService contained insufficiently tested execution paths, particularly those related to input validation, missing entities, weight updates and retrieval of course unit skill associations.

The initial branch coverage was 61.54%, indicating that several decision paths were not exercised.

### 4.2 Justification

Course unit skill associations contribute to competency score calculations. Insufficient test coverage in this service increases the risk of undetected regressions affecting competency-related functionality.

Improving the existing unit tests provides additional confidence without requiring changes to production code.

### 4.3 Implementation

The following file was updated:

`backend/src/test/java/upt/group5/studymatch/service/CourseUnitSkillServiceTest.java`

Ten additional unit tests were introduced, covering:

- Null weights.
- Non-finite weights.
- Negative weights.
- Missing course units.
- Missing skills.
- Invalid weights during updates.
- Missing course units during updates.
- Updating existing associations.
- Creating new associations through the weight-saving operation.
- Retrieving associations and rejecting unknown course units.

No production code changes were required for this improvement.

### 4.4 Results

| Metric | Before | After | Improvement |
|---|---:|---:|---:|
| Line coverage | 80.56% | 97.22% | +16.66 pp |
| Branch coverage | 61.54% | 88.46% | +26.92 pp |
| Instruction coverage | 70.65% | 94.03% | +23.38 pp |
| Method coverage | 44.44% | 100.00% | +55.56 pp |
| Covered lines | 29/36 | 35/36 | +6 |
| Covered branches | 16/26 | 23/26 | +7 |
| Covered methods | 4/9 | 9/9 | +5 |

The targeted post-improvement tests achieved higher coverage than the original complete-suite baseline.

The remaining uncovered branches are located in the requireCatalogueSkill method.

## 5. Improvement 2 – Code Maintainability

### 5.1 Initial Problem

The submitOnboarding method in OnboardingService had a cyclomatic complexity of 18.

The method combined several responsibilities, including student retrieval, academic history verification, questionnaire validation, individual answer validation, skill catalogue validation and persistence.

This concentration of responsibilities made the method more difficult to understand and maintain.

### 5.2 Justification

Onboarding is an important application workflow because it allows students without academic history to provide initial competency information.

Reducing the complexity of individual methods improves readability and makes future modifications easier to isolate and review.

### 5.3 Implementation

The following file was refactored:

`backend/src/main/java/upt/group5/studymatch/service/OnboardingService.java`

The original workflow was separated into private methods with specific responsibilities:

- findStudent
- validateAcademicHistory
- validateQuestionnaire
- validateAnswers
- validateAnswer
- validateRequiredSkills
- saveAnswers

The public method now coordinates the onboarding workflow through these smaller methods.

The transactional boundary was retained. The refactoring was intended to preserve the validation rules, exception handling and persistence behaviour.

Existing tests were retained and used as regression tests.

### 5.4 Results

| Metric | Before | After | Improvement |
|---|---:|---:|---:|
| submitOnboarding cyclomatic complexity | 18 | 1 | 94.44% reduction |
| Maximum method complexity | 18 | 9 | 50.00% reduction |
| Total class complexity | 25 | 32 | +7 |

The maximum cyclomatic complexity of an individual method was reduced from 18 to 9.

The total class complexity increased because JaCoCo assigns a base complexity to each extracted method. Therefore, the improvement concerns the distribution of complexity and the maintainability of individual methods rather than the elimination of business decisions.

## 6. Post-Implementation Validation

The complete backend test suite was executed again on 6 December 2026 using:

`mvnw.cmd clean test`

| Metric | Before | After |
|---|---:|---:|
| Tests executed | 383 | 393 |
| Failures | 0 | 0 |
| Errors | 0 | 0 |
| Skipped | 0 | 0 |
| Build result | SUCCESS | SUCCESS |

Ten additional tests were introduced. No existing tests were intentionally removed or disabled.

All 393 backend tests passed successfully.

## 7. Quality Measurement Limitations

During the post-implementation complete test execution, Maven Surefire reported a forked JVM shutdown timeout.

Although the Maven build completed successfully, the generated JaCoCo report showed zero coverage for the evaluated classes and could not be used as reliable coverage evidence.

The relevant quality assessment was therefore repeated using:

`mvnw.cmd clean test -Dtest=CourseUnitSkillServiceTest,OnboardingServiceTest`

This targeted execution generated usable JaCoCo coverage results.

The initial coverage metrics were collected from the complete backend test suite, whereas the final coverage metrics presented in this document were collected from the targeted test execution.

Consequently, the coverage results demonstrate improved coverage of CourseUnitSkillService but should not be interpreted as a complete-suite coverage comparison.

The cyclomatic complexity metrics remain comparable because they are derived from the compiled code structure.

No new SonarQube, JMeter or security assessment results are claimed as part of these two improvements.

## 8. Results for Q8 – Final Quality Summary

| Quality attribute | Component | Metric | Before | After |
|---|---|---|---:|---:|
| Test coverage | CourseUnitSkillService | Line coverage | 80.56% | 97.22% |
| Test coverage | CourseUnitSkillService | Branch coverage | 61.54% | 88.46% |
| Test coverage | CourseUnitSkillService | Method coverage | 44.44% | 100.00% |
| Maintainability | OnboardingService | Main method complexity | 18 | 1 |
| Maintainability | OnboardingService | Maximum method complexity | 18 | 9 |
| Regression testing | Backend | Passing tests | 383 | 393 |

The final coverage figures originate from targeted unit tests. The regression testing figures originate from the complete backend test suite.

## 9. Conclusion

Two measurable backend quality improvements were implemented during Sprint 3.

The first improvement increased the coverage of CourseUnitSkillService by exercising previously untested execution paths.

The second improvement reduced the complexity of the main onboarding method and distributed its responsibilities across smaller methods.

The complete backend test suite passed with 393 successful tests, providing regression evidence for the implemented changes.

The results are available for inclusion in the final quality summary associated with Q8.