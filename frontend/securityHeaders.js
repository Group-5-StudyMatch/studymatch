// The built app does not need inline scripts or development WebSockets.
// Emotion/MUI generates inline CSS, and Vite may inline small font/image assets.
export function frontendSecurityHeaders(development = false) {
  const scriptSources = development ? "'self' 'unsafe-inline'" : "'self'"
  const connectionSources = development
    ? "'self' ws://localhost:* ws://127.0.0.1:*"
    : "'self'"

  const policy = [
    "default-src 'self'",
    `script-src ${scriptSources}`,
    "style-src 'self' 'unsafe-inline'",
    "img-src 'self' data:",
    "font-src 'self' data:",
    `connect-src ${connectionSources}`,
    "object-src 'none'",
    "base-uri 'self'",
    "frame-ancestors 'none'",
    "form-action 'self'",
  ].join('; ')

  return {
    'Content-Security-Policy': policy,
    'X-Frame-Options': 'DENY',
    'X-Content-Type-Options': 'nosniff',
  }
}
