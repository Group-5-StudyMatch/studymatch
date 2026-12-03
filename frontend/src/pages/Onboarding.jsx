import { useMemo, useRef, useState } from 'react'
import { Link as RouterLink, useNavigate } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  FormControl,
  FormControlLabel,
  FormLabel,
  LinearProgress,
  Link,
  Radio,
  RadioGroup,
  Skeleton,
  Stack,
  Typography,
} from '@mui/material'
import { useFetch } from '../hooks/useFetch'
import { useCurrentUser } from '../hooks/useCurrentUser'
import { useToast } from '../hooks/useToast'
import { getSkills, submitOnboarding } from '../api/onboardingApi'
import { getCompetencies } from '../api/competencyApi'

const LEVELS = [
  { value: 0, label: 'No experience' },
  { value: 1, label: 'Basic familiarity' },
  { value: 2, label: 'Some practical experience' },
  { value: 3, label: 'Extensive practical experience' },
]

// keys must match the skill names created by the backend seeder
const DESCRIPTIONS = {
  Programming: 'Writing programs, using variables, functions, loops and data structures.',
  Mathematics: 'Algebra, calculus, discrete mathematics and logical reasoning.',
  'Digital Systems': 'Logic gates, binary representation and digital circuits.',
  Electronics: 'Basic circuits, components, sensors and microcontrollers.',
  'Computer Architecture': 'Processors, memory, instruction sets and low-level computing.',
  Algorithms: 'Problem decomposition, algorithm design and computational efficiency.',
  'Development Tools': 'Git, command-line tools, IDEs and debugging.',
  Networking: 'IP addresses, network protocols and basic network configuration.',
}

const EXPECTED_SKILLS = 8
const SKILLS_PER_STEP = 4
const STEP_TITLES = ['Introduction', 'Skills (1 of 2)', 'Skills (2 of 2)', 'Review and submit']

const levelLabel = (value) => LEVELS.find((l) => l.value === value)?.label ?? ''

// translates backend error codes into plain language
function submitErrorMessage(err) {
  const status = err.response?.status
  if (status === 409) {
    return 'The questionnaire was already submitted, or this student already has grades.'
  }
  if (status === 400) return 'Please check your answers and try again.'
  if (!err.response) return 'Could not reach the server. Check your connection and try again.'
  return err.response?.data?.message || err.message
}

function LoadingSkeleton() {
  return (
    <Stack spacing={2} aria-label="Loading questionnaire">
      <Skeleton variant="rounded" height={12} />
      <Skeleton variant="rounded" height={120} />
      <Skeleton variant="rounded" height={120} />
    </Stack>
  )
}

function ErrorState({ message, onRetry, retryDisabled = false }) {
  return (
    <Alert
      severity="error"
      action={
        <Button color="inherit" size="small" onClick={onRetry} disabled={retryDisabled}>
          Retry
        </Button>
      }
    >
      {message}
    </Alert>
  )
}

function SkillQuestion({ skill, value, onChange }) {
  const labelId = `skill-label-${skill.id}`
  return (
    <Card variant="outlined">
      <CardContent>
        <FormControl>
          <FormLabel id={labelId} sx={{ color: 'text.primary', fontWeight: 600 }}>
            {skill.name}
          </FormLabel>
          {DESCRIPTIONS[skill.name] && (
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1 }}>
              {DESCRIPTIONS[skill.name]}
            </Typography>
          )}
          <RadioGroup
            aria-labelledby={labelId}
            name={`skill-${skill.id}`}
            value={value === undefined ? '' : String(value)}
            onChange={(e) => onChange(skill.id, Number(e.target.value))}
          >
            {LEVELS.map((l) => (
              <FormControlLabel
                key={l.value}
                value={String(l.value)}
                control={<Radio />}
                label={`${l.value} - ${l.label}`}
              />
            ))}
          </RadioGroup>
        </FormControl>
      </CardContent>
    </Card>
  )
}

