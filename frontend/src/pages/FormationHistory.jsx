import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Box, Button, MenuItem, Stack, TextField, Typography } from '@mui/material'
import AddIcon from '@mui/icons-material/Add'

import { useFetch } from '../hooks/useFetch'
import { getFormations } from '../api/formationApi'
import DataTable from '../components/ui/DataTable'
import EmptyState from '../components/ui/EmptyState'
import ErrorState from '../components/ui/ErrorState'
import PageSkeleton from '../components/ui/PageSkeleton'
import StatusChip from '../components/ui/StatusChip'
import {
  STRATEGY_OPTIONS,
  filterByStrategy,
  formatDateTime,
  sortNewestFirst,
  strategyLabel,
} from '../utils/formationHistory'

// columns of the formations table
const columns = [
  {
    field: 'name',
    header: 'Name',
    render: (row) => (
      <Button
        component={Link}
        to={`/formations/${row.id}`}
        size="small"
        sx={{ px: 0, textTransform: 'none', fontWeight: 600, textAlign: 'left' }}
      >
        {row.name}
      </Button>
    ),
  },
  { field: 'courseUnitName', header: 'Curricular unit', render: (row) => row.courseUnitName || 'Unclassified' },
  { field: 'activityStatus', header: 'Activity', render: (row) => row.completedAt ? 'Completed' : row.generated ? 'Active' : 'Draft' },
  {
    field: 'createdAt',
    header: 'Created',
    render: (row) => formatDateTime(row.createdAt),
  },
  {
    field: 'strategy',
    header: 'Strategy',
    render: (row) => (
      <StatusChip
        variant={row.strategy === 'COMPLEMENTARY' ? 'coldStart' : 'academic'}
        label={strategyLabel(row.strategy)}
      />
    ),
  },
  {
    field: 'creator',
    header: 'Created by',
    render: (row) => row.createdByName ?? 'Unknown',
  },
  {
    field: 'students',
    header: 'Students',
    render: (row) => (
      <>
        <Typography variant="body2">{row.selectedStudentCount}</Typography>
        {row.excludedStudentCount > 0 && (
          <Typography variant="caption" color="text.secondary">
            {row.excludedStudentCount} excluded
          </Typography>
        )}
      </>
    ),
  },
  {
    field: 'groups',
    header: 'Groups',
    render: (row) =>
      row.generated ? (
        row.groupCount
      ) : (
        <StatusChip variant="warning" label="Not generated" />
      ),
  },
  {
    field: 'actions',
    header: 'Results',
    render: (row) => (
      <Button
        component={Link}
        to={`/formations/${row.id}`}
        size="small"
        variant="outlined"
        aria-label={`View results of ${row.name}`}
      >
        View results
      </Button>
    ),
  },
]

export default function FormationHistory() {
  const { data, error, loading, reload } = useFetch(getFormations)
  const [strategy, setStrategy] = useState('ALL')

  // the most recent formation comes first
  const formations = useMemo(
    () => (Array.isArray(data) ? sortNewestFirst(data) : []),
    [data],
  )
  const visible = filterByStrategy(formations, strategy)

  const newFormationButton = (
    <Button component={Link} to="/formations/new" variant="contained" startIcon={<AddIcon />}>
      New formation
    </Button>
  )

  let content
  if (error) {
    content = <ErrorState message={`Could not load the formations. ${error}`} onRetry={reload} />
  } else if (loading || data === null) {
    content = <PageSkeleton label="Loading formations" />
  } else if (!Array.isArray(data) || formations.length === 0) {
    content = (
      <EmptyState
        title="No formations yet"
        message="Create the first formation to group your students."
        action={newFormationButton}
      />
    )
  } else {
    content = (
      <>
        <TextField
          select
          size="small"
          label="Matching strategy"
          value={strategy}
          onChange={(event) => setStrategy(event.target.value)}
          sx={{ maxWidth: { sm: 260 } }}
        >
          {STRATEGY_OPTIONS.map((option) => (
            <MenuItem key={option.value} value={option.value}>
              {option.label}
            </MenuItem>
          ))}
        </TextField>

        {visible.length === 0 ? (
          <EmptyState message="No formations use this matching strategy." />
        ) : (
          <DataTable
            columns={columns}
            rows={visible}
            search
            searchLabel="Search by name"
            searchFields={['name']}
            ariaLabel="Saved formations"
          />
        )}
      </>
    )
  }

  return (
    <Stack spacing={2.5} sx={{ maxWidth: 1120, mx: 'auto', minWidth: 0 }}>
      <Stack
        direction={{ xs: 'column', sm: 'row' }}
        spacing={2}
        sx={{ justifyContent: 'space-between', alignItems: { sm: 'flex-start' } }}
      >
        <Box>
          <Typography variant="overline" color="primary.dark" sx={{ letterSpacing: '0.1em' }}>
            Academic collaboration / Formations
          </Typography>
          <Typography variant="h4" component="h2" sx={{ mt: 0.5 }}>
            Formation history
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
            Review the formations saved so far. Opening one shows its saved groups; the
            matching is not run again.
          </Typography>
        </Box>
        <Stack direction="row" spacing={1} sx={{ flexShrink: 0 }}>
          <Button component={Link} to="/formations/compare" variant="outlined">
            Compare formations
          </Button>
          {newFormationButton}
        </Stack>
      </Stack>

      {content}
    </Stack>
  )
}