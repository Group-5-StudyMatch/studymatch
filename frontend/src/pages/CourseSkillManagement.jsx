import { useState } from 'react'
import { Alert, Box, Button, MenuItem, Paper, Stack, TextField, Typography } from '@mui/material'
import { Link } from 'react-router-dom'
import { useFetch } from '../hooks/useFetch'
import { useCurrentUser } from '../hooks/useCurrentUser'
import axiosClient from '../api/axiosClient'

const getCourses = () => axiosClient.get('/courses')
const getUnits = () => axiosClient.get('/course-units')
const message = (e) => e.response?.data?.message || e.message
const panel = { p: { xs: 2, sm: 3 } }

function UnitWeights({ unit, skills }) {
  const mappings = useFetch(() => axiosClient.get(`/course-units/${unit.id}/skills`), [unit.id])
  const [values, setValues] = useState({})
  const [busy, setBusy] = useState(null)
  const [notice, setNotice] = useState(null)
  async function save(skill, raw) {
    setBusy(skill.id); setNotice(null)
    try {
      await axiosClient.put(`/course-units/${unit.id}/skills`, { skillId: skill.id, weight: Number(raw) })
      setNotice({ severity: 'success', text: `Weight saved for ${skill.name}.` })
      setValues(previous => { const next = { ...previous }; delete next[skill.id]; return next })
      mappings.reload()
    } catch (e) { setNotice({ severity: 'error', text: message(e) }) }
    finally { setBusy(null) }
  }
  return <Paper variant="outlined" sx={panel}><Stack spacing={2}>
    <Typography variant="h6">{unit.name}</Typography>
    <Typography variant="body2" color="text.secondary">Set how strongly grades in this subject contribute to each skill. Zero means no contribution; one means full weight.</Typography>
    {notice && <Alert severity={notice.severity}>{notice.text}</Alert>}
    {mappings.error && <Alert severity="error" action={<Button onClick={mappings.reload}>Retry</Button>}>{mappings.error}</Alert>}
    {(!mappings.data || mappings.loading) && !mappings.error && <Typography>Loading subject weights…</Typography>}
    {mappings.data && !mappings.error && skills.map(skill => {
      const existing = mappings.data.find(m => m.skillId === skill.id)
      const raw = values[skill.id] ?? String(existing?.weight ?? '0')
      const valid = raw.trim() !== '' && Number.isFinite(Number(raw)) && Number(raw) >= 0 && Number(raw) <= 1
      return <Stack key={skill.id} direction={{ xs: 'column', sm: 'row' }} spacing={1.5} sx={{ alignItems: { sm: 'center' } }}>
        <Typography sx={{ flex: 1 }}>{skill.name}</Typography>
        <TextField type="number" size="small" label={`${skill.name} weight`} value={raw}
          onChange={e => setValues(prev => ({ ...prev, [skill.id]: e.target.value }))}
          slotProps={{ htmlInput: { min: 0, max: 1, step: 0.1 } }} sx={{ width: { sm: 160 } }} />
        <Button variant="outlined" disabled={!valid || busy !== null || mappings.loading} onClick={() => save(skill, raw)}>Save</Button>
      </Stack>
    })}
  </Stack></Paper>
}

