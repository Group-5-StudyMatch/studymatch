import { Navigate, Outlet } from 'react-router-dom'
import { Alert, Box, Button, CircularProgress } from '@mui/material'
import { useCurrentUser } from '../hooks/useCurrentUser'
import { useFetch } from '../hooks/useFetch'
import { getCompetencies } from '../api/competencyApi'

// Sends a student without competency data to the onboarding wizard.
// Students who already have data see the requested page.
export default function RequireOnboarding() {
  const { user } = useCurrentUser()
  const studentId = user.studentId

  const competencies = useFetch(() => getCompetencies(studentId), [studentId])

  // still loading
  if (competencies.loading || (!competencies.data && !competencies.error)) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
        <CircularProgress />
      </Box>
    )
  }

  // the request failed
  if (competencies.error) {
    return (
      <Alert
        severity="error"
        action={<Button onClick={competencies.reload}>Retry</Button>}
      >
        {competencies.error}
      </Alert>
    )
  }

  // a skill with a score means the student already has data
  const hasData = competencies.data.some((c) => c.score != null)

  if (!hasData) {
    return <Navigate to="/me/onboarding" replace />
  }

  return <Outlet />
}