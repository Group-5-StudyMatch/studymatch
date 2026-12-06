# R10 — Student workspace and group collaboration

## Scope and compatibility

- The existing matching algorithm and group-size rules are unchanged.
- A formation can reference a curricular unit (`formations.course_unit_id`). The new wizard requires a unit; the existing API accepts omitted `courseUnitId` for legacy clients and tests. The server validates any provided unit against the actor's teaching assignment and every selected student's degree. Linked formations are visible to teachers assigned to the exact unit, not merely its degree.
- Legacy projects remain unclassified until linked by authorized staff. A linked unit is not freely replaceable. No destructive data migration is performed. Hibernate creates the nullable columns and message table; back up the database before startup.
- Student activity data comes from their authenticated account, current group membership, and their own exclusions after group generation. Units are the catalogue of the student's degree, not individual semester enrollments. Drafts are not student-visible. Existing onboarding remains accessible via My profile; the new default page is My activities.
- Staff may complete or reopen a generated project. Completion disables message sending and group adjustments. Completed project history is retained.
- Chats are text only, 1–2000 characters, with server-assigned sender and timestamp. The latest 100 messages are returned in chronological order; the open conversation refreshes every four seconds. Only current members can read/send; teachers/admins cannot read via this endpoint. Former members lose API access; new members can read the prior history of their new group. No notifications, attachments, search, full history pagination, or WebSockets in this release.
- No passwords or private grades are returned in workspace teammate data.

## API

| Method | Path | Access |
|---|---|---|
| GET | `/api/me/activities` | Authenticated linked student only |
| GET | `/api/me/groups/{groupId}/messages` | Current student member |
| POST | `/api/me/groups/{groupId}/messages` | Current student member, unfinished project; `{body}` |
| PUT | `/api/formations/{id}/activity/unit` | Authorized staff; `{courseUnitId}`; unclassified unfinished projects only |
| PUT | `/api/formations/{id}/activity/status` | Authorized staff; `{completed}`; generated projects only |

## Validation

Run `./mvnw clean test` in backend (do not point tests at MySQL), and `node --test tests/*.test.js`, `npm run lint`, `npm run build` in frontend. See StudentWorkspaceApiTest and the new formation wizard draft regression test. Tests must be executed in the project environment before release.
