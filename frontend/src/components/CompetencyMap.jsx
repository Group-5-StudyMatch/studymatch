import { Box, Typography } from '@mui/material'
import { useTheme } from '@mui/material/styles'

const SHORT_LABELS = {
  Programming: ['Programming'],
  Mathematics: ['Mathematics'],
  'Digital Systems': ['Digital', 'systems'],
  Electronics: ['Electronics'],
  'Computer Architecture': ['Computer', 'architecture'],
  Algorithms: ['Algorithms'],
  'Development Tools': ['Development', 'tools'],
  Networking: ['Networking'],
}

// Values are normalized by ProfileCompetencies; null means no evidence.
export default function CompetencyMap({ skills }) {
  const { palette } = useTheme()
  const n = skills.length
  const complete = skills.every((skill) => skill.score !== null)
  const center = { x: 180, y: 145 }
  const radius = 92
  const point = (index, fraction) => {
    const angle = (2 * Math.PI * index) / n
    return {
      x: center.x + radius * fraction * Math.sin(angle),
      y: center.y - radius * fraction * Math.cos(angle),
    }
  }
  const polygon = (fraction) => skills.map((_, i) => {
    const { x, y } = point(i, fraction)
    return `${x},${y}`
  }).join(' ')

  if (n !== 8) {
    return (
      <Typography variant="body2" sx={{ color: 'text.secondary', py: 4 }}>
        The competency map requires all eight skill entries.
        The available records are shown alongside it.
      </Typography>
    )
  }

  return (
    <Box>
      <Box
        component="svg"
        viewBox="0 0 360 290"
        role="img"
        aria-label="Radar chart of eight competency scores. Dashed axes have no evidence. Exact scores and sources are listed in the competency record."
        sx={{ display: 'block', width: '100%', maxWidth: 430, mx: 'auto', overflow: 'visible' }}
      >
        {/* Four reference rings: 25%, 50%, 75%, 100%. */}
        {[0.25, 0.5, 0.75, 1].map((fraction) => (
          <polygon key={fraction} points={polygon(fraction)} fill="none"
            stroke={palette.divider} strokeWidth={fraction === 1 ? 1.2 : 0.7} />
        ))}
        {skills.map((skill, i) => {
          const end = point(i, 1)
          return <line key={skill.skillId} x1={center.x} y1={center.y}
            x2={end.x} y2={end.y} stroke={palette.divider}
            strokeDasharray={skill.score === null ? '3 4' : undefined} />
        })}
        {/* Only close and fill the profile when all scores are known. */}
        {complete && (
          <polygon points={skills.map((skill, i) => {
            const { x, y } = point(i, skill.score)
            return `${x},${y}`
          }).join(' ')} fill={palette.primary.main} fillOpacity="0.08" />
        )}
        {skills.map((skill, i) => {
          const next = skills[(i + 1) % n]
          if (skill.score === null || next.score === null) return null
          const a = point(i, skill.score)
          const b = point((i + 1) % n, next.score)
          return <line key={skill.skillId} x1={a.x} y1={a.y} x2={b.x} y2={b.y}
            stroke={palette.primary.main} strokeWidth="1.7" />
        })}
        {[0.5, 1].map((fraction) => (
          <text key={fraction} x={center.x + 5} y={point(0, fraction).y - 4}
            fontSize="9" fill={palette.text.secondary}>{fraction * 100}%</text>
        ))}
        {skills.map((skill, i) => {
          if (skill.score === null) return null
          const { x, y } = point(i, skill.score)
          const academic = skill.source === 'ACADEMIC'
          const color = academic ? palette.primary.main : '#64748B'
          return <circle key={skill.skillId} cx={x} cy={y} r="3.6"
            fill={academic ? color : palette.background.paper}
            stroke={color} strokeWidth="1.7" />
        })}
        {skills.map((skill, i) => {
          const { x, y } = point(i, 1.24)
          const anchor = Math.abs(x - center.x) < 1 ? 'middle'
            : x > center.x ? 'start' : 'end'
          const words = SHORT_LABELS[skill.skillName] ?? String(skill.skillName || `Skill ${i + 1}`).split(/\s+/).reduce((lines, word) => {
            if (lines.length && `${lines.at(-1)} ${word}`.length <= 17) lines[lines.length - 1] += ` ${word}`
            else lines.push(word)
            return lines
          }, [])
          const lines = skill.score === null ? [...words, '—'] : words
          return (
            <text key={skill.skillId} x={x} y={y - (lines.length - 1) * 5}
              textAnchor={anchor} fontSize="10.8" fontWeight="500"
              fill={skill.score === null ? palette.text.secondary : palette.text.primary}>
              {lines.map((word, j) => (
                <tspan key={`${word}-${j}`} x={x} dy={j === 0 ? 0 : 11.5}>{word}</tspan>
              ))}
            </text>
          )
        })}
      </Box>
      <Typography variant="body2" sx={{ color: 'text.secondary', mt: 1 }}>
        Filled dots: academic records. Open dots: self-assessment or unspecified source.
        Dashed axes with a dash label indicate missing evidence, not zero scores.
      </Typography>
    </Box>
  )
}
