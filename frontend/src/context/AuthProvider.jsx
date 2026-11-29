import { useEffect, useState } from 'react'
import { AuthContext } from './AuthContext'
import { getCurrentUser, loginUser } from '../api/authApi'

function normalizeUser({ name, role, studentId }) {
  return {
    name: name?.trim() || role,
    role,
    studentId: studentId ?? null
  }
}

export default function AuthProvider({ children }) {

  const [user, setUser] = useState(null)

  const [loading, setLoading] = useState(
    () => Boolean(localStorage.getItem('token'))
  )

  const [sessionError, setSessionError] = useState(null)

  // Restore the authenticated user after refreshing.
  useEffect(() => {
    const controller = new AbortController()

    function clearSession() {
      controller.abort()
      setUser(null)
      setSessionError(null)
      setLoading(false)
    }

    window.addEventListener('auth:expired', clearSession)

    if (localStorage.getItem('token')) {
      getCurrentUser(controller.signal)
        .then(({ data }) => {
          if (!controller.signal.aborted) {
            setUser(normalizeUser(data))
          }
        })
        .catch((error) => {
          if (controller.signal.aborted) return

          if (error.response?.status === 401) {
            localStorage.removeItem('token')
            setUser(null)
          } else {
            setSessionError(
              'Could not restore your session.'
            )
          }
        })
        .finally(() => {
          if (!controller.signal.aborted) {
            setLoading(false)
          }
        })
    }

    return () => {
      controller.abort()
      window.removeEventListener('auth:expired', clearSession)
    }
  }, [])

  // Authenticate the user.
  async function login(email, password) {
    const { data } = await loginUser(email, password)

    if (!data.token) {
      throw new Error('Missing authentication token')
    }

    const account = normalizeUser(data)

    localStorage.setItem('token', data.token)
    setSessionError(null)
    setUser(account)

    return account
  }

  // Remove the current session.
  function logout() {
    localStorage.removeItem('token')
    window.dispatchEvent(new Event('auth:expired'))
  }

  return (
    <AuthContext.Provider
      value={{ user, loading, sessionError, login, logout }}
    >
      {children}
    </AuthContext.Provider>
  )
}