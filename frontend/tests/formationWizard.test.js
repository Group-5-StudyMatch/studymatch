import { test } from 'node:test'
import assert from 'node:assert/strict'
import { estimateGroupSizes, filterFormationStudents } from '../src/utils/formationWizard.js'

test('matches the backend 4–5 student distribution', () => {
  assert.deepEqual(estimateGroupSizes(4), [4])
  assert.deepEqual(estimateGroupSizes(9), [5, 4])
  assert.deepEqual(estimateGroupSizes(13), [5, 4, 4])
  assert.deepEqual(estimateGroupSizes(23), [5, 5, 5, 4, 4])
})

test('rejects impossible selected counts for the estimate', () => {
  for (const n of [0, 3, 6, 7, 11, -1, 4.5]) assert.equal(estimateGroupSizes(n), null)
})

test('all estimated distributions are balanced and conserve participants', () => {
  for (let count = 4; count <= 200; count++) {
    const sizes = estimateGroupSizes(count)
    if (!sizes) continue
    assert.equal(sizes.reduce((a, b) => a + b, 0), count)
    assert.ok(sizes.every((size) => size === 4 || size === 5))
    assert.ok(Math.max(...sizes) - Math.min(...sizes) <= 1)
  }
})

test('search matches names, numbers and emails without requiring strings', () => {
  const students = [{ name: 'Ana Costa', institutionalNumber: 1234, email: 'ana@example.test' }, { name: 'Bruno', institutionalNumber: '5678' }]
  assert.deepEqual(filterFormationStudents(students, ' ANA '), [students[0]])
  assert.deepEqual(filterFormationStudents(students, '1234'), [students[0]])
  assert.deepEqual(filterFormationStudents(students, 'EXAMPLE.TEST'), [students[0]])
  assert.deepEqual(filterFormationStudents(students, ''), students)
  assert.deepEqual(filterFormationStudents(students, 'unknown'), [])
})
