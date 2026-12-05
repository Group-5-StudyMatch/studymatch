// Mirrors the current backend GroupSizeDistributor, not the proposed 2–5 policy.
// This is an estimate until the server has filtered ineligible students.
export function estimateGroupSizes(count) {
  if (!Number.isInteger(count) || count < 4) return null
  const groups = Math.ceil(count / 5)
  const base = Math.floor(count / groups)
  if (base < 4) return null
  const remainder = count % groups
  return Array.from({ length: groups }, (_, index) => base + (index < remainder ? 1 : 0))
}

export function filterFormationStudents(students, query) {
  const search = query.trim().toLowerCase()
  return students.filter((student) =>
    [student.name, student.institutionalNumber, student.email]
      .some((value) => String(value ?? '').toLowerCase().includes(search)),
  )
}
