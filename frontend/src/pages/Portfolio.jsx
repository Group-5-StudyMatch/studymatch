import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import {
  Alert,
  Box,
  Button,
  LinearProgress,
  Paper,
  Skeleton,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography,
} from '@mui/material'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import PictureAsPdfOutlinedIcon from '@mui/icons-material/PictureAsPdfOutlined'

import { useFetch } from '../hooks/useFetch'
import { useCurrentUser } from '../hooks/useCurrentUser'
import { getStudent } from '../api/studentApi'
import { getCompetencies } from '../api/competencyApi'
import { getAcademicRecords } from '../api/academicApi'

// Keep bar colours when the browser prints the page.
const KEEP_COLORS = { printColorAdjust: 'exact', WebkitPrintColorAdjust: 'exact' }

const pct = (score) => `${Math.round(score * 100)}%`

// Same wording as the competency profile screen, so both screens agree.
function sourceLabel(source) {
  if (source === 'ACADEMIC') return 'Academic records'
  if (source === 'SELF_ASSESSMENT') return 'Self-assessment'
  return 'Source not recorded'
}

// Average of a list of grades, shown with one decimal (e.g. "14.5").
function average(grades) {
  const sum = grades.reduce((total, grade) => total + grade, 0)
  return (sum / grades.length).toFixed(1)
}

// Group the flat list of records by course unit, sorted by unit name.
function groupByCourseUnit(records) {
  const groups = new Map()
  records.forEach((record) => {
    const key = record.courseUnitId
    if (!groups.has(key)) {
      groups.set(key, {
        id: key,
        name: record.courseUnitName ?? 'Course unit unavailable',
        records: [],
      })
    }
    groups.get(key).records.push(record)
  })
  return [...groups.values()].sort((a, b) => a.name.localeCompare(b.name))
}

// Wrapper: works out which student to show, like the profile screen does.
export default function Portfolio() {
  const { id: routeId } = useParams()
  const { user } = useCurrentUser()
  const isStudent = user.role === 'STUDENT'
  const id = isStudent ? String(user.studentId) : routeId

  return <PortfolioContent key={id} id={id} isStudent={isStudent} />
}

function PortfolioContent({ id, isStudent }) {
  const student = useFetch(() => getStudent(id), [id])
  const competencies = useFetch(() => getCompetencies(id), [id])
  const records = useFetch(() => getAcademicRecords(id), [id])

  // Fixed when the page opens, so the date does not change while printing.
  const [generatedAt] = useState(() => new Date())
  const generatedDate = generatedAt.toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  })

  const backPath = isStudent ? '/me/profile' : `/students/${id}/profile`

  const loading = student.loading || competencies.loading || records.loading
  const failed = student.error || competencies.error || records.error
  const ready = student.data && competencies.data && records.data

  const reloadAll = () => {
    student.reload()
    competencies.reload()
    records.reload()
  }

  return (
    <Stack spacing={2.5} sx={{ maxWidth: 900, mx: 'auto', minWidth: 0 }}>
      {/* Buttons are hidden when printing */}
      <Stack
        className="no-print"
        direction="row"
        sx={{ justifyContent: 'space-between', alignItems: 'center' }}
      >
        <Button component={Link} to={backPath} startIcon={<ArrowBackIcon />} sx={{ px: 0 }}>
          {isStudent ? 'Back to my profile' : 'Back to profile'}
        </Button>

        <Button
          variant="contained"
          startIcon={<PictureAsPdfOutlinedIcon />}
          onClick={() => window.print()}
          disabled={!ready}
        >
          Export as PDF
        </Button>
      </Stack>

      {failed ? (
        <Alert
          severity="error"
          action={
            <Button color="inherit" size="small" onClick={reloadAll}>
              Retry
            </Button>
          }
        >
          Could not load the portfolio. {failed}
        </Alert>
      ) : loading || !ready ? (
        <Paper variant="outlined" aria-busy="true" sx={{ p: 3, borderRadius: '8px' }}>
          <Typography role="status" variant="body2" sx={{ color: 'text.secondary', mb: 1 }}>
            Loading portfolio…
          </Typography>
          <Stack spacing={1}>
            <Skeleton variant="text" width="40%" height={36} />
            <Skeleton variant="rounded" height={28} />
            <Skeleton variant="rounded" height={28} />
            <Skeleton variant="rounded" height={28} />
          </Stack>
        </Paper>
      ) : (
        <PortfolioDocument
          student={student.data}
          skills={competencies.data}
          records={records.data}
          generatedDate={generatedDate}
        />
      )}
    </Stack>
  )
}

