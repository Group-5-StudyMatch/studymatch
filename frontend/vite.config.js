import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import { frontendSecurityHeaders } from './securityHeaders.js'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    headers: frontendSecurityHeaders(true),
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  preview: {
    headers: frontendSecurityHeaders(),
  },
})
