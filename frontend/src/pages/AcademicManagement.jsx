import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert, Box, Button, Checkbox, FormControlLabel, MenuItem, Paper, Stack, TextField, Typography } from '@mui/material'
import axiosClient from '../api/axiosClient'
import { useFetch } from '../hooks/useFetch'

const getCourses = () => axiosClient.get('/courses')
const getUnits = () => axiosClient.get('/course-units')
const getStudents = () => axiosClient.get('/students')
const getTeachers = () => axiosClient.get('/academic-admin/teachers')

export default function AcademicManagement() {
  const courses = useFetch(getCourses)
  const units = useFetch(getUnits)
  const students = useFetch(getStudents)
  const teachers = useFetch(getTeachers)
  const [courseName, setCourseName] = useState('')
  const [unitName, setUnitName] = useState('')
  const [unitCourse, setUnitCourse] = useState('')
  const [studentId, setStudentId] = useState('')
  const [enrollment, setEnrollment] = useState('')
  const [teacherId, setTeacherId] = useState('')
  const [assigned, setAssigned] = useState([])
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState(null)
  const feeds = [courses, units, students, teachers]
  const ready = feeds.every(f => Array.isArray(f.data) && !f.error && !f.loading)
  const courseList = courses.data || []
  const unitList = units.data || []
  const studentList = students.data || []
  const teacherList = teachers.data || []
  const selectedStudent = studentList.find(s => String(s.id) === studentId)
  const selectedTeacher = teacherList.find(t => String(t.id) === teacherId)
  async function save(action, done, message) {
    setBusy(true); setNotice(null)
    try { await action(); done(); setNotice({ severity: 'success', text: message }) }
    catch (e) { setNotice({ severity: 'error', text: e.response?.data?.message || e.message }) }
    finally { setBusy(false) }
  }
  function selectStudent(id) {
    setStudentId(id)
    setEnrollment(String(studentList.find(s => String(s.id) === id)?.courseId ?? ''))
  }
  function selectTeacher(id) {
    setTeacherId(id)
    setAssigned(teacherList.find(t => String(t.id) === id)?.courseUnitIds || [])
  }
  const courseOptions = courseList.map(c => <MenuItem key={c.id} value={String(c.id)}>{c.name}</MenuItem>)
  const panel = { p: { xs: 2, sm: 3 }, minWidth: 0 }
  return <Stack spacing={2.5} sx={{ maxWidth: 1050, mx: 'auto' }}>
    <Box><Typography variant="overline" color="primary.dark">Administration / Academic structure</Typography>
      <Typography variant="h4" component="h2">Academic management</Typography>
      <Typography color="text.secondary">Manage courses, enroll students and assign teachers to the curricular units they teach.</Typography>
      <Button component={Link} to="/academic-skills" sx={{ mt: 1 }}>Configure course competencies</Button></Box>
    {feeds.some(f => f.error) && <Alert severity="error" action={<Button onClick={() => feeds.forEach(f => f.reload())}>Retry</Button>}>{feeds.find(f => f.error)?.error}</Alert>}
    {!ready && !feeds.some(f => f.error) && <Alert severity="info">Loading academic data…</Alert>}
    {notice && <Alert severity={notice.severity} onClose={() => setNotice(null)}>{notice.text}</Alert>}
    <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, gap: 2 }}>
      <Paper variant="outlined" sx={panel}><Stack spacing={2}>
        <Typography variant="h6">Create a course</Typography>
        <TextField label="Course name" value={courseName} onChange={e => setCourseName(e.target.value)} />
        <Button variant="contained" disabled={!ready || busy || !courseName.trim()} onClick={() => save(() => axiosClient.post('/courses', { name: courseName.trim() }), () => { setCourseName(''); courses.reload() }, 'Course created.')}>Create course</Button>
        <Typography variant="caption" color="text.secondary">{courseList.length} existing courses</Typography>
      </Stack></Paper>
      <Paper variant="outlined" sx={panel}><Stack spacing={2}>
        <Typography variant="h6">Create a curricular unit</Typography>
        <TextField select label="Course" value={unitCourse} onChange={e => setUnitCourse(e.target.value)}>{courseOptions}</TextField>
        <TextField label="Unit name" value={unitName} onChange={e => setUnitName(e.target.value)} />
        <Button variant="contained" disabled={!ready || busy || !unitCourse || !unitName.trim()} onClick={() => save(() => axiosClient.post('/course-units', { name: unitName.trim(), courseId: Number(unitCourse) }), () => { setUnitName(''); units.reload() }, 'Curricular unit created.')}>Create unit</Button>
      </Stack></Paper>
      <Paper variant="outlined" sx={panel}><Stack spacing={2}>
        <Typography variant="h6">Student enrollment</Typography>
        <TextField select label="Student" value={studentId} onChange={e => selectStudent(e.target.value)}>{studentList.map(s => <MenuItem key={s.id} value={String(s.id)}>{s.name} — {s.institutionalNumber}</MenuItem>)}</TextField>
        {selectedStudent && <Typography variant="body2">Current course: {selectedStudent.courseName || 'Not enrolled'}</Typography>}
        <TextField select label="Enroll in course" value={enrollment} onChange={e => setEnrollment(e.target.value)}>{courseOptions}</TextField>
        <Button variant="contained" disabled={!ready || busy || !studentId || !enrollment} onClick={() => save(() => axiosClient.put(`/academic-admin/students/${studentId}/course`, { courseId: Number(enrollment) }), students.reload, 'Student enrolled.')}>Save enrollment</Button>
        <Typography variant="caption" color="text.secondary">{studentList.filter(s => s.courseId == null).length} students not yet enrolled</Typography>
        <Button variant="outlined" disabled={!ready || busy || !enrollment || !studentList.some(s => s.courseId == null)} onClick={() => {
          if (window.confirm(`Enroll all currently unassigned students in ${courseList.find(c => String(c.id) === enrollment)?.name}? Existing enrollments will not change.`)) {
            void save(() => axiosClient.put('/academic-admin/students/unassigned/course', { courseId: Number(enrollment) }), students.reload, 'Unassigned students enrolled.')
          }
        }}>Enroll all unassigned in selected course</Button>
      </Stack></Paper>
      <Paper variant="outlined" sx={panel}><Stack spacing={2}>
        <Typography variant="h6">Teaching assignments</Typography>
        <TextField select label="Teacher" value={teacherId} onChange={e => selectTeacher(e.target.value)}>{teacherList.map(t => <MenuItem key={t.id} value={String(t.id)}>{t.name || t.email}{!t.active ? ' (inactive)' : ''}</MenuItem>)}</TextField>
        {selectedTeacher && <Box sx={{ maxHeight: 300, overflowY: 'auto' }}>{unitList.map(u => <FormControlLabel key={u.id} sx={{ display: 'flex', m: 0 }} control={<Checkbox checked={assigned.includes(u.id)} onChange={e => setAssigned(previous => e.target.checked ? [...previous, u.id] : previous.filter(id => id !== u.id))} />} label={`${u.name} — ${u.course?.name || 'Unknown course'}`} />)}</Box>}
        <Button variant="contained" disabled={!ready || busy || !teacherId} onClick={() => save(() => axiosClient.put(`/academic-admin/teachers/${teacherId}/units`, { courseUnitIds: assigned }), teachers.reload, 'Teaching assignments saved.')}>Save assignments</Button>
        {!teacherList.length && <Typography variant="caption">Create a TEACHER account in Users first.</Typography>}
      </Stack></Paper>
    </Box>
  </Stack>
}
