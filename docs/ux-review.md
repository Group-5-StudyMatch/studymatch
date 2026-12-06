# R6 — Collaborative UX review (#118)

**Status:** Review prepared; results pending. This is not a completed accessibility audit. F5 remains a separate detailed responsive/accessibility assessment.

## Execution plan

Use the same rehearsal copy and commit as R5. Split the checks among the four team members, then spend a few minutes reviewing each other's findings. Record actual observed results rather than assuming success from code or earlier tests.

| Reviewer (proposed) | Role / responsibility |
|---|---|
| Carlos | Admin and cross-role navigation; user and academic management |
| Beatriz | Teacher flows, student list, history and formation wizard/results |
| Dilay | Student workflows, mobile/keyboard and chat |
| Eylul | Visual consistency, feedback, errors and evidence consolidation |

Record commit, browser/version, viewport and participants: **Pending**.

Each team member should personally perform and record at least one positive and one negative test, and review another role's workflow. For each focused scenario, explain the precondition, input/action, expected behavior, actual behavior and why the test matters; attach a screenshot or reference to relevant automated test evidence when available. R5 includes individual executable test demonstrations. This UX review records observed browser behavior, not a substitute for automated regression tests.

## Screen checklist

Use P (pass), F (fail), N/A (not applicable) or NT (not tested). For each screen check desktop (1280px), mobile (360px), keyboard focus/labels, navigation/actions, and applicable loading/empty/error/success states. Add 768px and measured contrast evidence under F5 where possible. Do not mark an unobserved state P.

| Screen / route | Role | Desktop | Mobile | Keyboard | Navigation/actions | Feedback states |
|---|---|---|---|---|---|---|
| Login `/login` | All | NT | NT | NT | NT | NT |
| Dashboard `/dashboard` | Admin/teacher | NT | NT | NT | NT | NT |
| Users `/admin/users` | Admin | NT | NT | NT | NT | NT |
| Academic management `/admin/academics` | Admin | NT | NT | NT | NT | NT |
| Course competencies `/academic-skills` | Admin/teacher | NT | NT | NT | NT | NT |
| Students `/students` | Admin/teacher | NT | NT | NT | NT | NT |
| New/edit student `/students/new`, `/students/:id/edit` | Admin | NT | NT | NT | NT | NT |
| Student profile `/students/:id/profile` | Staff | NT | NT | NT | NT | NT |
| Academic history `/students/:id/history` | Staff | NT | NT | NT | NT | NT |
| Student portfolio/goals `/students/:id/portfolio`, `/students/:id/goals` | Staff | NT | NT | NT | NT | NT |
| Formation history `/formations` | Admin/teacher | NT | NT | NT | NT | NT |
| Formation wizard `/formations/new` | Admin/teacher | NT | NT | NT | NT | NT |
| Saved results `/formations/:id` (including move/swap and lifecycle) | Admin/teacher | NT | NT | NT | NT | NT |
| Activities `/me/activities` and chat | Student | NT | NT | NT | NT | NT |
| Profile `/me/profile` | Student | NT | NT | NT | NT | NT |
| Edit profile `/me/profile/edit` | Student | NT | NT | NT | NT | NT |
| History `/me/history` | Student | NT | NT | NT | NT | NT |
| Onboarding `/me/onboarding` | Student | NT | NT | NT | NT | NT |
| Portfolio `/me/portfolio` | Student | NT | NT | NT | NT | NT |
| Goals `/me/goals` | Student | NT | NT | NT | NT | NT |
| Forbidden `/403`, not found `/404` | All | NT | NT | NT | NT | NT |

## Focused cross-role scenarios

| Check | Expected | Actual |
|---|---|---|
| Admin and teacher login | Dashboard, correct visible navigation | NT |
| Student login | My activities; profile links to onboarding if needed | NT |
| Teacher with no assigned units | Clear empty state; no access to unauthorized cohorts | NT |
| Student opens staff route | Forbidden page | NT |
| Invalid email/grade/empty required field | Visible validation, no unintended save | NT |
| Successful edit / add grade | Success feedback and refreshed data | NT |
| Loading, empty, request error and retry | Clear state with recovery where available | NT |
| Formation with mixed degrees or insufficient eligible count | Clear rejection/disabled progression | NT |
| Group scores and explanations | Understandable strategy, score, group size, exclusion reasons | NT |
| Completed project | Chat read-only; adjustments hidden; reopen restores active state | NT |
| Chat membership change | Previous group inaccessible; new membership reflected after refresh | NT |
| Visual consistency | Consistent heading, typography, spacing, colors and action styles | NT |
| Responsive navigation | No page-level horizontal overflow; content usable at 360/1280px | NT |
| Keyboard | Reach controls, visible focus, labels, dialog focus and escape | NT |
| Browser console | Record errors/warnings during observed flows | NT |

## Individual cross-role test evidence

| Reviewer | Positive test and actual result | Negative/boundary test and actual result | Other role reviewed | Evidence/reference |
|---|---|---|---|---|
| Carlos | NT | NT | NT | Pending |
| Beatriz | NT | NT | NT | Pending |
| Dilay | NT | NT | NT | Pending |
| Eylul | NT | NT | NT | Pending |

## Findings and correction register

| ID | Screen / steps | Observed issue | Impact (blocking/high/medium/low) | Owner / GitHub issue | Status |
|---|---|---|---|---|---|
| Pending | — | — | — | — | — |

Fix delivery-blocking findings first. Link any follow-up issue or R7 correction; record deferred limitations honestly. Do not reopen already completed features solely for cosmetic refinements near delivery.

## Review conclusion

Pending actual team review. Record participant names, date, viewport evidence, failures and open follow-ups. A partial review must be labeled partial; close R6 as completed only when the team has actually verified its acceptance criteria.
