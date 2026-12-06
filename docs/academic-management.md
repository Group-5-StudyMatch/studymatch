# Academic management and authorization

This change revises the earlier ADMIN-only grading decision. Students may be enrolled in one course (degree); teachers may be assigned multiple curricular units. A teacher sees students in the degree(s) containing their assigned units and can submit grades only in assigned units for students enrolled in the corresponding degree. Administrators retain their maintenance access. Students cannot change enrollment, teaching assignments or grades.

## Setup for existing databases

Hibernate's update mode adds a nullable students.course_id and teacher_course_units join table. No existing records are removed or automatically reassigned. Back up the database before schema changes. From Academic management as ADMIN, create courses/units if needed, enroll existing students individually (or use the explicit bulk action for a single-degree demo database), and assign teacher accounts to units. Create teacher accounts through Users. Unassigned teachers see no students or units; unassigned students remain accessible to administrators and themselves. No demo passwords are added. Existing demo records can be assigned through this screen.

## Formations

Teacher-created formations must contain students in a single authorized degree. Saved formation access and manual adjustments are checked against the current enrolled course of the selected cohort. A teacher loses access when that cohort is no longer within the teacher's academic scope. Administrators retain historical maintenance access. Group generation rules are unchanged. Existing unassigned formations remain accessible to administrators until the students are enrolled.

## Limits

This is degree-level enrollment, not term/class/individual curricular-unit enrollment. Teachers can view relevant students' full academic history, but can create grades only for their own assigned units. Admins retain unrestricted grading for exceptional maintenance. Existing aggregate dashboard statistics remain global. Formation scope is inferred from current student enrollment, not a historical snapshot. Prior documentation and quality evidence referring to the old ADMIN-only grade policy need updating/re-running.

## Course competencies

Degrees now have independent eight-skill catalogues. Administrators publish them and teachers configure weights for assigned units. See [Course-specific competencies](course-competencies.md) for the workflow, API and migration limitations.
