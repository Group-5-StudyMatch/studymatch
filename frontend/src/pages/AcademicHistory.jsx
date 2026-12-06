// Grab the state hook from React
import { useState } from 'react'
// routing tools to create links and grab the student id from the URL
import { Link, useParams } from 'react-router-dom'
// bring in our trusty custom fetch hook to handle the API heavy lifting
import { useFetch } from '../hooks/useFetch'
// import the API calls to talk to the backend
import { getStudent } from '../api/studentApi'
import {
  addAcademicRecord,
  getAcademicRecords,
  getCourseUnits,
} from '../api/academicApi'

// MUI components for the layout, buttons and the course unit dropdown
import { Box, Button, MenuItem, Stack, Typography } from '@mui/material'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'

// shared UI kit: loading, empty and error states, table and form field
import DataTable from '../components/ui/DataTable'
import EmptyState from '../components/ui/EmptyState'
import ErrorState from '../components/ui/ErrorState'
import FormField from '../components/ui/FormField'
import PageSkeleton from '../components/ui/PageSkeleton'

// grab the current user so we can check if they are a student or an admin
import { useCurrentUser } from '../hooks/useCurrentUser'
import { useToast } from '../hooks/useToast'

// a blank slate for the form so we can easily reset it later
const EMPTY = { courseUnitId: '', assessmentName: '', grade: '' }

// helper to translate backend errors(400/404/409) into human readable text
function saveErrorMessage(err) {
  const status = err.response?.status
  if (status === 409) return 'This student already has a grade for that assessment in that course unit.'
  if (status === 400) return 'Invalid data: the grade must be a whole number from 0 to 20'
  if (status === 404) return 'Student or Course Unit not found.'
  // fallback for anything else
  return err.message
}


