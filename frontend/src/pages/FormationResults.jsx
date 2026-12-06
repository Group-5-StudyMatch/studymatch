import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { Alert, Box, Button, Divider, Paper, Stack, Typography } from '@mui/material'
import { buildFormationReport, formatScore } from '../utils/formationResults'
import { formatDateTime } from '../utils/formationHistory'

const number = value => String(value).padStart(2, '0')
const panel = { p: { xs: 2, sm: 3 }, minWidth: 0, borderRadius: '8px' }
const wrap = { overflowWrap: 'anywhere' }

function Metric({ label, value, detail }) {
  return <Box sx={{ minWidth: 0 }}>
    <Typography variant="caption" color="text.secondary">{label}</Typography>
    <Typography variant="h4" color="primary.dark" sx={{ mt: 0.5, fontVariantNumeric: 'tabular-nums' }}>{value}</Typography>
    {detail && <Typography variant="caption" color="text.secondary">{detail}</Typography>}
  </Box>
}

function StudentName({ student }) {
  return <Box sx={{ minWidth: 0 }}>
    {student.known ? <Typography component={Link} to={`/students/${student.id}/profile`} target="_blank" rel="noopener noreferrer" title="Open student profile in a new tab" variant="body2" sx={{ ...wrap, color: 'primary.dark', fontWeight: 600, textDecoration: 'none', '&:hover': { textDecoration: 'underline' } }}>{student.name}</Typography> : <Typography variant="body2" sx={wrap}>{student.name}</Typography>}
    {student.institutionalNumber != null && <Typography variant="caption" display="block" color="text.secondary" sx={{ ...wrap, display: 'block' }}>{student.institutionalNumber}</Typography>}
  </Box>
}

function CoverageRow({ skill, group }) {
  const noEvidence = skill.documentedScore === null
  return <Box sx={{ py: 1.5, borderBottom: 1, borderColor: 'divider', '&:last-child': { borderBottom: 0 } }}>
    <Stack direction="row" spacing={1} sx={{ justifyContent: 'space-between', alignItems: 'baseline' }}>
      <Typography variant="body2" fontWeight={600} sx={wrap}>{skill.name}</Typography>
      <Typography variant="body2" fontWeight={600} color={skill.weak ? 'warning.main' : 'text.primary'} sx={{ flexShrink: 0, fontVariantNumeric: 'tabular-nums' }}>{formatScore(skill.documentedScore)}</Typography>
    </Stack>
    <Box role="img" aria-label={`${skill.name}: ${noEvidence ? 'no documented score' : formatScore(skill.documentedScore)}${group.threshold !== null ? `, threshold ${formatScore(group.threshold)}` : ''}`} sx={{ position: 'relative', height: 8, bgcolor: 'action.hover', my: 1 }}>
      {!noEvidence && <Box sx={{ width: `${skill.documentedScore * 100}%`, height: '100%', bgcolor: skill.weak ? 'warning.main' : 'primary.main' }} />}
      {group.threshold !== null && <Box sx={{ position: 'absolute', top: -2, bottom: -2, left: `${group.threshold * 100}%`, borderLeft: '1px dashed', borderColor: 'text.secondary' }} />}
    </Box>
    <Stack spacing={0.4}>
      <Typography variant="caption" color={skill.weak ? 'warning.main' : 'text.secondary'}>
        {noEvidence ? 'No documented score' : skill.weak === true ? 'Below coverage threshold' : skill.weak === false ? 'Reaches coverage threshold' : 'Coverage status unavailable'}
        {noEvidence && skill.modelScore !== null ? ` · Matching value ${formatScore(skill.modelScore)}` : ''}
        {skill.missing !== null ? ` · ${skill.missing}/${group.members.length} members without evidence` : ''}
      </Typography>
      {skill.contributors.length > 0 && <Typography variant="caption" color="text.secondary" sx={wrap}>Strongest documented: {skill.contributors.map(student => student.name).join(', ')}</Typography>}
    </Stack>
  </Box>
}

