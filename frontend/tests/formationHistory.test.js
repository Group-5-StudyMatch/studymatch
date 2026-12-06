import { test } from 'node:test'
import assert from 'node:assert/strict'
import {
  buildParticipants,
  filterByStrategy,
  savedFormationToResult,
  sortNewestFirst,
  strategyLabel,
} from '../src/utils/formationHistory.js'
import { buildFormationReport, isFormationResult } from '../src/utils/formationResults.js'

const formations = [
  { id: 1, name: 'Old', strategy: 'SIMILAR', createdAt: '2026-11-01T10:00:00' },
  { id: 3, name: 'Newest', strategy: 'COMPLEMENTARY', createdAt: '2026-12-05T09:00:00.123456' },
  { id: 2, name: 'Middle', strategy: 'COMPLEMENTARY', createdAt: '2026-11-20T10:00:00' },
]

test('sorts formations from the most recent to the oldest', () => {
  assert.deepEqual(sortNewestFirst(formations).map((item) => item.id), [3, 2, 1])
})

test('uses the id to order formations created at the same time', () => {
  const same = [
    { id: 1, createdAt: '2026-12-01T10:00:00' },
    { id: 2, createdAt: '2026-12-01T10:00:00' },
  ]
  assert.deepEqual(sortNewestFirst(same).map((item) => item.id), [2, 1])
})

test('does not change the original list when sorting', () => {
  const copy = [...formations]
  sortNewestFirst(formations)
  assert.deepEqual(formations, copy)
})

test('filters formations by matching strategy', () => {
  assert.equal(filterByStrategy(formations, 'ALL').length, 3)
  assert.deepEqual(filterByStrategy(formations, 'COMPLEMENTARY').map((item) => item.id), [3, 2])
  assert.deepEqual(filterByStrategy(formations, 'SIMILAR').map((item) => item.id), [1])
})

test('names the matching strategies', () => {
  assert.equal(strategyLabel('COMPLEMENTARY'), 'Complementary')
  assert.equal(strategyLabel('SIMILAR'), 'Similar')
  assert.equal(strategyLabel('ALL'), 'Not specified')
  assert.equal(strategyLabel(undefined), 'Not specified')
})

const saved = {
  id: 7,
  name: 'Saved',
  strategy: 'COMPLEMENTARY',
  overallScore: 0.75,
  groups: [
    { id: 1, number: 1, score: 0.8, studentIds: [1, 2, 3, 4] },
    { id: 2, number: 2, score: 0.7, studentIds: [5, 6, 7, 8] },
  ],
  excludedStudents: [{ studentId: 9, studentName: 'Excluded Student', reason: 'No data' }],
}

test('converts a saved formation into a valid formation result', () => {
  const result = savedFormationToResult(saved)

  assert.equal(isFormationResult(result), true)
  assert.equal(result.id, 7)
  assert.equal(result.name, 'Saved')
  assert.equal(result.groups[0].groupNumber, 1)
  assert.deepEqual(result.excludedStudentIds, [9])
})

test('the saved result produces the same report as a generated result', () => {
  const students = [1, 2, 3, 4, 5, 6, 7, 8].map((id) => ({ id, name: `Student ${id}` }))
  const report = buildFormationReport(
    savedFormationToResult(saved),
    buildParticipants(saved, students),
  )

  assert.equal(report.groups.length, 2)
  assert.equal(report.assigned, 8)
  assert.equal(report.overall, 0.75)
  assert.equal(report.exclusions.length, 1)
  assert.equal(report.exclusions[0].name, 'Excluded Student')
  assert.equal(report.exclusions[0].reason, 'No data')
})

test('preserves server explanations in saved reports', () => {
  const explanation = { coverageScore: 0.8, similarityScore: 0.7, weakThreshold: 0.5,
    competencies: [{ skillName: 'Logic', maxScore: 0.8, documentedMaxScore: 0.8, weakSpot: false, missingEvidenceCount: 0, strongestStudentIds: [1] }] }
  const result = savedFormationToResult({ ...saved, groups: [{ ...saved.groups[0], explanation }] })
  assert.deepEqual(result.groups[0].explanation, explanation)
  const report = buildFormationReport(result, [{ id: 1, name: 'Student 1' }])
  assert.equal(report.groups[0].coverage, 0.8)
  assert.equal(report.groups[0].similarity, 0.7)
  assert.equal(report.groups[0].competencies[0].contributors[0].name, 'Student 1')
})

test('handles a formation without groups or excluded students', () => {
  const result = savedFormationToResult({ strategy: 'SIMILAR', groups: [], excludedStudents: [] })

  assert.deepEqual(result.groups, [])
  assert.equal(result.overallScore, null)
  assert.equal(isFormationResult(result), true)
})