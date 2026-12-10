import { useState } from 'react'
import {
  Box,
  Button,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  MenuItem,
  Stack,
  Switch,
  Tooltip,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'

import { useFetch } from '../hooks/useFetch'
import { useToast } from '../hooks/useToast'
import { getUsers, createUser, updateUser, resetPassword } from '../api/userApi'
import { getStudents } from '../api/studentApi'
import DataTable from '../components/ui/DataTable'
import ErrorState from '../components/ui/ErrorState'
import FormField from '../components/ui/FormField'
import { isValidEmail } from '../utils/emailValidation.js'

const ROLES = ['ADMIN', 'TEACHER', 'STUDENT']
const MIN_PASSWORD_LENGTH = 8
const EMPTY_FORM = { name: '', email: '', password: '', role: 'TEACHER', studentId: '' }

// shows the message the backend sends, or a plain one when there is none
function errorMessage(err) {
  const status = err.response?.status
  const message = err.response?.data?.message
  if (status === 409) return message || 'This email or student is already used by another account.'
  if (status === 400) return message || 'Some information is missing or invalid.'
  if (status === 404) return message || 'This user or student no longer exists.'
  return 'Something went wrong. Please try again.'
}

// checks the form before anything is sent to the backend
function validate(form, isNew) {
  const errors = {}
  if (!form.name.trim()) errors.name = 'Name is required.'
  if (isNew) {
    if (!form.email.trim()) errors.email = 'Email is required.'
    else if (!isValidEmail(form.email)) errors.email = 'Enter a valid email.'
    if (form.password.length < MIN_PASSWORD_LENGTH) {
      errors.password = `At least ${MIN_PASSWORD_LENGTH} characters.`
    }
  }
  if (form.role === 'STUDENT' && isNew && !form.studentId) {
    errors.studentId = 'Choose the student this account belongs to.'
  }
  return errors
}

export default function UserManagement() {
  const toast = useToast()
  const users = useFetch(getUsers)
  const students = useFetch(getStudents)

  // the account being created or edited (null = dialog closed)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})
  const [saving, setSaving] = useState(false)

  // the account whose password is being reset (null = dialog closed)
  const [passwordUser, setPasswordUser] = useState(null)
  const [newPassword, setNewPassword] = useState('')
  const [passwordError, setPasswordError] = useState('')

  if (users.error || students.error) {
    return (
      <ErrorState
        message={users.error || students.error}
        onRetry={() => {
          users.reload()
          students.reload()
        }}
      />
    )
  }

  const isNew = editing === 'new'
  const studentList = students.data ?? []
  const linkedStudentIds = new Set((users.data ?? []).map((u) => u.studentId).filter(Boolean))
  // a new STUDENT account can only use a student that has no account yet
  const freeStudents = studentList.filter((s) => !linkedStudentIds.has(s.id))
  const studentName = (id) => studentList.find((s) => s.id === id)?.name ?? `Student ${id}`

  const openCreate = () => {
    setForm(EMPTY_FORM)
    setErrors({})
    setEditing('new')
  }

  const openEdit = (user) => {
    setForm({ ...EMPTY_FORM, name: user.name ?? '', email: user.email, role: user.role })
    setErrors({})
    setEditing(user)
  }

  const handleChange = (event) => {
    const { name, value } = event.target
    setForm((prev) => ({ ...prev, [name]: value }))
  }

  const handleSave = (event) => {
    event.preventDefault()
    const found = validate(form, isNew)
    setErrors(found)
    if (Object.keys(found).length > 0 || saving) return

    const request = isNew
      ? createUser({
        name: form.name.trim(),
        email: form.email.trim(),
        password: form.password,
        role: form.role,
        studentId: form.role === 'STUDENT' ? form.studentId : null,
      })
      : updateUser(editing.id, { name: form.name.trim(), role: form.role })

    setSaving(true)
    request
      .then(() => {
        toast.success(isNew ? 'Account created.' : 'Account updated.')
        setEditing(null)
        users.reload()
      })
      .catch((err) => toast.error(errorMessage(err)))
      .finally(() => setSaving(false))
  }

  const toggleActive = (user) => {
    updateUser(user.id, { active: !user.active })
      .then(() => {
        toast.success(user.active ? 'Account deactivated.' : 'Account activated.')
        users.reload()
      })
      .catch((err) => toast.error(errorMessage(err)))
  }

  const handlePassword = (event) => {
    event.preventDefault()
    if (newPassword.length < MIN_PASSWORD_LENGTH) {
      setPasswordError(`At least ${MIN_PASSWORD_LENGTH} characters.`)
      return
    }
    resetPassword(passwordUser.id, newPassword)
      .then(() => {
        toast.success('Password changed.')
        setPasswordUser(null)
      })
      .catch((err) => toast.error(errorMessage(err)))
  }

  const columns = [
    { field: 'name', header: 'Name' },
    { field: 'email', header: 'Email' },
    { field: 'role', header: 'Role' },
    {
      field: 'studentId',
      header: 'Student',
      render: (user) => (user.studentId ? studentName(user.studentId) : '—'),
    },
    {
      field: 'active',
      header: 'Status',
      render: (user) => (
        <Tooltip title={user.active ? 'Deactivate account' : 'Activate account'}>
          <Box component="span">
            <Switch
              checked={user.active}
              onChange={() => toggleActive(user)}
              slotProps={{ input: { 'aria-label': `Active: ${user.email}` } }}
            />
            <Chip
              size="small"
              variant="outlined"
              color={user.active ? 'success' : 'default'}
              label={user.active ? 'Active' : 'Inactive'}
            />
          </Box>
        </Tooltip>
      ),
    },
    {
      field: 'actions',
      header: 'Actions',
      render: (user) => (
        <Stack direction="row" spacing={1}>
          <Button size="small" onClick={() => openEdit(user)}>
            Edit
          </Button>
          <Button
            size="small"
            onClick={() => {
              setNewPassword('')
              setPasswordError('')
              setPasswordUser(user)
            }}
          >
            Reset password
          </Button>
        </Stack>
      ),
    },
  ]

  return (
    <Stack spacing={2}>
      <Box sx={{ display: 'flex', justifyContent: 'flex-end' }}>
        <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
          New account
        </Button>
      </Box>

      <DataTable
        columns={columns}
        rows={users.data ?? []}
        loading={users.loading || students.loading || !users.data}
        emptyMessage="No user accounts yet."
        search
        searchLabel="Search by name or email"
        searchFields={['name', 'email', 'role']}
        ariaLabel="User accounts"
      />

      {/* create or edit an account; passwords are never shown */}
      <Dialog open={editing != null} onClose={() => setEditing(null)} fullWidth maxWidth="sm">
        <Box component="form" onSubmit={handleSave} noValidate>
          <DialogTitle>{isNew ? 'New account' : 'Edit account'}</DialogTitle>
          <DialogContent>
            <FormField name="name" label="Name" value={form.name} onChange={handleChange} error={errors.name} required />
            <FormField
              name="email"
              label="Email"
              type="email"
              value={form.email}
              onChange={handleChange}
              error={errors.email}
              required={isNew}
              disabled={!isNew}
              helperText={isNew ? undefined : 'The email cannot be changed.'}
            />
            {isNew && (
              <FormField
                name="password"
                label="Password"
                type="password"
                value={form.password}
                onChange={handleChange}
                error={errors.password}
                helperText={`At least ${MIN_PASSWORD_LENGTH} characters.`}
                required
              />
            )}
            <FormField select name="role" label="Role" value={form.role} onChange={handleChange} required>
              {ROLES.map((role) => (
                <MenuItem key={role} value={role}>
                  {role}
                </MenuItem>
              ))}
            </FormField>
            {isNew && form.role === 'STUDENT' && (
              <FormField
                select
                name="studentId"
                label="Student"
                value={form.studentId}
                onChange={handleChange}
                error={errors.studentId}
                required
              >
                {freeStudents.map((s) => (
                  <MenuItem key={s.id} value={s.id}>
                    {s.name} ({s.institutionalNumber})
                  </MenuItem>
                ))}
              </FormField>
            )}
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setEditing(null)}>Cancel</Button>
            <Button type="submit" variant="contained" disabled={saving}>
              {saving ? 'Saving…' : 'Save'}
            </Button>
          </DialogActions>
        </Box>
      </Dialog>

      {/* set a new password for an account */}
      <Dialog open={passwordUser != null} onClose={() => setPasswordUser(null)} fullWidth maxWidth="xs">
        <Box component="form" onSubmit={handlePassword} noValidate>
          <DialogTitle>Reset password</DialogTitle>
          <DialogContent>
            <FormField
              name="newPassword"
              label={`New password for ${passwordUser?.email ?? ''}`}
              type="password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              error={passwordError}
              helperText={`At least ${MIN_PASSWORD_LENGTH} characters.`}
              required
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setPasswordUser(null)}>Cancel</Button>
            <Button type="submit" variant="contained">
              Save password
            </Button>
          </DialogActions>
        </Box>
      </Dialog>
    </Stack>
  )
}