function CoursePanel({ course, units, isAdmin }) {
  const catalogue = useFetch(() => axiosClient.get(`/courses/${course.id}/skills`), [course.id])
  const [names, setNames] = useState(Array(8).fill(''))
  const [unitId, setUnitId] = useState('')
  const [saving, setSaving] = useState(false)
  const [notice, setNotice] = useState(null)
  const entries = catalogue.data || []
  const clean = names.map(name => name.trim())
  const valid = clean.every(name => name.length > 0 && name.length <= 100) && new Set(clean.map(name => name.toLowerCase())).size === 8
  const selectedUnit = units.find(unit => String(unit.id) === unitId)
  async function publish() {
    if (!valid || saving) return
    if (!window.confirm(`Publish the eight competencies for ${course.name}? Published catalogues cannot be replaced without an evidence migration.`)) return
    setSaving(true); setNotice(null)
    try {
      await axiosClient.put(`/academic-admin/courses/${course.id}/skills`, { names: clean })
      setNotice({ severity: 'success', text: 'Course catalogue published.' }); catalogue.reload()
    } catch (e) { setNotice({ severity: 'error', text: message(e) }) }
    finally { setSaving(false) }
  }
  return <Stack spacing={2}>
    {notice && <Alert severity={notice.severity}>{notice.text}</Alert>}
    {catalogue.error && <Alert severity="error" action={<Button onClick={catalogue.reload}>Retry</Button>}>{catalogue.error}</Alert>}
    {(!catalogue.data || catalogue.loading) && !catalogue.error && <Typography>Loading competency catalogue…</Typography>}
    {catalogue.data && !catalogue.error && <Paper variant="outlined" sx={panel}><Stack spacing={2}>
      <Typography variant="h6">{course.name} — competency catalogue</Typography>
      {entries.length === 8 ? <><Alert severity="success">Eight published competencies</Alert>
        <Box component="ol" sx={{ pl: 3, m: 0 }}>{entries.map(s => <li key={s.id}>{s.name}</li>)}</Box></> : isAdmin && entries.length === 0 ? <>
        <Typography color="text.secondary">Define eight distinct competencies relevant to this degree. A published catalogue protects the meaning of recorded scores.</Typography>
        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 2 }}>
          {names.map((name, i) => <TextField key={i} label={`Competency ${i + 1}`} value={name} onChange={e => setNames(previous => previous.map((v, j) => i === j ? e.target.value : v))} slotProps={{ htmlInput: { maxLength: 100 } }} />)}
        </Box>
        <Button variant="contained" disabled={!valid || saving || catalogue.loading} onClick={publish}>Publish eight competencies</Button>
      </> : <Alert severity="warning">This course needs an administrator to configure exactly eight competencies.</Alert>}
    </Stack></Paper>}
    {entries.length === 8 && !catalogue.loading && !catalogue.error && <>
      <TextField select label="Curricular unit to configure" value={unitId} onChange={e => setUnitId(e.target.value)}>
        <MenuItem value="">Choose a unit</MenuItem>{units.map(unit => <MenuItem key={unit.id} value={String(unit.id)}>{unit.name}</MenuItem>)}
      </TextField>
      {!units.length && <Alert severity="info">There are no available curricular units for this course. Check teaching assignments.</Alert>}
      {selectedUnit && <UnitWeights key={selectedUnit.id} unit={selectedUnit} skills={entries} />}
    </>}
  </Stack>
}

export default function CourseSkillManagement() {
  const { user } = useCurrentUser()
  const courses = useFetch(getCourses)
  const units = useFetch(getUnits)
  const [courseId, setCourseId] = useState('')
  const selected = (courses.data || []).find(c => String(c.id) === courseId)
  const available = (units.data || []).filter(u => String(u.course?.id) === courseId)
  const isAdmin = user.role === 'ADMIN'
  return <Stack spacing={2.5} sx={{ maxWidth: 950, mx: 'auto' }}>
    <Typography variant="overline" color="primary.dark">Academic structure / Competencies</Typography>
    <Typography variant="h4" component="h2">Course competencies</Typography>
    <Typography color="text.secondary">Each degree has its own eight skills. Configure the skill contributions of curricular units to the matching algorithm.</Typography>
    <Button component={Link} to={isAdmin ? '/admin/academics' : '/students'} sx={{ alignSelf: 'flex-start' }}>Back</Button>
    {(courses.error || units.error) && <Alert severity="error" action={<Button onClick={() => { courses.reload(); units.reload() }}>Retry</Button>}>{courses.error || units.error}</Alert>}
    {(courses.loading || units.loading) && <Typography>Loading academic structure…</Typography>}
    {!courses.error && !units.error && courses.data && units.data && <>
      <TextField select label="Degree / course" value={courseId} onChange={e => setCourseId(e.target.value)}>
        <MenuItem value="">Choose a course</MenuItem>{courses.data.map(course => <MenuItem key={course.id} value={String(course.id)}>{course.name}</MenuItem>)}
      </TextField>
      {courses.data.length === 0 && <Alert severity="info">No courses available. Ask an administrator to check course and teaching assignments.</Alert>}
      {selected && <CoursePanel key={selected.id} course={selected} units={available} isAdmin={isAdmin} />}
    </>}
  </Stack>
}
