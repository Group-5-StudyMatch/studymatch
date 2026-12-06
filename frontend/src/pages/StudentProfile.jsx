import { Link, useParams } from 'react-router-dom'
import { useFetch } from '../hooks/useFetch'

// calls  for the backend for the student info and their calculated profile
import { getStudent } from '../api/studentApi'
import { getCompetencies } from '../api/competencyApi'

import { useCurrentUser } from '../hooks/useCurrentUser'

import {
  Alert,
  Avatar,
  Box,
  Button,
  Paper,
  Skeleton,
  Stack,
  Typography
} from '@mui/material'

import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import EditOutlinedIcon from '@mui/icons-material/EditOutlined'
import HistoryOutlinedIcon from '@mui/icons-material/HistoryOutlined'
import DescriptionOutlinedIcon from '@mui/icons-material/DescriptionOutlined'

import ProfileCompetencies from '../components/ProfileCompetencies'
import ProfileGoals from '../components/ProfileGoals'


export default function StudentProfile() {

  const { id: routeId } = useParams()
  const { user } = useCurrentUser()

  const isStudent = user.role === 'STUDENT'

  const id = isStudent
    ? String(user.studentId)
    : routeId

  if (id == null) {
    return (
      <Alert severity="error">
        No student record is associated with this profile.
      </Alert>
    )
  }

  return (
    <StudentProfileContent
      key={String(id)}
      id={String(id)}
      role={user.role}
    />
  )
}


