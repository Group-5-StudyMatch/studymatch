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
import Home from './pages/Home'
import StudentList from './pages/StudentList'
import StudentForm from './pages/StudentForm'
import AcademicHistory from './pages/AcademicHistory'
import StudentProfile from './pages/StudentProfile'
import Onboarding from './pages/Onboarding'
import NotFound from './pages/NotFound'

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
      <Route path="/" element={<Home />} />
      <Route path="/students" element={<StudentList />} />
      <Route path="/students/new" element={<StudentForm />} />
      <Route path="/students/:id/edit" element={<StudentForm />} />
      <Route path="/students/:id/history" element={<AcademicHistory />} />
      <Route path="/students/:id/profile" element={<StudentProfile />} />
      <Route path="/students/:id/onboarding" element={<Onboarding />} />
      <Route path="*" element={<NotFound />} />

      </Route>
      
    </Routes>
  )
}