function PortfolioDocument({ student, skills, records, generatedDate }) {
  const units = groupByCourseUnit(records)
  const allGrades = records.map((record) => record.grade)

  return (
    <Paper
      variant="outlined"
      component="article"
      sx={{ p: { xs: 2, sm: 4 }, borderRadius: '8px', '@media print': { border: 0, p: 0 } }}
    >
      {/* Header: name, institutional number, email and generation date */}
      <Box component="header" sx={{ mb: 3 }}>
        <Typography variant="h4" component="h2" sx={{ fontWeight: 700 }}>
          {student.name}
        </Typography>
        <Typography variant="body1" sx={{ color: 'text.secondary' }}>
          Institutional no. {student.institutionalNumber} · {student.email}
        </Typography>
        <Typography variant="body2" sx={{ color: 'text.secondary', mt: 0.5 }}>
          Portfolio generated on {generatedDate}
        </Typography>
      </Box>

      {/* Competencies */}
      <Box component="section" aria-labelledby="portfolio-competencies" sx={{ mb: 4 }}>
        <Typography id="portfolio-competencies" variant="h6" component="h3" sx={{ mb: 1 }}>
          Competencies
        </Typography>

        {skills.length === 0 ? (
          <Typography variant="body2" sx={{ color: 'text.secondary' }}>
            No competency records were returned for this student.
          </Typography>
        ) : (
          <Box component="ul" sx={{ listStyle: 'none', m: 0, p: 0 }}>
            {skills.map((skill) => {
              const known =
                Number.isFinite(skill.score) && skill.score >= 0 && skill.score <= 1
              return (
                <Box
                  component="li"
                  key={skill.skillId}
                  sx={{
                    display: 'grid',
                    gridTemplateColumns: 'minmax(0, 1fr) minmax(120px, 40%)',
                    gap: 2,
                    alignItems: 'center',
                    py: 1,
                    borderBottom: 1,
                    borderColor: 'divider',
                    breakInside: 'avoid',
                  }}
                >
                  <Box sx={{ minWidth: 0 }}>
                    <Typography variant="body2" sx={{ fontWeight: 600 }}>
                      {skill.skillName}
                    </Typography>
                    <Typography variant="caption" sx={{ color: 'text.secondary' }}>
                      {known ? sourceLabel(skill.source) : 'No data'}
                    </Typography>
                  </Box>

                  <Box>
                    <Typography
                      variant="body2"
                      sx={{ fontWeight: 600, textAlign: 'right', mb: 0.5 }}
                    >
                      {known ? pct(skill.score) : 'No data'}
                    </Typography>
                    {known ? (
                      <LinearProgress
                        variant="determinate"
                        value={skill.score * 100}
                        aria-label={`${skill.skillName}: ${pct(skill.score)}`}
                        sx={{
                          height: 6,
                          borderRadius: 0,
                          bgcolor: 'action.hover',
                          ...KEEP_COLORS,
                          '& .MuiLinearProgress-bar': { borderRadius: 0, ...KEEP_COLORS },
                        }}
                      />
                    ) : (
                      <Box aria-hidden="true" sx={{ height: 6, border: '1px dashed', borderColor: 'divider' }} />
                    )}
                  </Box>
                </Box>
              )
            })}
          </Box>
        )}
      </Box>

      {/* Academic history, one table per course unit */}
      <Box component="section" aria-labelledby="portfolio-history">
        <Typography id="portfolio-history" variant="h6" component="h3" sx={{ mb: 1 }}>
          Academic history
        </Typography>

        {units.length === 0 ? (
          <Typography variant="body2" sx={{ color: 'text.secondary' }}>
            No academic records yet.
          </Typography>
        ) : (
          <>
            {units.map((unit) => (
              // breakInside keeps a table on one page when printing
              <Box key={unit.id} sx={{ mb: 2.5, breakInside: 'avoid' }}>
                <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>
                  {unit.name}
                </Typography>

                <Table size="small" aria-label={`Grades for ${unit.name}`}>
                  <TableHead>
                    <TableRow>
                      <TableCell>Assessment</TableCell>
                      <TableCell align="right">Grade (out of 20)</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {unit.records.map((record) => (
                      <TableRow key={record.id} sx={{ breakInside: 'avoid' }}>
                        <TableCell>{record.assessmentName}</TableCell>
                        <TableCell align="right">{record.grade}</TableCell>
                      </TableRow>
                    ))}
                    <TableRow>
                      <TableCell sx={{ fontWeight: 700 }}>Average</TableCell>
                      <TableCell align="right" sx={{ fontWeight: 700 }}>
                        {average(unit.records.map((record) => record.grade))} / 20
                      </TableCell>
                    </TableRow>
                  </TableBody>
                </Table>
              </Box>
            ))}

            <Typography variant="body1" sx={{ fontWeight: 700 }}>
              Overall average: {average(allGrades)} / 20
            </Typography>
          </>
        )}
      </Box>
    </Paper>
  )
}