function StudentProfileContent({ id, role }) {

  const isStudent = role === 'STUDENT'


  const historyPath = isStudent
    ? '/me/history'
    : `/students/${id}/history`

  const portfolioPath = isStudent
    ? '/me/portfolio'
    : `/students/${id}/portfolio`

  const editPath = isStudent
    ? '/me/profile/edit'
    : `/students/${id}/edit`

  const canEdit = isStudent || role === 'ADMIN'


  // make two API calls at the same time - one for the name, one for the skills
  const student = useFetch(() => getStudent(id), [id])
  const competencies = useFetch(() => getCompetencies(id), [id])

  const profile = student.data
  const skills = competencies.data

  const needsEvidence =
    isStudent &&
    !competencies.loading &&
    !competencies.error &&
    Array.isArray(skills) &&
    skills.every((skill) => skill.score == null)

  const initials = (profile?.name || 'Student')
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((word) => word.charAt(0).toUpperCase())
    .join('') || 'S'

  return (
    <Stack
      spacing={2.5}
      sx={{
        maxWidth: 1120,
        mx: 'auto',
        minWidth: 0
      }}
    >

      {!isStudent && (
        <Button
          component={Link}
          to="/students"
          startIcon={<ArrowBackIcon />}
          sx={{
            alignSelf: 'flex-start',
            px: 0,
            minHeight: 40
          }}
        >
          Back to students
        </Button>
      )}

      {student.error ? (

        <Alert
          severity="error"
          action={
            <Button
              color="inherit"
              onClick={student.reload}
            >
              Retry
            </Button>
          }
        >
          Could not load the student profile. {student.error}
        </Alert>

      ) : student.loading || !profile ? (

        <Paper
          variant="outlined"
          sx={{ p: 3, borderRadius: '8px' }}
          aria-busy="true"
        >
          <Typography
            role="status"
            variant="body2"
            sx={{ color: 'text.secondary' }}
          >
            Loading profile…
          </Typography>

          <Skeleton width="65%" height={44} />
          <Skeleton width="80%" />
          <Skeleton width="50%" />
        </Paper>

      ) : (

        <>

          {/* Student identity */}

          <Paper
            variant="outlined"
            component="section"
            aria-labelledby="student-name"
            sx={{
              borderRadius: '8px',
              borderTop: '3px solid',
              borderTopColor: 'primary.dark',
              p: { xs: 2, sm: 3 }
            }}
          >

            <Typography
              variant="overline"
              sx={{
                color: 'primary.dark',
                letterSpacing: '0.1em',
                fontWeight: 600
              }}
            >
              Academic profile
            </Typography>

            <Stack
              direction={{ xs: 'column', sm: 'row' }}
              spacing={2.5}
              sx={{
                mt: 1,
                alignItems: { sm: 'center' }
              }}
            >

              <Avatar
                variant="square"
                aria-hidden="true"
                sx={{
                  width: 68,
                  height: 68,
                  fontSize: 26,
                  fontWeight: 500,
                  bgcolor: '#EEF0F8',
                  color: 'primary.dark',
                  borderRadius: '4px'
                }}
              >
                {initials}
              </Avatar>

              <Box sx={{ flex: 1, minWidth: 0 }}>

                <Typography
                  id="student-name"
                  variant="h4"
                  component="h2"
                  sx={{
                    m: 0,
                    overflowWrap: 'anywhere'
                  }}
                >
                  {profile.name}
                </Typography>

                <Typography
                  variant="body2"
                  sx={{
                    color: 'text.secondary',
                    mt: 0.75
                  }}
                >
                  Institutional no. {profile.institutionalNumber}
                </Typography>

                <Typography
                  variant="body2"
                  sx={{
                    color: 'text.secondary',
                    mt: 0.4,
                    overflowWrap: 'anywhere'
                  }}
                >
                  {profile.email}
                </Typography>

              </Box>

              {/* Role-specific actions */}

              <Stack
                spacing={1}
                sx={{
                  width: { xs: '100%', sm: 'auto' },
                  flexShrink: 0
                }}
              >

                <Button
                  component={Link}
                  to={historyPath}
                  variant="contained"
                  startIcon={<HistoryOutlinedIcon />}
                >
                  Academic history
                </Button>


                <Button
                  component={Link}
                  to={portfolioPath}
                  variant="outlined"
                  startIcon={<DescriptionOutlinedIcon />}
                >
                  Portfolio
                </Button>

                {canEdit && (
                  <Button
                    component={Link}
                    to={editPath}
                    variant="outlined"
                    startIcon={<EditOutlinedIcon />}
                  >
                    {isStudent
                      ? 'Edit personal information'
                      : 'Edit student'}
                  </Button>
                )}

              </Stack>

            </Stack>

          </Paper>

          {/* Missing evidence and self-assessment */}

          {needsEvidence && (
            <Alert
              severity="info"
              sx={{ alignItems: 'flex-start' }}
            >

              <Typography
                variant="body2"
                sx={{ fontWeight: 600 }}
              >
                Your academic profile is not yet documented.
              </Typography>

              <Typography
                variant="body2"
                sx={{ mt: 0.5 }}
              >
                Complete the self-assessment if you are
                eligible for onboarding.
              </Typography>

              <Button
                component={Link}
                to="/me/onboarding"
                size="small"
                sx={{ mt: 1, px: 0 }}
              >
                Open self-assessment
              </Button>

            </Alert>
          )}

          {/* Competency visualization and data */}

          {competencies.error ? (

            <Alert
              severity="error"
              action={
                <Button
                  color="inherit"
                  onClick={competencies.reload}
                >
                  Retry
                </Button>
              }
            >
              Could not load competencies. {competencies.error}
            </Alert>

          ) : competencies.loading || skills == null ? (

            <Paper
              variant="outlined"
              sx={{
                p: 3,
                borderRadius: '8px'
              }}
              aria-busy="true"
            >

              <Typography
                role="status"
                variant="body2"
                sx={{ color: 'text.secondary' }}
              >
                Loading competencies…
              </Typography>

              <Skeleton height={36} width="60%" />

              <Skeleton
                height={160}
                variant="rectangular"
              />

            </Paper>

          ) : Array.isArray(skills) ? (

            <ProfileCompetencies competencies={skills} />

          ) : (

            <Alert
              severity="error"
              action={
                <Button
                  color="inherit"
                  onClick={competencies.reload}
                >
                  Retry
                </Button>
              }
            >
              The competency service returned an
              unexpected response.
            </Alert>

          )}
          <ProfileGoals
            studentId={id}
            goalsPath={isStudent ? '/me/goals' : `/students/${id}/goals`}
          />
        </>
      )}

    </Stack>
  )
}