# Course-specific competencies

Each degree has a published catalogue of exactly eight distinct skills, connected through `course_skills`. Skills can be shared by multiple degrees. The eight-axis matching algorithm, group sizes, normalization, grade weighting and strategy formulas are unchanged. Axes are ordered by persistent skill ID; mixed-degree formation requests and incompatible vectors are rejected. Historical group explanations are reconstructed from current evidence and omitted when catalogues cannot be compared.

## Workflow

Administrators create a degree and publish its eight skills via Academic management → Configure course competencies. Teachers can open Course competencies from Students and configure weights only for assigned curricular units. A unit may map only to skills in its own degree. The grade-to-skill contribution is still the weighted average of normalized academic grades, with self-assessment as fallback. Student onboarding and goal choices use the student's course catalogue. Unconfigured degrees cannot generate competency vectors; administrators must publish their catalogue first.

## Migration and restrictions

Hibernate adds the `course_skills` join table; no grades, self-assessments or accounts are deleted. At application startup the original technical catalogue is associated with the two known technical demo degrees (if their mappings are compatible), or existing degrees mapping all eight legacy technical skills. Other degrees require explicit configuration. Existing unassigned students retain the legacy eight-skill catalogue for backwards compatibility, and administrators can still group all-unassigned legacy cohorts. Do not mix them with enrolled students. Existing catalogues are locked against replacement so recorded evidence is not silently reinterpreted. A curriculum change requiring a different catalogue needs an explicit evidence migration. Transfers between degrees with historic data are not comprehensively modeled; old records remain, and current competency scores ignore records from the previous degree. Do not transfer students with completed questionnaires or saved groups between incompatible degrees without reviewing their evidence. Current scores and weights may differ from historical saved formation scores. The previous quality reports and Postman expectations must be revalidated for this feature.

## API

- GET `/api/students/{id}/skills`: owner or authorized academic staff.
- GET `/api/courses/{id}/skills`: administrator or teacher assigned to that course.
- PUT `/api/academic-admin/courses/{id}/skills`: administrator only, `{ "names": [eight distinct names] }`.
- POST/PUT `/api/course-units/{id}/skills`: administrator or assigned teacher, `{ "skillId": 1, "weight": 0.8 }`. POST preserves the original duplicate check; PUT creates or updates a mapping.

The global `/api/skills` endpoint remains for compatibility and lists the entire registry; student-facing screens do not use it to choose competencies.
