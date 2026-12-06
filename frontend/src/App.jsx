import {Navigate, Route, Routes} from "react-router-dom";
import Login from './pages/Login'
import { useCurrentUser } from './hooks/useCurrentUser'
import {
  Alert,
  Box,
  Button,
  CircularProgress,
  Stack
} from '@mui/material'

// importing the different pages of the app to be used in the routing
import Layout from './components/Layout'
import StudentList from './pages/StudentList'
import StudentForm from './pages/StudentForm'
import AcademicHistory from './pages/AcademicHistory'
import StudentProfile from './pages/StudentProfile'
import Onboarding from './pages/Onboarding'
import Portfolio from './pages/Portfolio'
import Goals from './pages/Goals'
import UserManagement from './pages/UserManagement'
import Dashboard from './pages/Dashboard'
import StudentWorkspace from './pages/StudentWorkspace'
import NotFound from './pages/NotFound'
import RequireRole from './components/RequireRole'
import RequireOnboarding from './components/RequireOnboarding'
import Forbidden from './pages/Forbidden'
import FormationHistory from './pages/FormationHistory'
import FormationDetail from './pages/FormationDetail'
import FormationCompare from './pages/FormationCompare'
import FormationWizard from './pages/FormationWizard'
import AcademicManagement from './pages/AcademicManagement'
import CourseSkillManagement from './pages/CourseSkillManagement'


// the main app component 
export default function App() {
  const { user, loading, sessionError, logout } = useCurrentUser()

if (loading) {
  return (
    <Box sx={{
      minHeight: '100vh',
      display: 'grid',
      placeItems: 'center'
    }}>
      <CircularProgress aria-label="Restoring session" />
    </Box>
  )
}

if (sessionError) {
  return (
    <Box sx={{
      minHeight: '100vh',
      display: 'grid',
      placeItems: 'center',
      p: 2
    }}>
      <Stack spacing={2}>
        <Alert severity="error">
          {sessionError}
        </Alert>

        <Button onClick={() => window.location.reload()}>
          Try again
        </Button>

        <Button onClick={logout}>
          Sign out
        </Button>
      </Stack>
    </Box>
  )
}
  return(
    // <Routes> looks at the current URL and renders the first <Route> that matches the path.
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={
        user ? <Layout /> : <Navigate to="/login" replace />
        }>
      <Route path="/" element={
        user?.role === 'STUDENT'
          ? <Navigate to="/me/activities" replace />
          : <Navigate to="/dashboard" replace />
      } />

      {/* Admin and teacher routes */}
      <Route element={
        <RequireRole roles={['ADMIN', 'TEACHER']} />
      }>
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/students" element={<StudentList />} />
        <Route path="/academic-skills" element={<CourseSkillManagement />} />
        <Route path="/formations" element={<FormationHistory />} />
        <Route path="/formations/new" element={<FormationWizard />} />
        <Route path="/formations/compare" element={<FormationCompare />} />
        <Route path="/formations/:id" element={<FormationDetail />} />
        <Route path="/students/:id/history" element={<AcademicHistory />} />
        <Route path="/students/:id/profile" element={<StudentProfile />} />
      </Route>

      {/* Administrator-only routes */}
      <Route element={<RequireRole roles={['ADMIN']} />}>
        <Route path="/admin/users" element={<UserManagement />} />
        <Route path="/admin/academics" element={<AcademicManagement />} />
        <Route path="/students/new" element={<StudentForm />} />
        <Route path="/students/:id/edit" element={<StudentForm />} />
      </Route>

            {/* Student-only routes */}
      <Route element={<RequireRole roles={['STUDENT']} />}>
        <Route path="/me/activities" element={<StudentWorkspace />} />
        {/* students without competency data are sent to onboarding first */}
        <Route element={<RequireOnboarding />}>
          <Route path="/me/profile" element={<StudentProfile />} />
          <Route path="/me/profile/edit" element={<StudentForm />} />
          <Route path="/me/history" element={<AcademicHistory />} />
        </Route>
        {/* outside the check, otherwise onboarding would redirect to itself */}
        <Route path="/me/onboarding" element={<Onboarding />} />
      </Route>

            {/* Portfolio: staff can open any student, a student only their own (others get 403) */}
      <Route
        path="/students/:id/portfolio"
        element={
          <RequireRole roles={['ADMIN', 'TEACHER', 'STUDENT']} ownStudent>
            <Portfolio />
          </RequireRole>
        }
      />
      <Route
        path="/me/portfolio"
        element={
          <RequireRole roles={['STUDENT']}>
            <Portfolio />
          </RequireRole>
        }
      />
      {/* Goals: staff can open any student, a student only their own */}
      <Route
        path="/students/:id/goals"
        element={
          <RequireRole roles={['ADMIN', 'TEACHER', 'STUDENT']} ownStudent>
            <Goals />
          </RequireRole>
        }
      />
      <Route
        path="/me/goals"
        element={
          <RequireRole roles={['STUDENT']}>
            <Goals />
          </RequireRole>
        }
      />

      {/* Preserve the previous onboarding URL for its owner */}
      <Route
        path="/students/:id/onboarding"
        element={
          <RequireRole roles={['STUDENT']} ownStudent>
            <Navigate to="/me/onboarding" replace />
          </RequireRole>
        }
      />

      <Route path="/403" element={<Forbidden />} />
      <Route path="/404" element={<NotFound />} />
      <Route path="*" element={<NotFound />} />

      </Route>
      
    </Routes>
  )
}