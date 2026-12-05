import test from 'node:test'
import assert from 'node:assert/strict'
import { buildFormationReport, formatScore, isFormationResult } from '../src/utils/formationResults.js'

const participants = [{ id: 1, name: 'Student A', institutionalNumber: '1001' }, { id: 2, name: 'Student B' }, { id: 3, name: 'Student C' }]
const result = {
  strategy: 'COMPLEMENTARY', overallScore: 0.45, excludedStudentIds: [3], exclusions: [{ studentId: 3, reason: 'No evidence' }],
  groups: [{ groupNumber: 1, score: 0.45, studentIds: [1, 2], explanation: {
    coverageScore: 0.45, similarityScore: 0.7, weakThreshold: 0.5, summary: 'Coverage explanation',
    competencies: [
      { competencyIndex: 1, skillName: 'Programming', maxScore: 0.9, documentedMaxScore: 0.9, weakSpot: false, missingEvidenceCount: 0, strongestStudentIds: [1, 2] },
      { competencyIndex: 2, skillName: 'Algorithms', maxScore: 0, documentedMaxScore: null, weakSpot: true, missingEvidenceCount: 2, strongestStudentIds: [] },
      { competencyIndex: 3, skillName: 'Networking', maxScore: 0, documentedMaxScore: 0, weakSpot: true, missingEvidenceCount: 1, strongestStudentIds: [1] },
    ],
  } }],
}

test('maps G4 results, both metrics, members and tied contributors', () => {
  assert.equal(isFormationResult(result), true)
  const report = buildFormationReport(result, participants)
  assert.equal(report.assigned, 2)
  assert.equal(report.strategy, 'Complementary')
  assert.equal(report.overall, 0.45)
  assert.equal(report.groups[0].coverage, 0.45)
  assert.equal(report.groups[0].similarity, 0.7)
  assert.equal(report.groups[0].weakCount, 2)
  assert.deepEqual(report.groups[0].competencies[0].contributors.map(s => s.name), ['Student A', 'Student B'])
  assert.equal(report.exclusions[0].name, 'Student C')
  assert.equal(report.exclusions[0].reason, 'No evidence')
  assert.equal(report.exclusions.length, 1)
})

test('distinguishes no documented evidence from a documented zero', () => {
  const skills = buildFormationReport(result, participants).groups[0].competencies
  assert.equal(formatScore(skills[1].documentedScore), '—')
  assert.equal(formatScore(skills[1].modelScore), '0%')
  assert.equal(formatScore(skills[2].documentedScore), '0%')
  assert.equal(skills[1].missing, 2)
  assert.equal(formatScore(0.5), '50%')
  for (const value of [null, undefined, '0', NaN, -1, 1.1]) assert.equal(formatScore(value), '—')
})

test('handles older responses without explanations or exclusion reasons', () => {
  const report = buildFormationReport({ strategy: 'SIMILAR', groups: [{ groupNumber: 1, score: 1, studentIds: [4] }], excludedStudentIds: [3] }, participants)
  assert.equal(report.strategy, 'Similar')
  assert.equal(report.scoreLabel, 'Similarity objective')
  assert.equal(report.overall, null)
  assert.equal(report.groups[0].coverage, null)
  assert.equal(report.groups[0].weakCount, null)
  assert.deepEqual(report.groups[0].competencies, [])
  assert.equal(report.groups[0].members[0].known, false)
  assert.equal(report.exclusions[0].name, 'Student C')
  assert.match(report.exclusions[0].reason, /did not provide/)
})

test('handles empty reports without fabricating excluded student information', () => {
  assert.equal(isFormationResult({ groups: [] }), true)
  const report = buildFormationReport({ groups: [] })
  assert.equal(report.assigned, 0)
  assert.equal(report.exclusionDataAvailable, false)
  assert.equal(report.groups.length, 0)
})

test('rejects invalid group payloads and duplicate assignments', () => {
  for (const invalid of [null, {}, { groups: [null] }, { groups: [{ groupNumber: 1, studentIds: [] }] }, { groups: [{ groupNumber: 1, studentIds: [1, '1'] }] }, { groups: [{ groupNumber: 1, studentIds: [1] }, { groupNumber: 2, studentIds: [1] }] }, { groups: [{ groupNumber: 1, studentIds: [1] }, { groupNumber: 1, studentIds: [2] }] }]) assert.equal(isFormationResult(invalid), false)
})
