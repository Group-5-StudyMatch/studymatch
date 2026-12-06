import { Link, useSearchParams } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Chip,
  MenuItem,
  Paper,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from '@mui/material'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'

import { useFetch } from '../hooks/useFetch'
import { getFormation, getFormations } from '../api/formationApi'
import { getStudents } from '../api/studentApi'
import EmptyState from '../components/ui/EmptyState'
import ErrorState from '../components/ui/ErrorState'
import PageSkeleton from '../components/ui/PageSkeleton'
import { formatScore } from '../utils/formationResults'
import { formatDateTime, sortNewestFirst, strategyLabel } from '../utils/formationHistory'
import { compareComposition, compareStudentSets, comparisonPermissions, summarizeFormation } from '../utils/formationCompare'

// Compares two saved formations side by side. It only reads data:
// nothing is generated, adjusted or saved here.
export default function FormationCompare() {
  const [params, setParams] = useSearchParams()
  const firstId = params.get('a') ?? ''
  const secondId = params.get('b') ?? ''
  const formations = useFetch(getFormations)

  // the choice is kept in the URL, so the comparison survives a refresh
  const choose = (key, value) => {
    const next = new URLSearchParams(params)
    if (value) next.set(key, value)
    else next.delete(key)
    setParams(next, { replace: true })
  }

  const header = (
    <Box>
      <Button component={Link} to="/formations" startIcon={<ArrowBackIcon />} sx={{ px: 0 }}>
        Back to formations
      </Button>
      <Typography variant="body2" color="text.secondary">
        Choose two generated formations to compare their scores, weak competencies and groups.
      </Typography>
    </Box>
  )

  if (formations.error) {
    return (
      <Stack spacing={2}>
        {header}
        <ErrorState message={`Could not load the formations. ${formations.error}`} onRetry={formations.reload} />
      </Stack>
    )
  }
  if (formations.loading || formations.data === null) {
    return <PageSkeleton label="Loading formations" />
  }

  const generated = sortNewestFirst(formations.data.filter((f) => f.generated))
  if (generated.length < 2) {
    return (
      <Stack spacing={2}>
        {header}
        <EmptyState
          title="Not enough formations"
          message="At least two generated formations are needed for a comparison."
          action={
            <Button component={Link} to="/formations/new" variant="contained">
              New formation
            </Button>
          }
        />
      </Stack>
    )
  }

  const sameChosen = firstId && firstId === secondId
  const option = (f, disabled) => (
    <MenuItem key={f.id} value={String(f.id)} disabled={disabled}>
      {f.name} · {strategyLabel(f.strategy)} · {formatDateTime(f.createdAt)}
    </MenuItem>
  )

  return (
    <Stack spacing={2.5} sx={{ maxWidth: 1120, mx: 'auto', minWidth: 0 }}>
      {header}

      <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
        <TextField select fullWidth label="First formation" value={firstId} onChange={(e) => choose('a', e.target.value)}>
          {generated.map((f) => option(f, String(f.id) === secondId))}
        </TextField>
        <TextField select fullWidth label="Second formation" value={secondId} onChange={(e) => choose('b', e.target.value)}>
          {generated.map((f) => option(f, String(f.id) === firstId))}
        </TextField>
      </Stack>

      {sameChosen && <Alert severity="warning">Choose two different formations.</Alert>}
      {firstId && secondId && !sameChosen ? (
        <Comparison key={`${firstId}-${secondId}`} firstId={firstId} secondId={secondId} />
      ) : (
        !sameChosen && <Alert severity="info">Select two formations to see the comparison.</Alert>
      )}
    </Stack>
  )
}

