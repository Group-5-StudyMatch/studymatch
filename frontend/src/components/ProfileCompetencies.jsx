import { Alert, Box, Divider, LinearProgress, Paper, Stack, Typography } from '@mui/material'
import CompetencyMap from './CompetencyMap'
import StatusChip from './ui/StatusChip'

const pct = (score) => `${Math.round(score * 100)}%`

function evidence(skill) {
  if (skill.score === null) return { label: 'No evidence', color: 'divider', chip: 'warning' }
  if (skill.source === 'ACADEMIC') return { label: 'Academic records', color: 'primary.main', chip: 'academic' }
  if (skill.source === 'SELF_ASSESSMENT') return { label: 'Self-assessment', color: '#64748B', chip: 'coldStart' }
  return { label: 'Source not recorded', color: '#64748B', chip: 'warning' }
}

function RecordRow({ skill }) {
  const known = skill.score !== null
  const source = evidence(skill)
  return (
    <Box component="li" sx={{
      display: 'grid', gridTemplateColumns: 'minmax(0, 1fr) minmax(88px, 36%)',
      gap: 2, alignItems: 'center', py: 1.35,
      borderBottom: 1, borderColor: 'divider', '&:last-child': { borderBottom: 0 },
    }}>
      <Box sx={{ minWidth: 0 }}>
        <Typography variant="body2" sx={{ fontWeight: 600, overflowWrap: 'anywhere' }}>
          {skill.skillName}
        </Typography>
        <Box sx={{ mt: 0.5 }}>
          <StatusChip variant={source.chip} label={source.label} />
        </Box>
      </Box>
      <Box>
        <Typography variant="body2"
          sx={{ fontWeight: 600, color: known ? 'text.primary' : 'text.secondary', textAlign: 'right', mb: 0.7, fontVariantNumeric: 'tabular-nums' }}>
          {known ? pct(skill.score) : '—'}
        </Typography>
        {known ? (
          <LinearProgress variant="determinate" value={skill.score * 100}
            aria-label={`${skill.skillName}: ${pct(skill.score)}`}
            sx={{
              height: 5, borderRadius: 0, bgcolor: 'action.hover',
              '& .MuiLinearProgress-bar': { bgcolor: source.color, borderRadius: 0, transition: 'none' }
            }} />
        ) : (
          <Box aria-hidden="true" sx={{ height: 5, border: '1px dashed', borderColor: 'divider' }} />
        )}
      </Box>
    </Box>
  )
}

