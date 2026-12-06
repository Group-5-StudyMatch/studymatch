import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CircularProgress,
  Stack,
  TextField,
  Typography
} from '@mui/material'

import { useCurrentUser } from '../hooks/useCurrentUser'

export default function Login() {

  const { user, login } = useCurrentUser()

  // the login page is outside the app shell, so it sets its own tab title
  useEffect(() => {
    document.title = 'Log in | StudyMatch'
  }, [])

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitting) return

    setError('')

    if (!email.trim() || !password) {
      setError('Enter your email and password.')
      return
    }

    setSubmitting(true)

    try {
      await login(email.trim(), password)
    } catch (err) {
      if (err.response?.status === 401) {
        setError('Invalid email or password.')
      } else {
        setError('Unable to sign in. Please try again.')
      }
    } finally {
      setSubmitting(false)
    }
  }

  // Redirect authenticated users.
  if (user) {
    const destination =
      user.role === 'STUDENT'
        ? '/me/activities'
        : '/'

    return <Navigate to={destination} replace />
  }

  return (
    <Box sx={{
      minHeight: '100vh',
      display: 'grid',
      placeItems: 'center',
      p: 2
    }}>

      <Card variant="outlined" sx={{
        width: '100%',
        maxWidth: 440
      }}>

        <CardContent sx={{ p: 4 }}>

          <Stack spacing={3}>

            <Box>
              <Typography
                variant="h5"
                color="primary.main"
                fontWeight={700}
              >
                StudyMatch
              </Typography>

              <Typography
                variant="h4"
                component="h1"
                sx={{ mt: 2 }}
              >
                Sign in
              </Typography>

              <Typography color="text.secondary">
                Access your StudyMatch account.
              </Typography>
            </Box>

            <Box
              component="form"
              onSubmit={handleSubmit}
              aria-busy={submitting}
              sx={{
                  p: 0,
                  border: 0,
                  bgcolor: 'transparent',
                  '& .MuiOutlinedInput-notchedOutline': {
                  backgroundColor: 'transparent'
                  }
              }}
            >

              <Stack spacing={2}>

                {error && (
                  <Alert severity="error">
                    {error}
                  </Alert>
                )}

                <TextField
                  label="Email"
                  name="email"
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  autoComplete="username"
                  required
                  fullWidth
                  disabled={submitting}
                />

                <TextField
                  label="Password"
                  name="password"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                  required
                  fullWidth
                  disabled={submitting}
                />

                <Button
                  type="submit"
                  variant="contained"
                  fullWidth
                  disabled={submitting}
                >
                  {submitting
                    ? <CircularProgress size={24} color="inherit" />
                    : 'Sign in'
                  }
                </Button>

              </Stack>
            </Box>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  )
}