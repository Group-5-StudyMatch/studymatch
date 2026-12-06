import { test } from 'node:test'
import assert from 'node:assert/strict'
import { frontendSecurityHeaders } from '../securityHeaders.js'

const directives = (headers) => Object.fromEntries(
  headers['Content-Security-Policy'].split('; ').map((part) => {
    const [name, ...values] = part.split(' ')
    return [name, values]
  }),
)

test('development and preview both deny framing and MIME sniffing', () => {
  for (const development of [true, false]) {
    const headers = frontendSecurityHeaders(development)
    assert.equal(headers['X-Frame-Options'], 'DENY')
    assert.equal(headers['X-Content-Type-Options'], 'nosniff')
    const csp = directives(headers)
    assert.deepEqual(csp['default-src'], ["'self'"])
    assert.deepEqual(csp['frame-ancestors'], ["'none'"])
    assert.deepEqual(csp['object-src'], ["'none'"])
    assert.deepEqual(csp['base-uri'], ["'self'"])
    assert.deepEqual(csp['form-action'], ["'self'"])
  }
})

test('built preview does not permit inline scripts, eval or external API connections', () => {
  const csp = directives(frontendSecurityHeaders())
  assert.deepEqual(csp['script-src'], ["'self'"])
  assert.deepEqual(csp['connect-src'], ["'self'"])
})

test('development allows React refresh and loopback HMR without unsafe eval', () => {
  const csp = directives(frontendSecurityHeaders(true))
  assert.deepEqual(csp['script-src'], ["'self'", "'unsafe-inline'"])
  assert.deepEqual(csp['connect-src'], ["'self'", 'ws://localhost:*', 'ws://127.0.0.1:*'])
})

test('both policies allow MUI styles and Vite inlined font and image assets', () => {
  for (const development of [true, false]) {
    const csp = directives(frontendSecurityHeaders(development))
    assert.deepEqual(csp['style-src'], ["'self'", "'unsafe-inline'"])
    assert.deepEqual(csp['font-src'], ["'self'", 'data:'])
    assert.deepEqual(csp['img-src'], ["'self'", 'data:'])
  }
})
