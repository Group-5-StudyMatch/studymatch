// Helpers for comparing two saved formations. Pure functions, no requests.
import { normalizedScore } from './formationResults.js'

// Preserve missing evidence; Number(null) and Number('') would incorrectly become zero.
const parseScore = (value) => {
  if (typeof value === 'string' && value.trim() !== '') return normalizedScore(Number(value))
  return normalizedScore(value)
}

const mean = (values) => {
  if (!values.length || values.some((value) => value === null)) return null
  return values.reduce((sum, value) => sum + value, 0) / values.length
}

// The numbers shown for one formation in the comparison.
export function summarizeFormation(formation) {
  const groups = Array.isArray(formation?.groups) ? formation.groups : []
  const studentIds = Array.isArray(formation?.selectedStudentIds) ? formation.selectedStudentIds : []
  const assigned = groups.reduce((count, group) => count + (group.studentIds?.length ?? 0), 0)

  // a competency is weak in a group when no member reaches the threshold
  const weak = new Map()
  for (const group of groups) {
    for (const skill of group.explanation?.weakCompetencies ?? []) {
      const name = skill.skillName || `Competency ${skill.competencyIndex}`
      weak.set(name, (weak.get(name) ?? 0) + 1)
    }
  }

  return {
    id: formation?.id,
    name: formation?.name ?? 'Unnamed formation',
    strategy: formation?.strategy,
    createdAt: formation?.createdAt,
    generated: Boolean(formation?.generated),
    studentCount: studentIds.length,
    assignedCount: assigned,
    excludedCount: Array.isArray(formation?.excludedStudents) ? formation.excludedStudents.length : 0,
    groupCount: groups.length,
    overallScore: parseScore(formation?.overallScore),
    meanCoverage: mean(groups.map((group) => parseScore(group.explanation?.coverageScore))),
    weakEvidenceComplete: groups.length > 0 && groups.every((group) => Array.isArray(group.explanation?.weakCompetencies)),
    groupsWithWeakSpots: groups.filter((group) => (group.explanation?.weakCompetencies ?? []).length > 0).length,
    weakCompetencies: [...weak.entries()]
      .map(([name, groupCount]) => ({ name, groupCount }))
      .sort((a, b) => b.groupCount - a.groupCount || a.name.localeCompare(b.name)),
  }
}

// Which students appear in only one of the two formations.
export function compareStudentSets(first, second) {
  const a = new Set((first?.selectedStudentIds ?? []).map(String))
  const b = new Set((second?.selectedStudentIds ?? []).map(String))
  return {
    same: a.size === b.size && [...a].every((id) => b.has(id)),
    onlyInFirst: [...a].filter((id) => !b.has(id)),
    onlyInSecond: [...b].filter((id) => !a.has(id)),
  }
}

// Differences are meaningful only for matching cohorts; objective scores also need the same strategy.
export function comparisonPermissions(first, second) {
  const sameSelected = compareStudentSets(first, second).same
  const assigned = (formation) => new Set((formation?.groups ?? []).flatMap((group) => (group.studentIds ?? []).map(String)))
  const a = assigned(first)
  const b = assigned(second)
  const sameAssigned = a.size > 0 && a.size === b.size && [...a].every((id) => b.has(id))
  const coverage = sameSelected && sameAssigned
  const strategy = first?.strategy
  return {
    coverage,
    objective: coverage && ['COMPLEMENTARY', 'SIMILAR'].includes(strategy) && strategy === second?.strategy,
  }
}

function teammatesOf(formation) {
  const map = new Map()
  for (const group of formation?.groups ?? []) {
    const ids = (group.studentIds ?? []).map(String)
    for (const id of ids) {
      map.set(id, { group: group.number, mates: new Set(ids.filter((other) => other !== id)) })
    }
  }
  return map
}

// For every student grouped in both formations: their group in each one and
// whether their teammates are different.
export function compareComposition(first, second) {
  const a = teammatesOf(first)
  const b = teammatesOf(second)
  const rows = []
  for (const [id, inA] of a) {
    const inB = b.get(id)
    if (!inB) continue
    const kept = [...inA.mates].filter((mate) => inB.mates.has(mate))
    rows.push({
      studentId: id,
      groupInFirst: inA.group,
      groupInSecond: inB.group,
      keptTeammates: kept,
      changed: kept.length !== inA.mates.size || inA.mates.size !== inB.mates.size,
    })
  }
  rows.sort((x, y) => Number(y.changed) - Number(x.changed) || x.groupInFirst - y.groupInFirst)
  return {
    rows,
    compared: rows.length,
    changed: rows.filter((row) => row.changed).length,
  }
}
