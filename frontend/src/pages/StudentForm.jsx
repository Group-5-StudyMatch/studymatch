// import the usual react state and lifecycle hooks
import { useEffect, useState } from "react";
// import the routing tools we need from React Router
import { Link, useNavigate, useParams } from 'react-router-dom'

import { Box, Button, Stack } from '@mui/material'

import { createStudent, getStudent, updateStudent } from '../api/studentApi'
import ErrorState from '../components/ui/ErrorState'
import FormField from '../components/ui/FormField'
import PageSkeleton from '../components/ui/PageSkeleton'

import { useCurrentUser } from '../hooks/useCurrentUser'
import { useToast } from '../hooks/useToast'
import { isValidEmail } from '../utils/emailValidation.js'

// a blank slate for the form so we dont have to type this out multiple times
const EMPTY = { institutionalNumber: '', name: '', email: '' }

export default function StudentForm() {
  // look at the URL. is there an 'id' sitting in it?
  const { id: routeId } = useParams()
  const { user } = useCurrentUser()
  const isStudent = user.role === 'STUDENT'
  const id = isStudent
    ? String(user.studentId)
    : routeId

  // if there is an id, we are editing an existing student. if not, we are creating a new one
  const isEdit = Boolean(id)
  // the teleportation tool to send the user back to the list after they save the form
  const navigate = useNavigate()
  // shows the green "saved" message after a successful save
  const toast = useToast()
  // the state holding whatever the user has typed into the form. start with a blank slate.
  const [form, setForm] = useState(EMPTY)
  //(only starts as true if we are editing)
  const [loading, setLoading] = useState(isEdit)
  // are we sending data to the backend right now? (to disable the form while we wait for a response)
  const [saving, setSaving] = useState(false)
  // general form errors like "the server is down" or "you are not allowed to do that"
  const [error, setError] = useState(null)
  // specific errors for specific boxes
  const [fieldErrors, setFieldErrors] = useState({})

  // when the page first loads, check if we need to fetch an existing student
  useEffect(() => {
    // if its a new student, skip this all. The form should be blank.
    if (!isEdit) return

    // go ask the backend for the student's info
    getStudent(id)
      .then((res) =>
        setForm({
          institutionalNumber: res.data.institutionalNumber,
          name: res.data.name,
          email: res.data.email,
        }),
      )
      // if the request fails, show an error message
      .catch((err) => setError(err.response?.data?.message || err.message))
      // stop loading whether it worked or failed, so the form will show up
      .finally(() => setLoading(false))
  }, [id, isEdit])

  // this runs every single time the user presses a key in an input box.
  const handleChange = (e) => {
    // keep everything currently in the form, but update the box that changed.
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  // make sure the user didnt leave any boxes blank, or type an invalid email
  const validate = () => {
    const errors = {}
    if (isStudent) {
      if (!form.name.trim()) {
        errors.name = 'Required'
      }
      return errors
    }

    if (!form.institutionalNumber.trim()) errors.institutionalNumber = 'Required'
    if (!form.name.trim()) errors.name = 'Required'
    if (!form.email.trim()) errors.email = 'Required'
    else if (!isValidEmail(form.email)) errors.email = 'Invalid email'
    return errors
  }

  // to handle form submission
  const handleSubmit = (e) => {
    // prevent the browser from reloading the page
    e.preventDefault()
    setError(null) // clear any old errors

    // run checks
    const errors = validate()
    setFieldErrors(errors)

    // if the errors object isnt empty, stop here and show the errors
    if (Object.keys(errors).length > 0) return

    // clean the data before sending it to the backend
    const payLoad = isStudent
      ? {
        name: form.name.trim(),
      }
      : {
        institutionalNumber: form.institutionalNumber.trim(),
        name: form.name.trim(),
        email: form.email.trim(),
      }

    // show the "saving..." message and disable the form
    setSaving(true)

    // if we are editing, send an update request. if not, send a create request
    const request = isEdit ? updateStudent(id, payLoad) : createStudent(payLoad)

    request
      .then((res) => {
        toast.success(isEdit ? 'Changes saved.' : 'Student created.')
        navigate(
        isStudent
          ? '/me/profile'
          : isEdit
            ? '/students'
            : `/students/${res.data.id}/profile`
        ) //access-denied page, administrators cannot complete student onboarding
      })

      .catch((err) => {
        // a 409 error usually means Conflict. Would be telling the email already exists
        if (err.response?.status === 409) {
          setError('A student with that email already exists.')
        } else {
          setError(err.response?.data?.message || err.message)
        }
      })
      .finally(() => setSaving(false)) // stop showing the "saving..." message
  }

  // A helper function to stamp out input boxes so we dont repeat the same html blocks
  const field = (name, label, type = 'text') => (
    <FormField
      name={name}
      label={label}
      type={type}
      value={form[name]}
      onChange={handleChange}
      error={fieldErrors[name]}
    />
  )
  // if we are still fetching the existent students data, just show the spinner
  if (loading) return <PageSkeleton label="Loading student" />


  // the page title comes from the app shell, so there is no <h1> here
  return (
    <Box component="form" onSubmit={handleSubmit} noValidate sx={{ maxWidth: 420 }}>
      {!isStudent && field('institutionalNumber', 'Institutional number')}
      {field('name', 'Name')}
      {!isStudent && field('email', 'Email', 'email')}

      {error && (
        <Box sx={{ mt: 2 }}>
          <ErrorState message={error} />
        </Box>
      )}

      <Stack direction="row" spacing={1.5} sx={{ mt: 3 }}>
        <Button type="submit" variant="contained" disabled={saving}>
          {saving ? 'Saving…' : 'Save'}
        </Button>
        <Button component={Link} to={isStudent ? '/me/profile' : '/students'} disabled={saving}>
          Cancel
        </Button>
      </Stack>
    </Box>
  )
}