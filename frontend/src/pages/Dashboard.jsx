import { Link } from 'react-router-dom'
import {
  Box,
  Button,
  List,
  ListItemButton,
  ListItemText,
  Paper,
  Skeleton,
  Stack,
  Typography,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'

import { useFetch } from '../hooks/useFetch'
import { getStats } from '../api/statsApi'
import { getFormations } from '../api/formationApi'
import EmptyState from '../components/ui/EmptyState'
import ErrorState from '../components/ui/ErrorState'
import { formatDateTime, sortNewestFirst, strategyLabel } from '../utils/formationHistory'

// one number with its label
function StatCard({ label, value, hint }) {
  return (
    <Paper variant="outlined" sx={{ p: 2.5, borderRadius: '8px', flex: 1, minWidth: 180 }}>
      <Typography variant="body2" sx={{ color: 'text.secondary' }}>
        {label}
      </Typography>
      {value == null ? (
        <Skeleton width={60} height={48} />
      ) : (
        <Typography variant="h4" component="p" sx={{ fontWeight: 600 }}>
          {value}
        </Typography>
      )}
      {hint && (
        <Typography variant="caption" sx={{ color: 'text.secondary' }}>
          {hint}
        </Typography>
      )}
    </Paper>
  )
}

export default function Dashboard() {
  const stats = useFetch(getStats)
  const formations = useFetch(getFormations)

  if (stats.error || formations.error) {
    return (
      <ErrorState
        message={stats.error || formations.error}
        onRetry={() => {
          stats.reload()
          formations.reload()
        }}
      />
    )
  }

  const s = stats.loading ? null : stats.data
  // "ready" = has grades; "cold start" = only a self-assessment, no grades
  const cards = [
    { label: 'Students', value: s?.totalStudents },
    { label: 'Ready profiles', value: s?.studentsWithAcademicRecords, hint: 'With academic records' },
    {
      label: 'Cold-start students',
      value: s ? s.eligibleStudents - s.studentsWithAcademicRecords : undefined,
      hint: 'Self-assessment only',
    },
    { label: 'Formations', value: s?.totalFormations },
  ]

  const latest = formations.data ? sortNewestFirst(formations.data).slice(0, 3) : null

  return (
    <Stack spacing={3}>
      <Box sx={{ display: 'flex', justifyContent: 'flex-end' }}>
        <Button component={Link} to="/formations/new" variant="contained" startIcon={<AddIcon />}>
          New formation
        </Button>
      </Box>

      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
        {cards.map((card) => (
          <StatCard key={card.label} {...card} />
        ))}
      </Box>

      <Paper variant="outlined" sx={{ p: 2.5, borderRadius: '8px' }}>
        <Typography variant="h6" component="h2" sx={{ mb: 1 }}>
          Latest formations
        </Typography>

        {latest == null || formations.loading ? (
          <Stack spacing={1}>
            <Skeleton height={48} />
            <Skeleton height={48} />
            <Skeleton height={48} />
          </Stack>
        ) : latest.length === 0 ? (
          <EmptyState
            title="No formations yet"
            message="Create the first formation to see it here."
            action={
              <Button component={Link} to="/formations/new" variant="outlined">
                Create the first formation
              </Button>
            }
          />
        ) : (
          <List disablePadding component="div" aria-label="Latest formations">
            {latest.map((f) => (
              <ListItemButton key={f.id} component={Link} to={`/formations/${f.id}`} divider>
                <ListItemText
                  primary={f.name}
                  secondary={`${formatDateTime(f.createdAt)} · ${strategyLabel(f.strategy)} · ${f.selectedStudentCount} students`}
                />
              </ListItemButton>
            ))}
          </List>
        )}
      </Paper>
    </Stack>
  )
}