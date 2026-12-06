import { Link } from 'react-router-dom'
import { Alert, Box, Button, Chip, Paper, Skeleton, Stack, Typography } from '@mui/material'
import FlagOutlinedIcon from '@mui/icons-material/FlagOutlined'

import { useFetch } from '../hooks/useFetch'
import { getGoals } from '../api/goalApi'

// the development goals of a student, shown as chips on the profile page
export default function ProfileGoals({ studentId, goalsPath }) {
  const goals = useFetch(() => getGoals(studentId), [studentId])

  return (
    <Paper variant="outlined" sx={{ p: 3, borderRadius: '8px' }}>
      <Stack
        direction="row"
        sx={{ justifyContent: 'space-between', alignItems: 'center', mb: 1.5 }}
      >
        <Typography variant="h6" component="h2">
          Development goals
        </Typography>
        <Button component={Link} to={goalsPath} size="small" startIcon={<FlagOutlinedIcon />}>
          View goals
        </Button>
      </Stack>

      {goals.error ? (
        <Alert
          severity="error"
          action={
            <Button color="inherit" onClick={goals.reload}>
              Retry
            </Button>
          }
        >
          Could not load goals. {goals.error}
        </Alert>
      ) : goals.loading || !goals.data ? (
        <Skeleton height={32} width="50%" />
      ) : goals.data.length === 0 ? (
        <Typography variant="body2" sx={{ color: 'text.secondary' }}>
          No goals set
        </Typography>
      ) : (
        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
          {goals.data.map((goal) => (
            <Chip key={goal.id} label={`${goal.skillName} → level ${goal.targetLevel}`} />
          ))}
        </Box>
      )}
    </Paper>
  )
}