import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert, Avatar, Box, Button, Chip, Divider, Paper, Stack, TextField, Typography } from '@mui/material'
import { useFetch } from '../hooks/useFetch'
import { getMyActivities, getGroupMessages, sendGroupMessage } from '../api/workspaceApi'
import PageSkeleton from '../components/ui/PageSkeleton'
import ErrorState from '../components/ui/ErrorState'

const messageError = e => e.response?.data?.message || e.message || 'Request failed'
const initials = name => (name || '?').trim().split(/\s+/).slice(0, 2).map(s => s[0]).join('').toUpperCase()
const formatTime = value => {
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? '' : date.toLocaleString()
}

// Only the expanded conversation is polled. Stop and clear it if membership is revoked.
function GroupChat({ groupId }) {
  const [conversation, setConversation] = useState(null)
  const [error, setError] = useState(null)
  const [sendError, setSendError] = useState(null)
  const [body, setBody] = useState('')
  const [saving, setSaving] = useState(false)
  const [revision, setRevision] = useState(0)
  const sending = useRef(false)
  useEffect(() => {
    const controller = new AbortController()
    let timer
    let stopped = false
    async function load() {
      try {
        const { data } = await getGroupMessages(groupId, controller.signal)
        if (stopped) return
        setConversation(data); setError(null)
      } catch (e) {
        if (stopped) return
        setError(messageError(e))
        if ([401, 403, 404].includes(e.response?.status)) {
          setConversation(null)
          return
        }
      }
      if (!stopped) timer = setTimeout(() => { void load() }, 4000)
    }
    void load()
    return () => { stopped = true; clearTimeout(timer); controller.abort() }
  }, [groupId, revision])

  async function send(e) {
    e.preventDefault()
    const text = body.trim()
    if (!text || text.length > 2000 || !conversation || conversation.completed || error || sending.current) return
    sending.current = true; setSaving(true); setSendError(null)
    try {
      await sendGroupMessage(groupId, text)
      setBody(''); setRevision(n => n + 1)
    } catch (e) {
      setSendError(messageError(e))
      if ([401, 403, 404].includes(e.response?.status)) setConversation(null)
      setRevision(n => n + 1)
    } finally { sending.current = false; setSaving(false) }
  }
  return <Stack spacing={1.5} sx={{ borderTop: 1, borderColor: 'divider', pt: 2 }}>
    <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between' }}>
      <Typography fontWeight={600}>Group conversation</Typography>
      <Button size="small" onClick={() => setRevision(n => n + 1)}>Refresh</Button>
    </Stack>
    <Typography variant="caption" color="text.secondary">Latest 100 messages · refreshes every 4 seconds · current group members only.</Typography>
    {error && <Alert severity="error">{error}</Alert>}
    {!conversation && !error && <Typography role="status">Loading messages…</Typography>}
    {conversation && <>
      {conversation.completed && <Alert severity="info">This project is completed. The conversation is read-only.</Alert>}
      <Stack role="log" aria-label="Group messages" aria-live="polite" spacing={1} sx={{ maxHeight: 340, overflowY: 'auto', p: 1, bgcolor: 'action.hover', borderRadius: 1 }}>
        {conversation.messages.length === 0 && <Typography variant="body2" color="text.secondary">No messages yet. Introduce yourself!</Typography>}
        {conversation.messages.map(m => <Box key={m.id} sx={{ alignSelf: m.self ? 'flex-end' : 'flex-start', maxWidth: '90%', bgcolor: m.self ? 'action.selected' : 'background.paper', p: 1.25, border: 1, borderColor: 'divider', borderRadius: 1.5 }}>
          <Typography variant="caption" fontWeight={600}>{m.self ? 'You' : m.senderName} · {formatTime(m.sentAt)}</Typography>
          <Typography variant="body2" sx={{ whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}>{m.body}</Typography>
        </Box>)}
      </Stack>
      {!conversation.completed && <Box component="form" onSubmit={send} sx={{ p: 0, border: 0 }}>
        <Stack spacing={1}>
          <TextField label="Message" value={body} onChange={e => setBody(e.target.value)} multiline minRows={2} maxRows={5} fullWidth slotProps={{ htmlInput: { maxLength: 2000 } }} helperText={`${body.length}/2000`} disabled={saving || Boolean(error)} />
          {sendError && <Alert severity="error">{sendError}</Alert>}
          <Button type="submit" variant="contained" sx={{ alignSelf: 'flex-end' }} disabled={saving || !body.trim() || Boolean(error)}>{saving ? 'Sending…' : 'Send message'}</Button>
        </Stack>
      </Box>}
    </>}
  </Stack>
}

function ProjectCard({ activity, expanded, onToggle }) {
  const assigned = activity.groupId != null
  return <Paper variant="outlined" sx={{ p: { xs: 2, sm: 2.5 }, minWidth: 0 }}>
    <Stack spacing={2}>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1} sx={{ alignItems: { sm: 'flex-start' }, justifyContent: 'space-between' }}>
        <Box sx={{ minWidth: 0 }}>
          <Typography variant="h6" component="h4" sx={{ overflowWrap: 'anywhere' }}>{activity.name}</Typography>
          <Typography variant="caption" color="text.secondary">{activity.courseUnitName || 'Unclassified project'} · {formatTime(activity.createdAt)}</Typography>
        </Box>
        <Chip size="small" label={activity.completedAt ? 'Completed' : 'Active'} color={activity.completedAt ? 'default' : 'success'} sx={{ alignSelf: 'flex-start' }} />
      </Stack>
      {assigned ? <>
        <Divider />
        <Typography fontWeight={600}>Group {activity.groupNumber} · {activity.teammates.length} members</Typography>
        <Stack direction="row" useFlexGap spacing={2} sx={{ flexWrap: 'wrap' }}>
          {activity.teammates.map(m => <Stack key={m.studentId} direction="row" spacing={1} sx={{ alignItems: 'center', minWidth: 0 }}>
            <Avatar sx={{ width: 34, height: 34, fontSize: 13, bgcolor: m.self ? 'primary.main' : 'text.secondary' }}>{initials(m.name)}</Avatar>
            <Typography variant="body2" sx={{ overflowWrap: 'anywhere' }}>{m.name}{m.self ? ' (you)' : ''}</Typography>
          </Stack>)}
        </Stack>
        <Button variant={expanded ? 'outlined' : 'contained'} onClick={onToggle} aria-expanded={expanded} sx={{ alignSelf: 'flex-start' }}>{expanded ? 'Close conversation' : activity.completedAt ? 'Read group chat' : 'Open group chat'}</Button>
        {expanded && <GroupChat key={activity.groupId} groupId={activity.groupId} />}
      </> : <Alert severity="warning">You were not assigned to a group. {activity.exclusionReason || 'Contact your teacher for more information.'}</Alert>}
    </Stack>
  </Paper>
}

