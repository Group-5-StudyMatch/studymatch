import { Link, useNavigate, useParams } from 'react-router-dom'
import { useState } from 'react'
import { Alert, Box, Button, Chip, MenuItem, Paper, Stack, TextField, Typography } from '@mui/material'

import { useFetch } from '../hooks/useFetch'
import { getFormation, linkActivityUnit, setActivityCompleted } from '../api/formationApi'
import { getCourseUnits } from '../api/academicApi'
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
  const units = useFetch(getCourseUnits)
  const [unitId, setUnitId] = useState('')
  const [busy, setBusy] = useState(false)
  const [activityError, setActivityError] = useState(null)

  async function updateActivity(action) {
    if (busy) return
    setBusy(true); setActivityError(null)
    try { await action(); formation.reload() }
    catch (e) { setActivityError(e.response?.data?.message || e.message) }
    finally { setBusy(false) }
  }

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

  const project = formation.data
  const studentName = (studentId) =>
    students.data.find(s => String(s.id) === String(studentId))?.name ?? `Student ${studentId}`
  const selectedStudents = students.data.filter(s => (project.selectedStudentIds || []).includes(s.id))
  const courseIds = new Set(selectedStudents.map(s => s.courseId))
  const possibleUnits = (units.data || []).filter(u => courseIds.size === 1 && courseIds.has(u.course?.id))
  return (
    <Stack spacing={2.5} sx={{ minWidth: 0 }}>
      <Paper variant="outlined" sx={{ p: 2.5 }}>
        <Stack spacing={1.5}>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1} sx={{ alignItems: { sm: 'center' }, justifyContent: 'space-between' }}>
            <Typography fontWeight={600}>{project.courseUnitName || 'Unclassified project'}</Typography>
            <Chip size="small" label={project.completedAt ? 'Completed' : project.generated ? 'Active' : 'Draft'} color={project.completedAt ? 'default' : project.generated ? 'success' : 'warning'} />
          </Stack>
          {!project.courseUnitId && !project.completedAt && <>
            <Typography variant="body2" color="text.secondary">Link this existing project to a curricular unit. The selected students must belong to its degree.</Typography>
            {units.error && <Alert severity="error" action={<Button onClick={units.reload}>Retry</Button>}>{units.error}</Alert>}
            {possibleUnits.length > 0 && <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1}>
              <TextField select size="small" label="Curricular unit" value={unitId} onChange={e => setUnitId(e.target.value)} fullWidth>
                {possibleUnits.map(u => <MenuItem key={u.id} value={String(u.id)}>{u.name}</MenuItem>)}
              </TextField>
              <Button variant="outlined" disabled={busy || formation.loading || !unitId} onClick={() => { void updateActivity(() => linkActivityUnit(id, Number(unitId))) }}>Link unit</Button>
            </Stack>}
            {!units.loading && !units.error && possibleUnits.length === 0 && <Typography variant="caption">No compatible assigned units.</Typography>}
          </>}
          {project.generated && <Button sx={{ alignSelf: 'flex-start' }} variant="outlined" disabled={busy || formation.loading} onClick={() => { void updateActivity(() => setActivityCompleted(id, !project.completedAt)) }}>{project.completedAt ? 'Reopen project' : 'Mark completed'}</Button>}
          {activityError && <Alert severity="error">{activityError}</Alert>}
        </Stack>
      </Paper>
      <FormationResults
        result={savedFormationToResult(project)}
        participants={buildParticipants(project, students.data)}
        onNewFormation={() => navigate('/formations/new')}
        saved
      />
      {/* Completed projects are read-only; reopening restores G11 controls. */}
      {project.generated && !project.completedAt && !busy && !formation.loading && (
        <Box sx={{ maxWidth: 1120, mx: 'auto', width: '100%' }}>
          <GroupAdjustment
            formation={project}
            studentName={studentName}
            onChanged={formation.reload}
          />
        </Box>
      )}
    </Stack>
  )
}