export default function AcademicHistory() {
  // grab the specific students ID right out of the URL
  const { id: routeId } = useParams()

  const { user } = useCurrentUser()
  // shows the green message after a grade is saved
  const toast = useToast()
  const isStudent = user.role === 'STUDENT'
  const canAddGrades = ['ADMIN', 'TEACHER'].includes(user.role)

  const id = isStudent
    ? String(user.studentId)
    : routeId

  // fire off three separate API calls as the page loads
  // 1. get student's basic info
  const student = useFetch(() => getStudent(id), [id])
  // 2. get all grades they have
  const records = useFetch(() => getAcademicRecords(id), [id])
  // 3. get the master list of all possible course units for the dropdown menu
  const units = useFetch(() => canAddGrades
    ? getCourseUnits()
    : Promise.resolve({ data: [] }),
    [canAddGrades]
  )


  const availableUnits = (units.data || []).filter(u =>
    user.role === 'ADMIN' || (student.data?.courseId != null && u.course?.id === student.data.courseId))

  // set up the standard form state variables
  const [form, setForm] = useState(EMPTY)
  const [fieldErrors, setFieldErrors] = useState({})
  const [saveError, setSaveError] = useState(null)
  const [saving, setSaving] = useState(false)


  // since a record only holds courseUnitId, this turns the array of course units into a
  // dictionary to find the name of a course without looping through the array every time.
  const unitsById = Object.fromEntries((units.data || []).map((u) => [u.id, u]))

  // updates the form state whenever the user types something or selects a dropdown menu
  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  // validates the data before sending it to the backend.
  const validate = () => {
    const errors = {}
    if (!availableUnits.some(u => String(u.id) === String(form.courseUnitId))) errors.courseUnitId = 'Choose an authorized course unit'
    if (!form.assessmentName.trim()) errors.assessmentName = 'Required'

    // convert the grade string into a number for math checks
    const grade = Number(form.grade)
    if (form.grade === '') errors.grade = "required"
    // ensure its not a decimal and sits strictly between 0 and 20
    else if (!Number.isInteger(grade) || grade < 0 || grade > 20)
      errors.grade = 'Whole number from 0 to 20'

    return errors
  }


  // the user clicked "Add grade"
  const handleSubmit = (e) => {
    if (!canAddGrades) return // only authorized staff can add grades
    e.preventDefault() // stop the page from reloading
    setSaveError(null) // clear old errors

    // run the checks
    const errors = validate()
    setFieldErrors(errors)
    if (Object.keys(errors).length > 0) return // stop if there are errors

    setSaving(true) // show the 'Saving...' exit

    //send data to the backend
    addAcademicRecord(id, {
      courseUnitId: Number(form.courseUnitId),
      assessmentName: form.assessmentName.trim(),
      grade: Number(form.grade),
    })
      .then(() => {
        toast.success('Grade added.')
        setForm({ ...EMPTY, courseUnitId: form.courseUnitId })

        // refresh the grades table   
        records.reload()
      })
      // catch any backend errors
      .catch((err) => setSaveError(saveErrorMessage(err)))
      .finally(() => setSaving(false))
  }

  // columns of the grades table
  const gradeColumns = [
    {
      field: 'courseUnit',
      header: 'Course unit',
      render: (r) =>
        r.courseUnitName ??
        unitsById[r.courseUnitId]?.name ??
        'Course unit unavailable',
    },
    { field: 'assessmentName', header: 'Assessment' },
    { field: 'grade', header: 'Grade' },
  ]
  // the page title comes from the app shell, so there is no <h1> here
  return (
    <Stack spacing={3}>
      <Box>
        <Button
          component={Link}
          to={isStudent ? '/me/profile' : '/students'}
          startIcon={<ArrowBackIcon />}
          sx={{ px: 0 }}
        >
          {isStudent ? 'Back to my profile' : 'Back to students'}
        </Button>

        {student.loading && <PageSkeleton rows={1} label="Loading student" />}
        {student.error && <ErrorState message={student.error} onRetry={student.reload} />}
        {student.data && (
          <>
            <Typography variant="h5" component="h2">
              {student.data.name}
            </Typography>
            <Typography variant="body2" color="text.secondary">
              Course: {student.data.courseName || 'Not enrolled'}
            </Typography>
          </>
        )}
      </Box>

      <Box>
        <Typography variant="h6" component="h2" sx={{ mb: 1 }}>
          Grades
        </Typography>
        {records.error ? (
          <ErrorState message={records.error} onRetry={records.reload} />
        ) : (
          <DataTable
            columns={gradeColumns}
            rows={records.data ?? []}
            loading={records.loading || records.data === null}
            emptyMessage="No academic records yet."
            ariaLabel="Grades"
          />
        )}
      </Box>

      {canAddGrades && (
        <Box>
          <Typography variant="h6" component="h2" sx={{ mb: 1 }}>
            Add a grade
          </Typography>
          {units.loading && <PageSkeleton rows={2} label="Loading course units" />}
          {units.error && <ErrorState message={units.error} onRetry={units.reload} />}

          {units.data && availableUnits.length === 0 && (
            <EmptyState message="No authorized course units for this student. Ask an administrator to check the enrollment and teaching assignments." />
          )}

          {units.data && availableUnits.length > 0 && (
            <Box component="form" onSubmit={handleSubmit} noValidate sx={{ maxWidth: 420 }}>
              <FormField
                select
                name="courseUnitId"
                label="Course unit"
                value={form.courseUnitId}
                onChange={handleChange}
                error={fieldErrors.courseUnitId}
              >
                {availableUnits.map((u) => (
                  <MenuItem key={u.id} value={u.id}>
                    {u.name}{u.course ? ` (${u.course.name})` : ''}
                  </MenuItem>
                ))}
              </FormField>

              <FormField
                name="assessmentName"
                label="Assessment name"
                value={form.assessmentName}
                onChange={handleChange}
                placeholder="e.g. Teste 1"
                error={fieldErrors.assessmentName}
              />

              <FormField
                name="grade"
                label="Grade (0 to 20)"
                type="number"
                slotProps={{ htmlInput: { min: 0, max: 20, step: 1 } }}
                value={form.grade}
                onChange={handleChange}
                error={fieldErrors.grade}
              />

              {saveError && (
                <Box sx={{ mt: 2 }}>
                  <ErrorState message={saveError} />
                </Box>
              )}

              <Button type="submit" variant="contained" disabled={saving} sx={{ mt: 2 }}>
                {saving ? 'Saving…' : 'Add grade'}
              </Button>
            </Box>
          )}
        </Box>
      )}
    </Stack>
  )
}