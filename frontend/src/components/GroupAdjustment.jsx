import { useState } from 'react'
import {
  Alert,
  Box,
  Button,
  MenuItem,
  Paper,
  Stack,
  Tab,
  Tabs,
  TextField,
  Typography,
} from '@mui/material'

import { moveStudent, swapStudents } from '../api/formationApi'
import ConfirmDialog from './ui/ConfirmDialog'
import { useToast } from '../hooks/useToast'

// the backend keeps every group between these sizes
const MIN_GROUP_SIZE = 4
const MAX_GROUP_SIZE = 5

const groupLabel = (group) => `Group ${String(group.number).padStart(2, '0')} (${group.studentIds.length} students)`

// turns backend errors into plain words
function adjustmentError(err) {
  const message = err.response?.data?.message
  if (err.response?.status === 409) return message || 'This change would make a group too small or too large.'
  if (err.response?.status === 400) return message || 'This change is not valid.'
  if (err.response?.status === 404) return message || 'The formation, group or student no longer exists.'
  return 'Something went wrong. The groups were not changed.'
}

// Lets a teacher move one student to another group, or swap two students
// between groups. The groups come from the saved formation; after a change
// the formation is loaded again so scores and explanations are up to date.
export default function GroupAdjustment({ formation, studentName, onChanged }) {
  const toast = useToast()
  const groups = [...(formation.groups ?? [])].sort((a, b) => a.number - b.number)

  const [mode, setMode] = useState('move')
  const [studentId, setStudentId] = useState('')
  const [targetGroupId, setTargetGroupId] = useState('')
  const [secondStudentId, setSecondStudentId] = useState('')
  const [confirmOpen, setConfirmOpen] = useState(false)
  const [busy, setBusy] = useState(false)

  if (groups.length < 2) return null

  const groupOf = (id) => groups.find((g) => g.studentIds.some((s) => String(s) === String(id)))
  const sourceGroup = studentId ? groupOf(studentId) : null
  const allStudents = groups.flatMap((g) => g.studentIds.map((id) => ({ id, group: g })))

  // a move is only offered when both groups stay between 4 and 5 students
  const sourceTooSmall = sourceGroup && sourceGroup.studentIds.length - 1 < MIN_GROUP_SIZE
  const targetOptions = groups.filter(
    (g) => sourceGroup && g.id !== sourceGroup.id && g.studentIds.length + 1 <= MAX_GROUP_SIZE,
  )
  // a swap partner must be in a different group
  const swapOptions = allStudents.filter((s) => sourceGroup && s.group.id !== sourceGroup.id)

  const reset = () => {
    setStudentId('')
    setTargetGroupId('')
    setSecondStudentId('')
  }

  const canApply = mode === 'move' ? Boolean(studentId && targetGroupId) : Boolean(studentId && secondStudentId)

  const summary = () => {
    if (mode === 'move') {
      const target = groups.find((g) => g.id === targetGroupId)
      return target ? `Move ${studentName(studentId)} from Group ${sourceGroup.number} to Group ${target.number}?` : ''
    }
    const other = groupOf(secondStudentId)
    return other
      ? `Swap ${studentName(studentId)} (Group ${sourceGroup.number}) with ${studentName(secondStudentId)} (Group ${other.number})?`
      : ''
  }

  const apply = () => {
    setConfirmOpen(false)
    setBusy(true)
    const request =
      mode === 'move'
        ? moveStudent(formation.id, { studentId, fromGroupId: sourceGroup.id, toGroupId: targetGroupId })
        : swapStudents(formation.id, { firstStudentId: studentId, secondStudentId })

    request
      .then(() => {
        toast.success(mode === 'move' ? 'Student moved.' : 'Students swapped.')
        reset()
        onChanged()
      })
      // nothing changed on the server, so the current groups stay as they are
      .catch((err) => toast.error(adjustmentError(err)))
      .finally(() => setBusy(false))
  }

  return (
    <Paper variant="outlined" component="section" aria-labelledby="adjust-heading" sx={{ p: { xs: 2, sm: 3 }, borderRadius: '8px' }}>
      <Stack spacing={2}>
        <Box>
          <Typography id="adjust-heading" variant="h6" component="h3">
            Adjust groups
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Every group must keep between {MIN_GROUP_SIZE} and {MAX_GROUP_SIZE} students. Scores and explanations are updated after each change.
          </Typography>
        </Box>

        <Tabs
          value={mode}
          onChange={(e, value) => {
            setMode(value)
            reset()
          }}
          aria-label="Adjustment type"
        >
          <Tab label="Move a student" value="move" disabled={busy} />
          <Tab label="Swap two students" value="swap" disabled={busy} />
        </Tabs>

        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
          <TextField
            select
            label="Student"
            value={studentId}
            onChange={(e) => {
              setStudentId(e.target.value)
              setTargetGroupId('')
              setSecondStudentId('')
            }}
            disabled={busy}
            sx={{ minWidth: 260 }}
          >
            {allStudents.map((s) => (
              <MenuItem key={s.id} value={s.id}>
                {studentName(s.id)} · Group {s.group.number}
              </MenuItem>
            ))}
          </TextField>

          {mode === 'move' ? (
            <TextField
              select
              label="Move to"
              value={targetGroupId}
              onChange={(e) => setTargetGroupId(e.target.value)}
              disabled={busy || !studentId || sourceTooSmall || targetOptions.length === 0}
              sx={{ minWidth: 260 }}
            >
              {targetOptions.map((g) => (
                <MenuItem key={g.id} value={g.id}>
                  {groupLabel(g)}
                </MenuItem>
              ))}
            </TextField>
          ) : (
            <TextField
              select
              label="Swap with"
              value={secondStudentId}
              onChange={(e) => setSecondStudentId(e.target.value)}
              disabled={busy || !studentId}
              sx={{ minWidth: 260 }}
            >
              {swapOptions.map((s) => (
                <MenuItem key={s.id} value={s.id}>
                  {studentName(s.id)} · Group {s.group.number}
                </MenuItem>
              ))}
            </TextField>
          )}

          <Button
            variant="contained"
            onClick={() => setConfirmOpen(true)}
            disabled={busy || !canApply}
            sx={{ alignSelf: { md: 'center' } }}
          >
            {busy ? 'Applying…' : 'Apply'}
          </Button>
        </Stack>

        {mode === 'move' && sourceTooSmall && (
          <Alert severity="info">
            Group {sourceGroup.number} already has only {MIN_GROUP_SIZE} students, so nobody can leave it. Try a swap instead.
          </Alert>
        )}
        {mode === 'move' && sourceGroup && !sourceTooSmall && targetOptions.length === 0 && (
          <Alert severity="info">Every other group already has {MAX_GROUP_SIZE} students. Try a swap instead.</Alert>
        )}
      </Stack>

      <ConfirmDialog
        open={confirmOpen}
        title={mode === 'move' ? 'Move student?' : 'Swap students?'}
        message={summary()}
        confirmLabel={mode === 'move' ? 'Move' : 'Swap'}
        onConfirm={apply}
        onCancel={() => setConfirmOpen(false)}
      />
    </Paper>
  )
}