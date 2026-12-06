// Helpers for the formation history screen and the saved formation view.

export const STRATEGY_OPTIONS = [
  { value: 'ALL', label: 'All strategies' },
  { value: 'COMPLEMENTARY', label: 'Complementary' },
  { value: 'SIMILAR', label: 'Similar' },
]

export function strategyLabel(strategy) {
  const option = STRATEGY_OPTIONS.find(
    (item) => item.value !== 'ALL' && item.value === strategy,
  )
  return option ? option.label : 'Not specified'
}

function timeOf(value) {
  const time = new Date(value).getTime()
  return Number.isNaN(time) ? 0 : time
}

// newest formation first; the id breaks ties
export function sortNewestFirst(formations) {
  return [...formations].sort((a, b) => {
    const byDate = timeOf(b.createdAt) - timeOf(a.createdAt)
    return byDate !== 0 ? byDate : (b.id ?? 0) - (a.id ?? 0)
  })
}

export function filterByStrategy(formations, strategy) {
  return strategy === 'ALL'
    ? formations
    : formations.filter((formation) => formation.strategy === strategy)
}

export function formatDateTime(value) {
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return date.toLocaleString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function toNumber(value) {
  return value == null ? null : Number(value)
}

// Converts a saved formation (GET /api/formations/{id}) into the result shape
// that the formation results screen already understands.
export function savedFormationToResult(formation) {
  const excluded = Array.isArray(formation.excludedStudents) ? formation.excludedStudents : []

  return {
    id: formation.id,
    name: formation.name,
    createdAt: formation.createdAt,
    strategy: formation.strategy,
    overallScore: toNumber(formation.overallScore),
    groups: (Array.isArray(formation.groups) ? formation.groups : []).map((group) => ({
      groupNumber: group.number,
      studentIds: group.studentIds ?? [],
      score: toNumber(group.score),
      explanation: group.explanation ?? null,
    })),
    excludedStudentIds: excluded.map((student) => student.studentId),
    exclusions: excluded.map((student) => ({
      studentId: student.studentId,
      reason: student.reason,
    })),
  }
}

// Student records for the results screen. Excluded students that are missing
// from the student list are added from the formation itself.
export function buildParticipants(formation, students) {
  const known = Array.isArray(students) ? students : []
  const knownIds = new Set(known.map((student) => String(student.id)))
  const excluded = Array.isArray(formation.excludedStudents) ? formation.excludedStudents : []

  const extra = excluded
    .filter((student) => !knownIds.has(String(student.studentId)))
    .map((student) => ({ id: student.studentId, name: student.studentName }))

  return [...known, ...extra]
}