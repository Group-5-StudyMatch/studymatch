import { Link } from 'react-router-dom'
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
        <>
          {isAdmin && (
            <>
              <Link to={`/students/${s.id}/edit`}>edit</Link>
              {' | '}
            </>
          )}

          <Link to={`/students/${s.id}/history`}>history</Link>
          {' | '}
          <Link to={`/students/${s.id}/profile`}>profile</Link>
        </>
      ),
    },
  ]

  return (
    <>
      <h1>Students</h1>
      <p><Link to="/academic-skills">Course competencies and subject weights</Link></p>
      {isAdmin && (
        <p><Link to="/students/new">+ New student</Link></p>
      )}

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
    </>
  )
}