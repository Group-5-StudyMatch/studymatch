import { useMemo, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Alert, Box, Button, Checkbox, CircularProgress, Divider, FormControlLabel,
  Paper, Radio, RadioGroup, Stack, TextField, Typography,
} from '@mui/material'
import { useFetch } from '../hooks/useFetch'
import { getStudents } from '../api/studentApi'
import { generateFormation } from '../api/formationApi'
import { estimateGroupSizes, filterFormationStudents } from '../utils/formationWizard'

const STEPS = ['Participants', 'Matching strategy', 'Review']
const STRATEGIES = [
  { value: 'COMPLEMENTARY', title: 'Complementary', description: 'Combine different strengths to maximize competency coverage within each group.', objective: 'Maximize coverage' },
  { value: 'SIMILAR', title: 'Similar', description: 'Bring together students with comparable competency profiles and levels of preparation.', objective: 'Minimize differences' },
]
const fieldSx = { '& .MuiOutlinedInput-notchedOutline': { background: 'transparent' } }

export default function FormationWizard() {
  const { data, error, loading, reload } = useFetch(getStudents)
  const students = useMemo(() => Array.isArray(data) ? data : [], [data])
  const [step, setStep] = useState(0)
  const [query, setQuery] = useState('')
  const [selected, setSelected] = useState([])
  const [strategy, setStrategy] = useState('COMPLEMENTARY')
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState(null)
  const [result, setResult] = useState(null)
  const heading = useRef(null)
  const inFlight = useRef(false)
  const visible = filterFormationStudents(students, query)
  const selectedSet = new Set(selected)
  const participants = students.filter((student) => selectedSet.has(student.id))
  const selectedIds = participants.map((student) => student.id)
  const allVisibleSelected = visible.length > 0 && visible.every((student) => selectedSet.has(student.id))
  const someVisibleSelected = visible.some((student) => selectedSet.has(student.id))
  const sizes = estimateGroupSizes(participants.length)
  const canContinue = participants.length >= 4 && !error && !loading && Array.isArray(data)
  const chosenStrategy = STRATEGIES.find((item) => item.value === strategy)

  function changeStep(next) {
    setStep(next)
    setSubmitError(null)
    heading.current?.focus()
  }

  function toggle(id) {
    setSelected((previous) => previous.includes(id) ? previous.filter((item) => item !== id) : [...previous, id])
  }

  function toggleVisible() {
    const visibleIds = new Set(visible.map((student) => student.id))
    setSelected((previous) => allVisibleSelected
      ? previous.filter((id) => !visibleIds.has(id))
      : [...new Set([...previous, ...visibleIds])])
  }

  async function submit() {
    if (!canContinue || inFlight.current || result) return
    inFlight.current = true
    setSubmitting(true)
    setSubmitError(null)
    try {
      const response = await generateFormation(selectedIds, strategy)
      if (!Array.isArray(response.data?.groups)) {
        throw new Error('The server returned an unexpected formation response. Check whether a formation was created before trying again.')
      }
      setResult(response.data)
    } catch (failure) {
      const status = failure.response?.status
      setSubmitError(status === 404 || status === 405
        ? 'The formation endpoint is unavailable or a selected student no longer exists. Check the backend configuration and student list.'
        : failure.response?.data?.message || failure.message || 'Could not generate the formation.')
    } finally {
      setSubmitting(false)
      inFlight.current = false
    }
  }

  return (
    <Stack spacing={2.5} sx={{ maxWidth: 1100, mx: 'auto', minWidth: 0 }}>
      <Box>
        <Typography variant="overline" color="primary.dark" sx={{ letterSpacing: '0.1em' }}>Academic collaboration / New formation</Typography>
        <Typography variant="h4" component="h2" tabIndex={-1} ref={heading} sx={{ mt: 0.5 }}>Build your groups</Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>Define the cohort, select an academic objective and review the formation before generation.</Typography>
      </Box>
      <Box component="ol" aria-label="Formation progress" sx={{ listStyle: 'none', p: 0, m: 0, display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 1 }}>
        {STEPS.map((label, index) => (
          <Box component="li" key={label} aria-current={index === step ? 'step' : undefined} sx={{ borderTop: '3px solid', borderColor: index <= step ? 'primary.main' : 'divider', pt: 1 }}>
            <Typography variant="caption" color="text.secondary">0{index + 1}</Typography>
            <Typography variant="body2" sx={{ fontWeight: index === step ? 700 : 400, overflowWrap: 'anywhere' }}>{label}</Typography>
          </Box>
        ))}
      </Box>
      {result ? (
        <Paper variant="outlined" sx={{ p: { xs: 2, sm: 3 } }}>
          <Stack spacing={2}>
            <Alert severity="success">Formation generated successfully.</Alert>
            <Typography variant="h5" component="h3">{result.groups.length} groups generated</Typography>
            <Typography variant="body2" color="text.secondary">{result.excludedStudentIds?.length ?? 0} selected students excluded by the matching service.</Typography>
            <Typography variant="body2" color="text.secondary">The detailed group results screen will be integrated separately.</Typography>
            <Box><Button component={Link} to="/formations" variant="outlined">Return to formations</Button></Box>
          </Stack>
        </Paper>
      ) : (
        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', lg: 'minmax(0, 1fr) 260px' }, alignItems: 'start', gap: 2 }}>
          <Paper variant="outlined" sx={{ p: { xs: 2, sm: 3 }, minWidth: 0, borderTop: '3px solid', borderTopColor: 'primary.dark' }}>
            <Stack spacing={2}>
              {step === 0 && <>
                <Typography variant="h5" component="h3">Select participants</Typography>
                <Typography variant="body2" color="text.secondary">Choose at least four students. Eligibility is checked by the matching service when you generate the formation.</Typography>
                {loading || (data == null && !error) ? <Stack direction="row" spacing={1} alignItems="center"><CircularProgress size={20} /><Typography role="status">Loading students…</Typography></Stack> : error || !Array.isArray(data) ? (
                  <Alert severity="error" action={<Button onClick={reload}>Retry</Button>}>{error || 'Unexpected student list response.'}</Alert>
                ) : students.length === 0 ? <Alert severity="info">There are no students available.</Alert> : <>
                  <TextField type="search" label="Search students" value={query} onChange={(event) => setQuery(event.target.value)} fullWidth size="small" sx={fieldSx} />
                  <Stack direction={{ xs: 'column', sm: 'row' }} alignItems={{ sm: 'center' }} justifyContent="space-between">
                    <FormControlLabel control={<Checkbox checked={allVisibleSelected} indeterminate={someVisibleSelected && !allVisibleSelected} onChange={toggleVisible} disabled={visible.length === 0} />} label={`Select visible (${visible.length})`} />
                    <Button size="small" disabled={!selected.length} onClick={() => setSelected([])}>Clear selection</Button>
                  </Stack>
                  <Box sx={{ maxHeight: 420, overflowY: 'auto', border: 1, borderColor: 'divider', borderRadius: 1 }}>
                    {visible.length === 0 ? <Typography sx={{ p: 2 }} color="text.secondary">No matching students.</Typography> : visible.map((student) => (
                      <Box key={student.id} sx={{ px: 1, py: 0.5, borderBottom: 1, borderColor: 'divider', '&:last-child': { borderBottom: 0 } }}>
                        <FormControlLabel sx={{ m: 0, width: '100%', '& .MuiFormControlLabel-label': { minWidth: 0, overflowWrap: 'anywhere' } }} control={<Checkbox checked={selectedSet.has(student.id)} onChange={() => toggle(student.id)} />} label={<Box component="span" sx={{ display: 'block' }}><Typography component="span" display="block" variant="body2" fontWeight={600}>{student.name}</Typography><Typography component="span" display="block" variant="caption" color="text.secondary">{student.institutionalNumber}</Typography></Box>} />
                      </Box>
                    ))}
                  </Box>
                </>}
              </>}
              {step === 1 && <>
                <Typography variant="h5" component="h3" id="strategy-heading">Choose an academic objective</Typography>
                <Typography variant="body2" color="text.secondary">The matching strategy changes how students are combined, not how their competency scores are calculated.</Typography>
                <RadioGroup aria-labelledby="strategy-heading" value={strategy} onChange={(event) => setStrategy(event.target.value)} sx={{ gap: 1.5 }}>
                  {STRATEGIES.map((item) => <Paper key={item.value} variant="outlined" sx={{ p: 1.5, borderColor: strategy === item.value ? 'primary.main' : 'divider', bgcolor: strategy === item.value ? 'action.selected' : 'background.paper' }}>
                    <FormControlLabel sx={{ m: 0, alignItems: 'flex-start', width: '100%', '& .MuiFormControlLabel-label': { minWidth: 0 } }} value={item.value} control={<Radio />} label={<Box component="span" sx={{ display: 'block', pt: 0.5 }}><Typography component="span" display="block" fontWeight={600}>{item.title}</Typography><Typography component="span" display="block" variant="caption" color="primary.dark">{item.objective}</Typography><Typography component="span" display="block" variant="body2" color="text.secondary" sx={{ mt: 0.75 }}>{item.description}</Typography></Box>} />
                  </Paper>)}
                </RadioGroup>
                <Divider />
                <Typography variant="h6" component="h4">Group policy</Typography>
                <Typography variant="body2">Automatic balanced groups of four or five students.</Typography>
                <Typography variant="caption" color="text.secondary">The current backend does not support a custom group size.</Typography>
              </>}
              {step === 2 && <>
                <Typography variant="h5" component="h3">Review formation</Typography>
                <Typography variant="body2" color="text.secondary">Confirm the selected cohort and strategy. Students without sufficient evidence may be excluded by the server.</Typography>
                <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2 }}>
                  <Box><Typography variant="caption" color="text.secondary">PARTICIPANTS</Typography><Typography variant="h5">{participants.length}</Typography></Box>
                  <Box><Typography variant="caption" color="text.secondary">STRATEGY</Typography><Typography fontWeight={600}>{chosenStrategy.title}</Typography></Box>
                </Box>
                <Divider />
                <Typography variant="h6" component="h4">Selected students</Typography>
                <Box component="ul" sx={{ pl: 2.5, m: 0, maxHeight: 220, overflowY: 'auto' }}>
                  {participants.map((student) => <Typography component="li" variant="body2" key={student.id} sx={{ py: 0.4, overflowWrap: 'anywhere' }}>{student.name} · {student.institutionalNumber}</Typography>)}
                </Box>
                {submitError && <Alert severity="error" sx={{ overflowWrap: 'anywhere' }}>{submitError}</Alert>}
              </>}
              <Divider />
              <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" spacing={1}>
                {step === 0 ? <Button component={Link} to="/formations" variant="outlined">Cancel</Button> : <Button onClick={() => changeStep(step - 1)} disabled={submitting} variant="outlined">Back</Button>}
                {step < 2 ? <Button variant="contained" disabled={!canContinue} onClick={() => changeStep(step + 1)}>Continue</Button> : <Button variant="contained" disabled={!canContinue || submitting} onClick={submit} startIcon={submitting ? <CircularProgress size={16} color="inherit" /> : undefined}>{submitting ? 'Generating…' : 'Generate formation'}</Button>}
              </Stack>
            </Stack>
          </Paper>
          <Paper variant="outlined" sx={{ p: 2.5, minWidth: 0 }}>
            <Stack spacing={1.5}>
              <Typography variant="overline" color="text.secondary">Formation brief</Typography>
              <Box><Typography variant="h4" color="primary.dark">{participants.length}</Typography><Typography variant="body2" color="text.secondary">students selected</Typography></Box>
              <Divider />
              <Typography variant="body2" fontWeight={600}>Estimated distribution</Typography>
              {sizes ? <><Typography variant="h6">{sizes.length} {sizes.length === 1 ? 'group' : 'groups'}</Typography><Typography variant="body2" sx={{ overflowWrap: 'anywhere' }}>{sizes.join(' + ')}</Typography></> : <Typography variant="body2" color="text.secondary">{participants.length < 4 ? 'Select at least four students.' : 'The selected total cannot be split into groups of four or five.'}</Typography>}
              <Typography variant="caption" color="text.secondary">Estimate assumes every selected student is eligible. The server determines the final distribution.</Typography>
              {participants.length >= 4 && !sizes && <Alert severity="warning">Generation may be rejected unless the eligible count permits balanced groups.</Alert>}
              <Divider />
              <Typography variant="body2" fontWeight={600}>Matching objective</Typography>
              <Typography variant="body2" color="text.secondary">{chosenStrategy.title}</Typography>
            </Stack>
          </Paper>
        </Box>
      )}
    </Stack>
  )
}
