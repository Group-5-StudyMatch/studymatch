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

// Keep the created draft for retrying the same request without creating duplicates.
// A retry first reads the saved formation in case generation succeeded but its response was lost.
export async function submitFormation(request, draft, api) {
  const key = JSON.stringify([request.name, request.strategy, request.courseUnitId ?? null, [...request.studentIds].sort((a, b) => a - b)])
  let id
  if (draft.key === key && draft.id != null) {
    id = draft.id
    const existing = (await api.getFormation(id)).data
    if (existing?.generated === true && existing.id === id && Array.isArray(existing.groups) && existing.groups.length > 0) return existing
  } else {
    const created = (await api.createFormation(request)).data
    if (!Number.isSafeInteger(created?.id) || created.id <= 0) {
      throw new Error('The server did not return a valid formation ID. Check the formation history before retrying.')
    }
    id = created.id
    draft.key = key
    draft.id = id
  }
  const generated = (await api.generateFormation(id)).data
  if (generated?.id !== id || generated.generated !== true || !Array.isArray(generated.groups) || generated.groups.length === 0) {
    throw new Error('The server did not return a generated formation. Check the formation history or retry.')
  }
  return generated
}

// Eligibility is authoritative at fetch time; generation still rechecks it.
export function summarizeEligibility(participants, eligibleIds) {
  const eligible = new Set(eligibleIds.map(String))
  const eligibleCount = participants.filter(student => eligible.has(String(student.id))).length
  return { eligibleCount, excludedCount: participants.length - eligibleCount, sizes: estimateGroupSizes(eligibleCount) }
}

export function filterFormationStudents(students, query) {
  const search = query.trim().toLowerCase()
  return students.filter((student) =>
    [student.name, student.institutionalNumber, student.email]
      .some((value) => String(value ?? '').toLowerCase().includes(search)),
  )
}
