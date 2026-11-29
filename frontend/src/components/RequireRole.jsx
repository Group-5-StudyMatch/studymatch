import { Navigate, Outlet, useParams } from 'react-router-dom'
import { useCurrentUser } from '../hooks/useCurrentUser'

export default function RequireRole({
  roles,
  ownStudent = false,
  children
}) {
  const { user } = useCurrentUser()
  const { id } = useParams()

  if (!user) {
    return <Navigate to="/login" replace />
  }

  if (!roles.includes(user.role)) {
    return <Navigate to="/403" replace />
  }

  if (user.role === 'STUDENT') {
    if (user.studentId == null) {
      return <Navigate to="/403" replace />
    }

    if (ownStudent && String(user.studentId) !== id) {
      return <Navigate to="/403" replace />
    }
  }

  return children ?? <Outlet />
}