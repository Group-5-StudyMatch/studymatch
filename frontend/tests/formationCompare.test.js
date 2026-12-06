import { test } from 'node:test'
import assert from 'node:assert/strict'
import { compareComposition, compareStudentSets, comparisonPermissions, summarizeFormation } from '../src/utils/formationCompare.js'

const weak = (name) => ({ skillName: name })
const first = {
  id: 1, name: 'A', strategy: 'COMPLEMENTARY', overallScore: '0.8', generated: true,
  selectedStudentIds: [1, 2, 3, 4, 5, 6, 7, 8],
  excludedStudents: [],
  groups: [
    { number: 1, studentIds: [1, 2, 3, 4], explanation: { coverageScore: 0.9, weakCompetencies: [] } },
    { number: 2, studentIds: [5, 6, 7, 8], explanation: { coverageScore: 0.7, weakCompetencies: [weak('Electronics')] } },
  ],
}
const second = {
  id: 2, name: 'B', strategy: 'SIMILAR', overallScore: 0.6, generated: true,
  selectedStudentIds: [1, 2, 3, 4, 5, 6, 7, 9],
  groups: [
    { number: 1, studentIds: [1, 2, 3, 4], explanation: { coverageScore: 0.5, weakCompetencies: [weak('Electronics'), weak('Networking')] } },
    { number: 2, studentIds: [5, 6, 7, 9], explanation: { coverageScore: 0.6, weakCompetencies: [weak('Electronics')] } },
  ],
}

test('summarizes counts, scores and weak competencies', () => {
  const s = summarizeFormation(second)
  assert.equal(s.studentCount, 8)
  assert.equal(s.groupCount, 2)
  assert.equal(s.overallScore, 0.6)
  assert.equal(s.meanCoverage, 0.55)
  assert.equal(s.groupsWithWeakSpots, 2)
  assert.deepEqual(s.weakCompetencies, [{ name: 'Electronics', groupCount: 2 }, { name: 'Networking', groupCount: 1 }])
  assert.equal(summarizeFormation(first).overallScore, 0.8)
})

test('detects different student sets', () => {
  assert.deepEqual(compareStudentSets(first, second), { same: false, onlyInFirst: ['8'], onlyInSecond: ['9'] })
  assert.equal(compareStudentSets(first, first).same, true)
})

test('finds students whose teammates changed', () => {
  const result = compareComposition(first, second)
  assert.equal(result.compared, 7)
  // students 1-4 kept all teammates; 5, 6, 7 lost student 8
  assert.equal(result.changed, 3)
  assert.equal(result.rows.find((r) => r.studentId === '1').changed, false)
  assert.deepEqual(result.rows.find((r) => r.studentId === '5').keptTeammates, ['6', '7'])
})

test('handles missing data without throwing', () => {
  assert.equal(summarizeFormation({}).groupCount, 0)
  assert.equal(compareComposition({}, null).compared, 0)
})

test('preserves unknown scores and incomplete explanations', () => {
  const summary = summarizeFormation({ overallScore: null, groups: [{ explanation: { coverageScore: null } }, { explanation: { coverageScore: 0.8, weakCompetencies: [] } }] })
  assert.equal(summary.overallScore, null)
  assert.equal(summary.meanCoverage, null)
  assert.equal(summary.weakEvidenceComplete, false)
  assert.equal(summarizeFormation({ overallScore: '' }).overallScore, null)
})

test('preserves genuine zero scores', () => {
  const summary = summarizeFormation({ overallScore: 0, groups: [{ explanation: { coverageScore: 0, weakCompetencies: [] } }] })
  assert.equal(summary.overallScore, 0)
  assert.equal(summary.meanCoverage, 0)
  assert.equal(summary.weakEvidenceComplete, true)
})

test('compares coverage but not objectives for different strategies with the same cohort', () => {
  assert.deepEqual(comparisonPermissions(first, { ...first, strategy: 'SIMILAR' }), { coverage: true, objective: false })
  assert.deepEqual(comparisonPermissions(first, first), { coverage: true, objective: true })
})

test('suppresses differences for different selected or assigned cohorts', () => {
  assert.deepEqual(comparisonPermissions(first, second), { coverage: false, objective: false })
  assert.deepEqual(comparisonPermissions(first, { ...second, selectedStudentIds: first.selectedStudentIds }), { coverage: false, objective: false })
})
