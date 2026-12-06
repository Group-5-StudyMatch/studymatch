import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  Box,
  Button,
  FormControl,
  IconButton,
  InputLabel,
  MenuItem,
  Paper,
  Select,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutlined'

import { useFetch } from '../hooks/useFetch'
import { useCurrentUser } from '../hooks/useCurrentUser'
import { useToast } from '../hooks/useToast'
import { getGoals, addGoal, deleteGoal } from '../api/goalApi'
import { getSkills } from '../api/onboardingApi'
import { getCompetencies } from '../api/competencyApi'
import ConfirmDialog from '../components/ui/ConfirmDialog'
import EmptyState from '../components/ui/EmptyState'
import ErrorState from '../components/ui/ErrorState'
import PageSkeleton from '../components/ui/PageSkeleton'

const TARGET_LEVELS = [
  { value: 1, label: 'Basic familiarity' },
  { value: 2, label: 'Some practical experience' },
  { value: 3, label: 'Extensive practical experience' },
]

const levelLabel = (value) =>
  TARGET_LEVELS.find((l) => l.value === value)?.label ?? 'No experience'

// competency scores go from 0 to 1; a self-assessment level n is stored as n / 3
function currentLevel(competencies, skillId) {
  const competency = competencies.find((c) => c.skillId === skillId)
  if (!competency || competency.score == null) return 'No data yet'
  const level = Math.round(competency.score * 3)
  return `${level} – ${levelLabel(level)}`
}

// turns backend errors into plain words
function goalErrorMessage(err) {
  const status = err.response?.status
  if (status === 400) return 'Please choose a skill and a target level between 1 and 3.'
  if (status === 404) return 'This student or skill no longer exists.'
  if (status === 409) return 'There is already a goal for this skill.'
  if (status === 403) return 'You are not allowed to change these goals.'
  return 'Something went wrong. Please try again.'
}

// works out which student to show: a student sees their own goals
export default function Goals() {
  const { id: routeId } = useParams()
  const { user } = useCurrentUser()
  const isStudent = user.role === 'STUDENT'
  const id = isStudent ? String(user.studentId) : routeId

  return <GoalsContent key={id} id={id} isStudent={isStudent} />
}

function GoalsContent({ id, isStudent }) {
  const toast = useToast()
  const goals = useFetch(() => getGoals(id), [id])
  const skills = useFetch(() => getSkills(id), [id])
  const competencies = useFetch(() => getCompetencies(id), [id])

  const [skillId, setSkillId] = useState('')
  const [targetLevel, setTargetLevel] = useState('')
  const [saving, setSaving] = useState(false)
  const [goalToDelete, setGoalToDelete] = useState(null)

  const backPath = isStudent ? '/me/profile' : `/students/${id}/profile`

  if (goals.loading || skills.loading || competencies.loading) {
    return <PageSkeleton label="Loading goals…" />
  }
  if (goals.error || skills.error || competencies.error) {
    return (
      <ErrorState
        message={goals.error || skills.error || competencies.error}
        onRetry={() => {
          goals.reload()
          skills.reload()
          competencies.reload()
        }}
      />
    )
  }
  if (!goals.data || !skills.data || !competencies.data) {
    return <PageSkeleton label="Loading goals…" />
  }

  // the form only offers skills that have no goal yet
  const usedSkillIds = new Set(goals.data.map((g) => g.skillId))
  const freeSkills = skills.data.filter((s) => !usedSkillIds.has(s.id))

  const handleAdd = (event) => {
    event.preventDefault()
    if (!skillId || !targetLevel || saving) return
    setSaving(true)
    addGoal(id, { skillId, targetLevel })
      .then(() => {
        toast.success('Goal added.')
        setSkillId('')
        setTargetLevel('')
        goals.reload()
      })
      .catch((err) => toast.error(goalErrorMessage(err)))
      .finally(() => setSaving(false))
  }

  const handleDelete = () => {
    const goal = goalToDelete
    setGoalToDelete(null)
    deleteGoal(id, goal.id)
      .then(() => {
        toast.success('Goal deleted.')
        goals.reload()
      })
      .catch((err) => toast.error(goalErrorMessage(err)))
  }

  return (
    <Stack spacing={3} sx={{ maxWidth: 900 }}>
      <Box>
        <Button component={Link} to={backPath} startIcon={<ArrowBackIcon />} sx={{ px: 0 }}>
          {isStudent ? 'Back to my profile' : 'Back to profile'}
        </Button>
        <Typography variant="h4" component="h1">
          {isStudent ? 'My goals' : 'Development goals'}
        </Typography>
      </Box>

      {goals.data.length === 0 ? (
        <EmptyState
          title="No goals set"
          message={isStudent ? 'Add a skill you want to improve.' : 'This student has no goals yet.'}
        />
      ) : (
        <Paper variant="outlined" sx={{ overflowX: 'auto' }}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Skill</TableCell>
                <TableCell>Target level</TableCell>
                <TableCell>Current level</TableCell>
                {isStudent && <TableCell align="right">Actions</TableCell>}
              </TableRow>
            </TableHead>
            <TableBody>
              {goals.data.map((goal) => (
                <TableRow key={goal.id}>
                  <TableCell>{goal.skillName}</TableCell>
                  <TableCell>
                    {goal.targetLevel} – {levelLabel(goal.targetLevel)}
                  </TableCell>
                  <TableCell>{currentLevel(competencies.data, goal.skillId)}</TableCell>
                  {isStudent && (
                    <TableCell align="right">
                      <IconButton
                        aria-label={`Delete goal for ${goal.skillName}`}
                        onClick={() => setGoalToDelete(goal)}
                      >
                        <DeleteOutlineIcon />
                      </IconButton>
                    </TableCell>
                  )}
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </Paper>
      )}

      {/* only the student can add goals; staff only read them */}
      {isStudent && freeSkills.length > 0 && (
        <Paper variant="outlined" component="form" onSubmit={handleAdd} sx={{ p: 2 }}>
          <Typography variant="h6" component="h2" sx={{ mb: 2 }}>
            Add goal
          </Typography>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
            <FormControl required sx={{ minWidth: 220 }}>
              <InputLabel id="goal-skill-label">Skill</InputLabel>
              <Select
                labelId="goal-skill-label"
                label="Skill"
                value={skillId}
                onChange={(e) => setSkillId(e.target.value)}
              >
                {freeSkills.map((s) => (
                  <MenuItem key={s.id} value={s.id}>
                    {s.name}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            <FormControl required sx={{ minWidth: 260 }}>
              <InputLabel id="goal-level-label">Target level</InputLabel>
              <Select
                labelId="goal-level-label"
                label="Target level"
                value={targetLevel}
                onChange={(e) => setTargetLevel(e.target.value)}
              >
                {TARGET_LEVELS.map((l) => (
                  <MenuItem key={l.value} value={l.value}>
                    {l.value} – {l.label}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>

            <Button type="submit" variant="contained" disabled={!skillId || !targetLevel || saving}>
              {saving ? 'Adding…' : 'Add goal'}
            </Button>
          </Stack>
        </Paper>
      )}

      <ConfirmDialog
        open={goalToDelete != null}
        title="Delete goal?"
        message={goalToDelete ? `The goal for ${goalToDelete.skillName} will be removed.` : ''}
        confirmLabel="Delete"
        onConfirm={handleDelete}
        onCancel={() => setGoalToDelete(null)}
      />
    </Stack>
  )
}