export default function StudentWorkspace() {
  const workspace = useFetch(getMyActivities)
  const [openGroup, setOpenGroup] = useState(null)
  if (workspace.error) return <ErrorState message={workspace.error} onRetry={workspace.reload} />
  if (!workspace.data) return <PageSkeleton label="Loading activities" />
  const { courseName, units, activities } = workspace.data
  const grouped = units.map(unit => ({ ...unit, activities: activities.filter(a => a.courseUnitId === unit.id) }))
  const unitIds = new Set(units.map(u => u.id))
  const other = activities.filter(a => !unitIds.has(a.courseUnitId))
  const renderProject = a => <ProjectCard key={a.formationId} activity={a} expanded={a.groupId != null && openGroup === a.groupId} onToggle={() => setOpenGroup(g => g === a.groupId ? null : a.groupId)} />
  return <Stack spacing={3} sx={{ maxWidth: 1100, mx: 'auto', minWidth: 0 }}>
    <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ justifyContent: 'space-between' }}>
      <Box>
        <Typography variant="overline" color="primary.dark">Student workspace / Academic collaboration</Typography>
        <Typography variant="h4" component="h2">My activities</Typography>
        <Typography color="text.secondary">{courseName || 'No degree assigned'}</Typography>
      </Box>
      <Stack direction="row" spacing={1} useFlexGap sx={{ alignItems: 'center', flexWrap: 'wrap' }}>
        <Button component={Link} to="/me/profile" variant="outlined">My profile / onboarding</Button>
        <Button onClick={workspace.reload} disabled={workspace.loading}>Refresh</Button>
      </Stack>
    </Stack>
    <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', sm: 'repeat(3, minmax(0, 1fr))' }, gap: 1.5 }}>
      {[[units.length, 'Degree curricular units'], [activities.filter(a => !a.completedAt).length, 'Active activities'], [activities.filter(a => a.groupId != null && !a.completedAt).length, 'Active group assignments']].map(([n, label]) => <Paper key={label} variant="outlined" sx={{ p: 2.5, borderTop: 3, borderTopColor: 'primary.main' }}><Typography variant="h4" color="primary.dark">{n}</Typography><Typography variant="body2" color="text.secondary">{label}</Typography></Paper>)}
    </Box>
    {!courseName && <Alert severity="info">An administrator must enroll you in a degree before its curricular units appear.</Alert>}
    {courseName && <Typography variant="body2" color="text.secondary">These are the units in your degree, not a confirmed individual semester timetable. Projects appear when groups have been generated.</Typography>}
    {grouped.map(unit => <Stack key={unit.id} spacing={1.5} component="section">
      <Typography variant="h6" component="h3">{unit.name}</Typography>
      {unit.activities.length ? unit.activities.map(renderProject) : <Paper variant="outlined" sx={{ p: 2 }}><Typography variant="body2" color="text.secondary">No group activities assigned to you in this unit.</Typography></Paper>}
    </Stack>)}
    {other.length > 0 && <Stack spacing={1.5} component="section"><Typography variant="h6" component="h3">Other or unclassified projects</Typography>{other.map(renderProject)}</Stack>}
    {!activities.length && <Alert severity="info">You have no generated group assignments yet. Check back after your teacher publishes groups.</Alert>}
  </Stack>
}