function GroupDetail({ group }) {
  return <Paper variant="outlined" component="section" aria-labelledby="formation-group-heading" sx={panel}>
    <Stack spacing={2}>
      <Stack direction="row" spacing={1} sx={{ justifyContent: 'space-between', alignItems: 'center' }}>
        <Box><Typography variant="overline" color="text.secondary">Formation / Group {number(group.number)}</Typography><Typography id="formation-group-heading" variant="h5" component="h3">Group {number(group.number)}</Typography></Box>
        <Metric label="Matching score" value={formatScore(group.score)} />
      </Stack>
      <Divider />
      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr 1fr', sm: 'repeat(3, minmax(0, 1fr))' }, gap: 2 }}>
        <Metric label="Coverage" value={formatScore(group.coverage)} />
        <Metric label="Similarity" value={formatScore(group.similarity)} />
        <Metric label="Below threshold" value={group.weakCount === null ? '—' : `${group.weakCount}/${group.competencies.length}`} />
      </Box>
      <Divider />
      <Typography variant="h6" component="h4">Group members ({group.members.length})</Typography>
      <Box component="ul" sx={{ listStyle: 'none', p: 0, m: 0, display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr' }, gap: 1.5 }}>
        {group.members.map(student => <Box component="li" key={student.id} sx={{ borderLeft: '2px solid', borderColor: 'divider', pl: 1.5 }}><StudentName student={student} /></Box>)}
      </Box>
      <Divider />
      <Typography variant="h6" component="h4">Competency coverage</Typography>
      {group.competencies.length ? <>
        <Typography variant="body2" color="text.secondary">Highest documented score in each competency. {group.threshold !== null ? `The dashed marker indicates the ${formatScore(group.threshold)} matching threshold.` : ''} Percentages are rounded for display.</Typography>
        <Box>{group.competencies.map((skill, i) => <CoverageRow key={`${skill.index}-${i}`} skill={skill} group={group} />)}</Box>
        {group.weakCount > 0 && <Alert severity="warning">{group.weakCount} {group.weakCount === 1 ? 'competency is' : 'competencies are'} below the matching threshold. Review the missing evidence before interpreting these as areas of low ability.</Alert>}
      </> : <Alert severity="info">Detailed competency explanations were not returned by the server.</Alert>}
      <Divider />
      <Typography variant="h6" component="h4">How to interpret this group</Typography>
      <Typography variant="body2" color="text.secondary" sx={wrap}>{group.summary || 'The matching service did not provide an explanation for this group.'}</Typography>
    </Stack>
  </Paper>
}

// `saved` is true when the result was loaded from the formation history.
export default function FormationResults({ result, participants, onNewFormation, saved = false }) {
  const report = buildFormationReport(result, participants)
  const [selectedGroup, setSelectedGroup] = useState(0)
  const group = report.groups[selectedGroup]
  const heading = useRef(null)
  useEffect(() => { heading.current?.focus() }, [])
  return <Stack spacing={2.5} sx={{ maxWidth: 1120, mx: 'auto', minWidth: 0 }}>
    <Box>
      <Typography variant="overline" color="primary.dark" sx={{ letterSpacing: '0.1em' }}>Academic collaboration / Formation report</Typography>
      <Typography variant="h4" component="h2" tabIndex={-1} ref={heading} sx={{ mt: 0.5, overflowWrap: 'anywhere' }}>{result.name || 'Formation results'}</Typography>
      {result.createdAt && <Typography variant="caption" color="text.secondary">Created {formatDateTime(result.createdAt)}</Typography>}
      <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>{report.strategy} strategy · {report.scoreLabel}. Review the composition and evidence before using the groups.</Typography>
    </Box>
    <Paper variant="outlined" sx={{ ...panel, borderTop: '3px solid', borderTopColor: 'primary.dark' }}>
      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr 1fr', md: 'repeat(4, minmax(0, 1fr))' }, gap: 2.5 }}>
        <Metric label="Overall matching score" value={report.groups.length ? formatScore(report.overall) : '—'} detail="Mean of group scores" />
        <Metric label="Groups formed" value={report.groups.length} />
        <Metric label="Students assigned" value={report.assigned} />
        <Metric label="Excluded students" value={report.exclusionDataAvailable ? report.exclusions.length : '—'} />
      </Box>
    </Paper>
        <Typography variant="caption" color="text.secondary">{saved ? 'This saved formation was loaded from the formation history; the matching was not run again. Competency explanations are calculated using current student data; saved matching scores reflect the last generation or adjustment.' : 'This report uses the current generation response. Leaving or refreshing this screen discards the current view. Student profile links open in a new tab.'} {saved && 'Student profile links open in a new tab.'}</Typography>
    {group ? <Box sx={{ display: 'grid', gridTemplateColumns: { xs: 'minmax(0, 1fr)', lg: '230px minmax(0, 1fr)' }, alignItems: 'start', gap: 2 }}>
      <Paper variant="outlined" sx={{ ...panel, p: 2 }}>
        <Typography variant="overline" color="text.secondary">Group index</Typography>
        <Box aria-label="Select a group to review" sx={{ maxHeight: 420, overflowY: 'auto' }}>
          {report.groups.map((item, index) => <Button key={item.number} fullWidth onClick={() => setSelectedGroup(index)} aria-pressed={index === selectedGroup} sx={{ justifyContent: 'space-between', textAlign: 'left', py: 1.5, px: 1, borderBottom: '1px solid', borderColor: 'divider', borderRadius: 0, bgcolor: index === selectedGroup ? 'action.selected' : 'transparent', '&:hover': { bgcolor: 'action.hover' } }}>
            <Box><Typography variant="body2" fontWeight={600}>Group {number(item.number)}</Typography><Typography variant="caption" color="text.secondary">{item.members.length} members</Typography></Box>
            <Typography variant="body2" fontWeight={600}>{formatScore(item.score)}</Typography>
          </Button>)}
        </Box>
      </Paper>
      <GroupDetail group={group} />
    </Box> : <Alert severity="info">No groups were returned for this formation.</Alert>}
    <Paper variant="outlined" component="section" aria-labelledby="exclusions-heading" sx={panel}>
      <Stack spacing={1.5}>
        <Typography variant="h6" component="h3" id="exclusions-heading">Excluded participants</Typography>
        {!report.exclusionDataAvailable ? <Typography variant="body2" color="text.secondary">Exclusion information was not returned by the server.</Typography> : !report.exclusions.length ? <Typography variant="body2" color="text.secondary">No participants were reported as excluded.</Typography> : report.exclusions.map(student => <Box key={student.id} sx={{ py: 1, borderTop: 1, borderColor: 'divider' }}><StudentName student={student} /><Typography variant="body2" color="text.secondary" sx={{ mt: 0.5, ...wrap }}>{student.reason}</Typography></Box>)}
      </Stack>
    </Paper>
    <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1} sx={{ justifyContent: 'flex-end' }}>
      <Button component={Link} to="/formations" variant="outlined">Return to formations</Button>
      <Button onClick={onNewFormation} variant="contained">Start another formation</Button>
    </Stack>
  </Stack>
}
