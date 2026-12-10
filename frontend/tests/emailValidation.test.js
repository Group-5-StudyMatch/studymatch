import { test } from 'node:test'
import assert from 'node:assert/strict'
import { isValidEmail } from '../src/utils/emailValidation.js'

test('accepts standard email addresses and subdomains', () => {
  for (const email of ['ana@example.pt', 'A.B+tag@students.example.edu', "o'neil@example.com"]) {
    assert.equal(isValidEmail(email), true, email)
  }
})

test('preserves trimming of surrounding whitespace', () => {
  assert.equal(isValidEmail('  ana@example.pt\n'), true)
})

test('rejects empty and non-string values', () => {
  for (const value of ['', '   ', null, undefined, 123, {}]) {
    assert.equal(isValidEmail(value), false)
  }
})

test('requires exactly one at sign and a nonempty local part', () => {
  for (const email of ['ana.example.pt', '@example.pt', 'ana@@example.pt', 'ana@other@example.pt']) {
    assert.equal(isValidEmail(email), false, email)
  }
})

test('requires a domain separator and characters on both sides', () => {
  for (const email of ['ana@', 'ana@example', 'ana@.pt', 'ana@example.']) {
    assert.equal(isValidEmail(email), false, email)
  }
  assert.equal(isValidEmail('a@b.c'), true)
})

test('rejects internal whitespace', () => {
  for (const email of ['a b@example.pt', 'ana@exam ple.pt', 'ana@example.\tpt', 'ana@ex\nample.pt']) {
    assert.equal(isValidEmail(email), false, email)
  }
})

test('handles very long malformed inputs without regex backtracking', () => {
  const long = 'a'.repeat(100_000)
  assert.equal(isValidEmail(long), false)
  assert.equal(isValidEmail(`${long}@${long}`), false)
  assert.equal(isValidEmail(`${long}@${'@'.repeat(100_000)}example.pt`), false)
  assert.equal(isValidEmail(`ana@${'.'.repeat(100_000)} ` + 'x'), false)
})
