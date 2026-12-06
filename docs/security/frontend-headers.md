# Frontend security headers — #165

## Motivation

Q5 finding 4 ([ZAP assessment](zap-assessment.md)) reported missing CSP,
anti-clickjacking and MIME-sniffing protections on the frontend. The historical
ZAP report is retained unchanged as the pre-fix evidence.

## Implementation

`frontend/securityHeaders.js` defines the response headers used by both Vite
`server.headers` and `preview.headers`. The existing `/api` proxy is preserved
and Vite preview inherits it by default.

- Content-Security-Policy starts with `default-src 'self'`, denies object
  embedding and framing, and limits base URIs and form actions to this origin.
- `X-Frame-Options: DENY` prevents framing in browsers that honor it.
- `X-Content-Type-Options: nosniff` prevents MIME type sniffing in relevant contexts.
- Preview permits scripts and API connections from the same origin only.
- Development alone permits inline scripts (React Fast Refresh) and loopback
  WebSockets (Vite HMR). Neither policy allows `unsafe-eval`.
- Both permit inline CSS for MUI/Emotion and data URI fonts/images for Vite's
  asset inlining. Inline styles remain a policy limitation; they are not an
  inline-script exception in preview.

These policies target the local Vite development and built-preview servers.
`npm run build` alone cannot attach HTTP headers to files in `dist`. For a
real deployment, configure equivalent preview-policy headers on the actual
HTTPS web server or reverse proxy. Vite preview is for local verification,
not a production-grade hosting server. CSP does not fix JWT storage or other
findings in Q5/Q6.

References: [Vite preview options](https://vite.dev/config/preview-options.html),
[Vite CSP notes](https://vite.dev/guide/features.html#content-security-policy-csp).

## Verification

From `frontend`, execute:

```powershell
node --test tests/*.test.js
npm run lint
npm run build
npm run preview -- --host 127.0.0.1 --port 4173 --strictPort
```

In another PowerShell terminal:

```powershell
curl.exe -sI http://127.0.0.1:4173/
curl.exe -sI http://127.0.0.1:4173/formations
```

Expect all three headers on both HTML responses and no `unsafe-inline` in
`script-src` on preview. With the backend running, use the built application
at `http://127.0.0.1:4173`: sign in, open a formation and a student workspace,
check the styling and the browser console for CSP violations. Repeat the
header check on `http://localhost:5173/` after starting `npm run dev`. Optional:
repeat the scoped ZAP passive scan and compare header alerts on the new server.

The four new Node tests exercise policy construction, not actual HTTP responses
or browser behavior. Record the observed results below before closing #165.

| Check | Actual result |
|---|---|
| Node regression tests | Pending |
| ESLint and build | Pending |
| Preview root and SPA route response headers | Root: HTTP 200 and all three headers observed with curl on 6 December 2026; separate SPA-route header check not recorded. |
| Development response headers | Pending |
| Browser login, formation, workspace and CSP console | PR #168 author reported successful manual application checks, styling and API communication; detailed per-screen console log not retained. |
| Repeat ZAP scan (optional) | Not run |