function Comparison({ firstId, secondId }) {
  const first = useFetch(() => getFormation(firstId), [firstId])
  const second = useFetch(() => getFormation(secondId), [secondId])
  const students = useFetch(getStudents)

  const error = first.error || second.error || students.error
  if (error) {
    return (
      <ErrorState
        message={`Could not load the formations. ${error}`}
        onRetry={() => {
          first.reload()
          second.reload()
          students.reload()
        }}
      />
    )
  }
  if (!first.data || !second.data || !Array.isArray(students.data)) {
    return <PageSkeleton label="Loading the comparison" />
  }

  const name = (id) => students.data.find((s) => String(s.id) === String(id))?.name ?? 'Student record unavailable'
  const a = summarizeFormation(first.data)
  const b = summarizeFormation(second.data)
  const sets = compareStudentSets(first.data, second.data)
  const composition = compareComposition(first.data, second.data)
  const delta = (x, y) => (x === null || y === null ? '—' : `${y > x ? '+' : ''}${Number(((y - x) * 100).toFixed(1))} points`)

  const permissions = comparisonPermissions(first.data, second.data)
  const objectives = { COMPLEMENTARY: 'coverage', SIMILAR: 'similarity' }
  const objectiveLabel = (f) => `${formatScore(f.overallScore)} (${objectives[f.strategy] ?? 'unknown objective'})`
  const rows = [
    ['Matching strategy', strategyLabel(a.strategy), strategyLabel(b.strategy)],
    ['Created', formatDateTime(a.createdAt), formatDateTime(b.createdAt)],
    ['Selected students', a.studentCount, b.studentCount],
    ['Excluded students', a.excludedCount, b.excludedCount],
    ['Groups', a.groupCount, b.groupCount],
    ['Overall matching score', objectiveLabel(a), objectiveLabel(b), permissions.objective ? delta(a.overallScore, b.overallScore) : 'Not comparable'],
    ['Average competency coverage', formatScore(a.meanCoverage), formatScore(b.meanCoverage), permissions.coverage ? delta(a.meanCoverage, b.meanCoverage) : 'Not comparable'],
    ['Groups with a weak competency', a.weakEvidenceComplete ? `${a.groupsWithWeakSpots} of ${a.groupCount}` : 'Unavailable', b.weakEvidenceComplete ? `${b.groupsWithWeakSpots} of ${b.groupCount}` : 'Unavailable'],
  ]

  return (
    <Stack spacing={2.5}>
      {!sets.same && (
        <Alert severity="warning">
          The formations do not contain the same students
          {sets.onlyInFirst.length > 0 && ` (${sets.onlyInFirst.length} only in "${a.name}"`}
          {sets.onlyInFirst.length > 0 && sets.onlyInSecond.length > 0 && ', '}
          {sets.onlyInSecond.length > 0 && `${sets.onlyInFirst.length ? '' : ' ('}${sets.onlyInSecond.length} only in "${b.name}"`}
          ). Scores are not fully comparable.
        </Alert>
      )}

      {a.strategy !== b.strategy && <Alert severity="info">Complementary scores measure coverage; Similar scores measure similarity. These objectives cannot be directly compared.</Alert>}
      {sets.same && !permissions.coverage && <Alert severity="warning">The assigned student sets differ or are empty. Score differences are not shown.</Alert>}
      <Paper variant="outlined" sx={{ overflowX: 'auto' }}>
        <Table aria-label="Formation comparison">
          <TableHead>
            <TableRow>
              <TableCell />
              <TableCell sx={{ fontWeight: 600 }}>{a.name}</TableCell>
              <TableCell sx={{ fontWeight: 600 }}>{b.name}</TableCell>
              <TableCell sx={{ fontWeight: 600 }}>Difference</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {rows.map(([label, x, y, d]) => (
              <TableRow key={label}>
                <TableCell component="th" scope="row">{label}</TableCell>
                <TableCell>{x}</TableCell>
                <TableCell>{y}</TableCell>
                <TableCell>{d ?? ''}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Paper>

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2 }}>
        {[a, b].map((f) => (
          <Paper key={f.id} variant="outlined" component="section" sx={{ p: 2.5 }} aria-label={`Weak competencies in ${f.name}`}>
            <Typography variant="h6" component="h2">Weak competencies: {f.name}</Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
              A competency is weak in a group when no member reaches the matching threshold.
            </Typography>
            {!f.weakEvidenceComplete && <Alert severity="info" sx={{ mb: 1 }}>Some group explanations are unavailable; weak competency results may be incomplete.</Alert>}
            {f.weakCompetencies.length === 0 ? (
              <Typography variant="body2">{f.weakEvidenceComplete ? 'No weak competencies in any group.' : 'No weak competencies reported in the available explanations.'}</Typography>
            ) : (
              <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                {f.weakCompetencies.map((w) => (
                  <Chip key={w.name} color="warning" variant="outlined" label={`${w.name}: ${w.groupCount} of ${f.groupCount} groups`} />
                ))}
              </Box>
            )}
          </Paper>
        ))}
      </Box>

      <Paper variant="outlined" component="section" sx={{ p: 2.5 }} aria-labelledby="composition-heading">
        <Typography id="composition-heading" variant="h6" component="h2">Group composition</Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
          {composition.compared === 0
            ? 'No student is grouped in both formations.'
            : `${composition.changed} of ${composition.compared} students have different teammates in the two formations.`}
        </Typography>
        {composition.compared > 0 && (
          <Box sx={{ overflowX: 'auto' }}>
            <Table size="small" aria-label="Group of each student in both formations">
              <TableHead>
                <TableRow>
                  <TableCell>Student</TableCell>
                  <TableCell>Group in {a.name}</TableCell>
                  <TableCell>Group in {b.name}</TableCell>
                  <TableCell>Teammates</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {composition.rows.map((row) => (
                  <TableRow key={row.studentId}>
                    <TableCell>{name(row.studentId)}</TableCell>
                    <TableCell>{row.groupInFirst}</TableCell>
                    <TableCell>{row.groupInSecond}</TableCell>
                    <TableCell>
                      {row.changed ? (
                        <Chip size="small" color="warning" label={row.keptTeammates.length ? `Changed (kept ${row.keptTeammates.length})` : 'All new'} />
                      ) : (
                        <Chip size="small" variant="outlined" label="Same" />
                      )}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Box>
        )}
      </Paper>
    </Stack>
  )
}