export default function ProfileCompetencies({ competencies }) {
  const skills = competencies.map((skill) => ({
    ...skill,
    score: Number.isFinite(skill.score) && skill.score >= 0 && skill.score <= 1
      ? skill.score : null,
  }))
  const known = skills.filter((skill) => skill.score !== null)
  const missing = skills.filter((skill) => skill.score === null)
  const academic = known.filter((skill) => skill.source === 'ACADEMIC').length
  const self = known.filter((skill) => skill.source === 'SELF_ASSESSMENT').length
  const other = known.length - academic - self
  const highest = known.length ? Math.max(...known.map((skill) => skill.score)) : null
  const lowest = known.length ? Math.min(...known.map((skill) => skill.score)) : null
  const namesAt = (score) => known.filter((skill) => skill.score === score)
    .map((skill) => skill.skillName).join(', ')

  if (!skills.length) {
    return <Alert severity="info">No competency records were returned for this student.</Alert>
  }

  return (
    <Stack spacing={2.5}>
      {skills.length !== 8 && (
        <Alert severity="warning">Expected eight competencies, but received {skills.length}.
          The profile below only represents the records returned by the API.</Alert>
      )}
      <Paper variant="outlined" component="section" aria-labelledby="evidence-heading"
        sx={{ p: { xs: 2, sm: 3 }, borderRadius: '8px' }}>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1} sx={{ justifyContent: 'space-between', alignItems: { sm: 'baseline' } }}>
          <Typography id="evidence-heading" component="h3" variant="h6" sx={{ m: 0 }}>
            Competency evidence
          </Typography>
          <Typography variant="body2" sx={{ color: 'text.secondary' }}>
            <Box component="span" sx={{ color: 'primary.dark', fontWeight: 700, fontVariantNumeric: 'tabular-nums' }}>
              {known.length} of {skills.length}
            </Box>{' '}skills documented
          </Typography>
        </Stack>
        <Box aria-hidden="true" sx={{ display: 'flex', gap: 0.5, my: 2 }}>
          {skills.map((skill) => (
            <Box key={skill.skillId} sx={{
              flex: 1, height: 6,
              bgcolor: skill.score === null ? 'transparent' : evidence(skill).color,
              border: skill.score === null ? '1px dashed' : 0, borderColor: 'divider'
            }} />
          ))}
        </Box>
        <Stack direction="row" useFlexGap spacing={2} sx={{ flexWrap: 'wrap' }}>
          {[
            { count: academic, label: 'academic', color: 'primary.main' },
            { count: self, label: 'self-assessed', color: '#64748B' },
            ...(other ? [{ count: other, label: 'source unspecified', color: '#64748B' }] : []),
            { count: missing.length, label: 'without evidence', color: 'divider' },
          ].map(({ count, label, color }) => (
            <Stack key={label} direction="row" spacing={0.75} sx={{ alignItems: 'center' }}>
              <Box aria-hidden="true" sx={{ width: 8, height: 8, bgcolor: color }} />
              <Typography variant="body2" sx={{ color: 'text.secondary' }}>{count} {label}</Typography>
            </Stack>
          ))}
        </Stack>
      </Paper>

      <Paper variant="outlined" component="section" aria-labelledby="landscape-heading"
        sx={{ borderRadius: '8px', overflow: 'hidden' }}>
        <Box sx={{ p: { xs: 2, sm: 3 } }}>
          <Typography id="landscape-heading" variant="h6" component="h3" sx={{ m: 0 }}>
            Competency landscape
          </Typography>
          <Typography variant="body2" sx={{ color: 'text.secondary', mt: 0.5 }}>
            A map of the available evidence, on a normalized scale from 0 to 100%.
          </Typography>
        </Box>
        <Divider />
        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', lg: 'minmax(0, 0.95fr) minmax(0, 1.05fr)' } }}>
          <Box sx={{ p: { xs: 2, sm: 3 }, minWidth: 0, display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
            <CompetencyMap skills={skills} />
            {!known.length && <Typography variant="body2" sx={{ color: 'text.secondary', mt: 2 }}>
              No scores are available yet. The map will develop as evidence is added.
            </Typography>}
          </Box>
          <Box sx={{
            px: { xs: 2, sm: 3 }, pt: 2, pb: 1, minWidth: 0,
            borderTop: { xs: '1px solid', lg: 'none' }, borderLeft: { xs: 'none', lg: '1px solid' },
            borderColor: 'divider'
          }}>
            <Typography variant="subtitle2" component="h4" sx={{ color: 'primary.dark', fontWeight: 600, mb: 0.5 }}>
              Competency record
            </Typography>
            <Box component="ol" sx={{ listStyle: 'none', m: 0, p: 0 }}>
              {skills.map((skill) => <RecordRow key={skill.skillId} skill={skill} />)}
            </Box>
          </Box>
        </Box>
      </Paper>

      <Paper variant="outlined" component="section" aria-labelledby="observations-heading"
        sx={{ borderRadius: '8px', p: { xs: 2, sm: 3 } }}>
        <Typography id="observations-heading" variant="h6" component="h3" sx={{ m: 0, mb: 2 }}>
          Profile observations
        </Typography>
        <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, minmax(0, 1fr))' }, gap: 3 }}>
          <Box>
            <Typography variant="body2" sx={{ color: 'text.secondary', mb: 0.75 }}>Highest documented score</Typography>
            {highest === null ? (
              <Typography variant="body2">Not enough evidence yet.</Typography>
            ) : (
              <>
                <Typography variant="h5" sx={{ color: 'primary.dark', fontVariantNumeric: 'tabular-nums' }}>{pct(highest)}</Typography>
                <Typography variant="body2" sx={{ fontWeight: 600, mt: 0.5 }}>{namesAt(highest)}</Typography>
                {lowest !== highest && <Typography variant="body2" sx={{ color: 'text.secondary', mt: 1 }}>
                  Lowest documented: {namesAt(lowest)} ({pct(lowest)}).
                </Typography>}
              </>
            )}
          </Box>
          <Box>
            <Typography variant="body2" sx={{ color: 'text.secondary', mb: 0.75 }}>Missing evidence</Typography>
            <Typography variant="body2" sx={{ fontWeight: 600, mb: 0.5 }}>
              {missing.length ? missing.map((skill) => skill.skillName).join(', ') : 'Every returned competency has evidence.'}
            </Typography>
            <Typography variant="body2" sx={{ color: 'text.secondary' }}>
              {missing.length ? 'These skills are not yet assessed. Missing information is not a low score.' : 'Coverage describes the availability of evidence, not mastery.'}
            </Typography>
          </Box>
        </Box>
        <Divider sx={{ my: 2 }} />
        <Typography variant="body2" sx={{ color: 'text.secondary' }}>
          Scores describe individual competencies, not an overall academic grade. Academic evidence takes precedence over self-assessment.
        </Typography>
      </Paper>
    </Stack>
  )
}
