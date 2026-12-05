// Matching scores are normalized to [0, 1]; absent evidence is never a zero.
export function normalizedScore(value) {
  return typeof value === 'number' && Number.isFinite(value) && value >= 0 && value <= 1
    ? value : null
}

export function formatScore(value) {
  const score = normalizedScore(value)
  return score === null ? '—' : `${Number((score * 100).toFixed(1))}%`
}

export function isFormationResult(value) {
  if (!value || !Array.isArray(value.groups)) return false
  const groupNumbers = new Set()
  const assigned = new Set()
  for (const group of value.groups) {
    if (!group || !Number.isInteger(group.groupNumber) || group.groupNumber < 1 ||
      groupNumbers.has(group.groupNumber) || !Array.isArray(group.studentIds) || !group.studentIds.length) return false
    groupNumbers.add(group.groupNumber)
    for (const id of group.studentIds) {
      if (id == null || assigned.has(String(id))) return false
      assigned.add(String(id))
    }
  }
  return true
}

export function buildFormationReport(result, participants = []) {
  const roster = new Map(participants.map(student => [String(student.id), student]))
  const student = id => {
    const record = roster.get(String(id))
    return { id, name: record?.name || 'Student record unavailable', institutionalNumber: record?.institutionalNumber ?? null, known: Boolean(record) }
  }
  const groups = result.groups.map(group => {
    const explanation = group.explanation
    const threshold = normalizedScore(explanation?.weakThreshold)
    const competencies = Array.isArray(explanation?.competencies) ? explanation.competencies.filter(skill => skill && typeof skill === 'object').map((skill, i) => ({
      index: skill.competencyIndex ?? i + 1,
      name: skill.skillName || `Competency ${skill.competencyIndex ?? i + 1}`,
      modelScore: normalizedScore(skill.maxScore),
      documentedScore: normalizedScore(skill.documentedMaxScore),
      weak: typeof skill.weakSpot === 'boolean' ? skill.weakSpot : null,
      missing: Number.isInteger(skill.missingEvidenceCount) && skill.missingEvidenceCount >= 0 && skill.missingEvidenceCount <= group.studentIds.length ? skill.missingEvidenceCount : null,
      contributors: Array.isArray(skill.strongestStudentIds) ? skill.strongestStudentIds.map(student) : [],
    })) : []
    return {
      number: group.groupNumber,
      score: normalizedScore(group.score),
      members: group.studentIds.map(student),
      coverage: normalizedScore(explanation?.coverageScore),
      similarity: normalizedScore(explanation?.similarityScore),
      threshold,
      competencies,
      weakCount: competencies.length && competencies.every(skill => skill.weak !== null) ? competencies.filter(skill => skill.weak).length : null,
      summary: typeof explanation?.summary === 'string' ? explanation.summary : null,
    }
  }).sort((a, b) => a.number - b.number)
  const reasons = new Map((Array.isArray(result.exclusions) ? result.exclusions : []).filter(item => item && item.studentId != null).map(item => [String(item.studentId), typeof item.reason === 'string' ? item.reason : null]))
  const excludedIds = new Set([
    ...(Array.isArray(result.excludedStudentIds) ? result.excludedStudentIds.filter(id => id != null).map(String) : []),
    ...reasons.keys(),
  ])
  const exclusions = [...excludedIds].map(id => ({ ...student(id), reason: reasons.get(id) || 'The matching service did not provide an exclusion reason.' }))
  const strategy = result.strategy === 'COMPLEMENTARY' ? 'Complementary' : result.strategy === 'SIMILAR' ? 'Similar' : 'Not specified'
  return {
    groups,
    exclusions,
    exclusionDataAvailable: Array.isArray(result.excludedStudentIds) || Array.isArray(result.exclusions),
    strategy,
    scoreLabel: strategy === 'Complementary' ? 'Coverage objective' : strategy === 'Similar' ? 'Similarity objective' : 'Matching objective',
    overall: normalizedScore(result.overallScore),
    assigned: groups.reduce((count, group) => count + group.members.length, 0),
  }
}
