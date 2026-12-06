# StudyMatch v1.0.0

StudyMatch helps teachers form balanced study groups from students' grades and skill self-assessments, and explains why each group was formed.

## Highlights
- **Group formation:** choose students, a strategy (complementary or similar) and a group size, then see each group with an explanation of its competencies and weak spots.
- **Adjust and compare:** move or swap students between groups with size checks, and compare two saved formations side by side.
- **Courses and teachers:** each degree has its own eight competencies; teachers see the students of their degrees and grade their own curricular units.
- **Students:** competency profile, onboarding questionnaire on first login, development goals, a portfolio that can be saved as PDF, and a workspace with projects, teammates and group messages.
- **Administration:** dashboard with key numbers and the latest formations, user management and academic management.
- **Quality:** responsive and accessibility checks on phone, tablet and desktop; Postman, JaCoCo, SonarQube, JMeter, manual security tests and an OWASP ZAP assessment. See the [consolidated quality summary](quality/quality-summary.md).

## Getting started
See the [README](../README.md) for setup, environment variables and the demo dataset.

## Known limitations
- Logout does not revoke the token on the server, and there is no limit on failed login attempts.
- The four Q5 findings (#162–#165) were addressed in code: input validation, concurrent duplicate account creation and frontend security headers. A repeat active ZAP scan is not recorded. Other integrity conflicts can receive the same duplicate-email message.
- Production hosting must configure HTTPS and equivalent security headers; the built frontend was checked using local Vite preview.
- Group messages refresh every few seconds; no notifications or attachments.

Full list of changes: [CHANGELOG](../CHANGELOG.md).