export default function Onboarding() {
  const { user } = useCurrentUser()
  const id = String(user.studentId)
  const navigate = useNavigate()
  const toast = useToast()

  const skills = useFetch(getSkills)
  const competencies = useFetch(() => getCompetencies(id), [id])

  const [step, setStep] = useState(0)
  const [answers, setAnswers] = useState({}) // { skillId: level }
  const [saving, setSaving] = useState(false)
  const [submitError, setSubmitError] = useState(null)
  // a ref is updated immediately, so a fast double click cannot send two requests
  const submitting = useRef(false)

  const skillList = useMemo(
    () => [...(skills.data || [])].sort((a, b) => a.id - b.id),
    [skills.data],
  )
  const total = skillList.length
  const answeredCount = skillList.filter((s) => answers[s.id] !== undefined).length

  // step 1 shows the first four skills, step 2 the next four
  const skillsForStep = (stepIndex) => {
    const start = (stepIndex - 1) * SKILLS_PER_STEP
    return skillList.slice(start, start + SKILLS_PER_STEP)
  }
  const stepOfSkill = (index) => Math.floor(index / SKILLS_PER_STEP) + 1

  const currentSkills = step === 1 || step === 2 ? skillsForStep(step) : []
  const currentStepAnswered = currentSkills.every((s) => answers[s.id] !== undefined)

  const choose = (skillId, level) => setAnswers((prev) => ({ ...prev, [skillId]: level }))

  const handleSubmit = () => {
    if (submitting.current) return
    submitting.current = true
    setSaving(true)
    setSubmitError(null)

    submitOnboarding(
      id,
      skillList.map((s) => ({ skillId: s.id, level: answers[s.id] })),
    )
      .then(() => {
        toast.success('Questionnaire submitted. Your profile is ready.')
        navigate('/me/profile')
      })
      .catch((err) => setSubmitError(submitErrorMessage(err)))
      .finally(() => {
        submitting.current = false
        setSaving(false)
      })
  }

  // loading and error states
  if (skills.loading || competencies.loading || (!skills.data && !skills.error)) {
    return <LoadingSkeleton />
  }
  if (skills.error || competencies.error) {
    return (
      <ErrorState
        message={skills.error || competencies.error}
        onRetry={() => {
          skills.reload()
          competencies.reload()
        }}
      />
    )
  }

  // the student already has competency data: the form is not needed
  const hasCompetencyData =
    Array.isArray(competencies.data) && competencies.data.some((c) => c.score != null)
  if (hasCompetencyData) {
    return (
      <Alert severity="info">
        The questionnaire is already completed or not needed.{' '}
        <Link component={RouterLink} to="/me/profile">
          Go to my profile
        </Link>
      </Alert>
    )
  }

  // the questionnaire only makes sense with exactly the 8 predefined skills
  const skillsValid =
    total === EXPECTED_SKILLS &&
    new Set(skillList.map((s) => s.id)).size === EXPECTED_SKILLS &&
    skillList.every((s) => DESCRIPTIONS[s.name])
  if (!skillsValid) {
    return (
      <ErrorState
        message={`The questionnaire needs exactly ${EXPECTED_SKILLS} known skills, but the server returned ${total}. Please try again or contact an administrator.`}
        onRetry={skills.reload}
      />
    )
  }

  return (
    <Stack spacing={3} sx={{ maxWidth: 720 }}>
      <Box>
        <Typography variant="body2" color="text.secondary">
          Step {step + 1} of {STEP_TITLES.length}: {STEP_TITLES[step]}
        </Typography>
        <LinearProgress
          variant="determinate"
          value={(answeredCount / total) * 100}
          aria-label="Questionnaire progress"
          sx={{ mt: 1 }}
        />
        <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
          {answeredCount} of {total} answered
        </Typography>
      </Box>

      {step === 0 && (
        <Stack spacing={2}>
          <Typography variant="h2">Preliminary questionnaire</Typography>
          <Typography>
            You have no academic history in StudyMatch yet, so your answers build your initial
            profile. Once you have grades, they replace your self-assessment for each skill.
          </Typography>
          <Typography>
            For each of the {total} skills, choose the level that best describes you, from 0 (no
            experience) to 3 (extensive practical experience).
          </Typography>
        </Stack>
      )}

      {(step === 1 || step === 2) && (
        <Stack spacing={2}>
          {currentSkills.map((s) => (
            <SkillQuestion key={s.id} skill={s} value={answers[s.id]} onChange={choose} />
          ))}
        </Stack>
      )}

      {step === 3 && (
        <Stack spacing={2}>
          <Typography variant="h2">Review your answers</Typography>
          {skillList.map((s, index) => (
            <Card key={s.id} variant="outlined">
              <CardContent
                sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}
              >
                <Box>
                  <Typography sx={{ fontWeight: 600 }}>{s.name}</Typography>
                  <Typography variant="body2" color="text.secondary">
                    {answers[s.id]} - {levelLabel(answers[s.id])}
                  </Typography>
                </Box>
                <Button
                  onClick={() => setStep(stepOfSkill(index))}
                  aria-label={`Change answer for ${s.name}`}
                >
                  Change
                </Button>
              </CardContent>
            </Card>
          ))}
          {submitError && <ErrorState message={submitError} onRetry={handleSubmit} retryDisabled={saving} />}
        </Stack>
      )}

      <Stack direction="row" spacing={2} justifyContent="space-between">
        <Button
          variant="outlined"
          onClick={() => setStep((s) => s - 1)}
          disabled={step === 0 || saving}
        >
          Back
        </Button>

        {step < 3 ? (
          <Button
            variant="contained"
            onClick={() => setStep((s) => s + 1)}
            disabled={(step === 1 || step === 2) && !currentStepAnswered}
          >
            Next
          </Button>
        ) : (
          <Button
            variant="contained"
            onClick={handleSubmit}
            disabled={saving || answeredCount < total}
          >
            {saving ? 'Submitting...' : 'Submit'}
          </Button>
        )}
      </Stack>
    </Stack>
  )
}
