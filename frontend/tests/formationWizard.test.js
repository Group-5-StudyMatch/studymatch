import { test } from 'node:test'
import assert from 'node:assert/strict'
import { estimateGroupSizes, filterFormationStudents, submitFormation, summarizeEligibility } from '../src/utils/formationWizard.js'

const request = { name: 'Demo groups', strategy: 'COMPLEMENTARY', studentIds: [1, 2, 3, 4] }
const generated = { id: 8, generated: true, groups: [{ number: 1 }] }

test('creates a formation with the required payload and generates by its saved ID', async () => {
  const calls = []
  const draft = {}
  const result = await submitFormation(request, draft, {
    createFormation: async (body) => { calls.push(['create', body]); return { data: { id: 8 } } },
    generateFormation: async (id) => { calls.push(['generate', id]); return { data: generated } },
  })
  assert.deepEqual(calls, [['create', request], ['generate', 8]])
  assert.equal(draft.id, 8)
  assert.deepEqual(result, generated)
})

test('retries a failed generation without creating another formation', async () => {
  const draft = {}
  let creations = 0
  let attempts = 0
  const api = {
    createFormation: async () => { creations++; return { data: { id: 8 } } },
    getFormation: async () => ({ data: { id: 8, generated: false, groups: [] } }),
    generateFormation: async () => {
      if (++attempts === 1) throw new Error('Temporary failure')
      return { data: generated }
    },
  }
  await assert.rejects(submitFormation(request, draft, api), /Temporary failure/)
  assert.deepEqual(await submitFormation(request, draft, api), generated)
  assert.equal(creations, 1)
  assert.equal(attempts, 2)
})

test('recovers a generated formation when the original response was lost', async () => {
  const draft = {}
  const api = {
    createFormation: async () => ({ data: { id: 8 } }),
    getFormation: async () => ({ data: generated }),
    generateFormation: async () => { throw new Error('Lost response') },
  }
  await assert.rejects(submitFormation(request, draft, api), /Lost response/)
  assert.deepEqual(await submitFormation(request, draft, api), generated)
})

test('does not generate when creation returns an invalid ID', async () => {
  await assert.rejects(submitFormation(request, {}, {
    createFormation: async () => ({ data: {} }),
    generateFormation: async () => assert.fail('Must not generate'),
  }), /valid formation ID/)
})

test('uses eligible rather than selected count for group sizes', () => {
  const students = Array.from({ length: 7 }, (_, i) => ({ id: i + 1 }))
  assert.deepEqual(summarizeEligibility(students, [1, 2, 3, 4, 5, 6]), { eligibleCount: 6, excludedCount: 1, sizes: null })
  assert.deepEqual(summarizeEligibility(students, ['1', 2, 3, 4, 5]), { eligibleCount: 5, excludedCount: 2, sizes: [5] })
})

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

test('changing curricular unit creates a separate formation draft', async () => {
  const draft = {}
  let creations = 0
  const api = {
    createFormation: async () => ({ data: { id: ++creations } }),
    generateFormation: async id => ({ data: { id, generated: true, groups: [{ number: 1 }] } }),
    getFormation: async () => assert.fail('Different curricular units must not reuse a draft'),
  }
  await submitFormation({ ...request, courseUnitId: 10 }, draft, api)
  await submitFormation({ ...request, courseUnitId: 11 }, draft, api)
  assert.equal(creations, 2)
})
