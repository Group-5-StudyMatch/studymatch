import { Link, useNavigate, useParams } from 'react-router-dom'
import { Box, Button, Stack } from '@mui/material'

import { useFetch } from '../hooks/useFetch'
import { getFormation } from '../api/formationApi'
import { getStudents } from '../api/studentApi'
import ErrorState from '../components/ui/ErrorState'
import PageSkeleton from '../components/ui/PageSkeleton'
import GroupAdjustment from '../components/GroupAdjustment'
import { buildParticipants, savedFormationToResult } from '../utils/formationHistory'
import FormationResults from './FormationResults'

// Shows a saved formation. The groups are read from the database,
// the matching algorithm is not run again.
export default function FormationDetail() {
  const { id } = useParams()

  return <FormationDetailContent key={id} id={id} />
}

function FormationDetailContent({ id }) {
  const navigate = useNavigate()
  const formation = useFetch(() => getFormation(id), [id])
  const students = useFetch(getStudents)

  const error = formation.error || students.error
  const ready = formation.data && Array.isArray(students.data)

  if (error) {
    return (
      <Stack spacing={2} sx={{ maxWidth: 1120, mx: 'auto' }}>
        <ErrorState
          message={`Could not load this formation. ${error}`}
          onRetry={() => {
            formation.reload()
            students.reload()
          }}
        />
        <Button component={Link} to="/formations" variant="outlined" sx={{ alignSelf: 'flex-start' }}>
          Back to formations
        </Button>
      </Stack>
    )
  }

  if (!ready) {
    return <PageSkeleton label="Loading formation" />
  }

  const studentName = (studentId) =>
    students.data.find((s) => String(s.id) === String(studentId))?.name ?? `Student ${studentId}`

  return (
    <Stack spacing={2.5} sx={{ minWidth: 0 }}>
      <FormationResults
        result={savedFormationToResult(formation.data)}
        participants={buildParticipants(formation.data, students.data)}
        onNewFormation={() => navigate('/formations/new')}
        saved
      />
      {/* manual move and swap; the formation is loaded again after each change */}
      <Box sx={{ maxWidth: 1120, mx: 'auto', width: '100%' }}>
        <GroupAdjustment
          formation={formation.data}
          studentName={studentName}
          onChanged={formation.reload}
        />
      </Box>
    </Stack>
  )
}