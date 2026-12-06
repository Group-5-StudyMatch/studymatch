import { Link } from 'react-router-dom'
import { Box, Button, Stack } from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import { useFetch } from '../hooks/useFetch'
import { getStudents } from '../api/studentApi'
import DataTable from '../components/ui/DataTable'
import ErrorState from '../components/ui/ErrorState'
import { useCurrentUser } from '../hooks/useCurrentUser'

export default function StudentList() {
  const { data, loading, error, reload } = useFetch(getStudents)

  const { user } = useCurrentUser()
  const isAdmin = user.role === 'ADMIN'

  // columns of the students table
  const columns = [
    { field: 'institutionalNumber', header: 'Number' },
    { field: 'name', header: 'Name' },
    { field: 'email', header: 'Email' },
    { field: 'courseName', header: 'Course', render: (s) => s.courseName || 'Not enrolled' },
    {
      field: 'actions',
      header: 'Actions',
      render: (s) => (
        <Stack direction="row" spacing={0.5}>
          {isAdmin && (
            <Button component={Link} to={`/students/${s.id}/edit`} size="small">
              Edit
            </Button>
          )}
          <Button component={Link} to={`/students/${s.id}/history`} size="small">
            History
          </Button>
          <Button component={Link} to={`/students/${s.id}/profile`} size="small">
            Profile
          </Button>
        </Stack>
      ),
    },
  ]

  // the page title comes from the app shell, so there is no <h1> here
  return (
    <Stack spacing={2}>
      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1, justifyContent: 'space-between', alignItems: 'center' }}>
        <Button component={Link} to="/academic-skills" sx={{ px: 0 }}>
          Course competencies and subject weights
        </Button>
        {isAdmin && (
          <Button component={Link} to="/students/new" variant="contained" startIcon={<AddIcon />}>
            New student
          </Button>
        )}
      </Box>

      {error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : (
        <DataTable
          columns={columns}
          rows={data ?? []}
          loading={loading || data === null}
          emptyMessage="No students yet."
          search
          searchLabel="Search by name or institutional number"
          searchFields={['name', 'institutionalNumber']}
          ariaLabel="Students"
        />
      )}
    </Stack>
  )
}