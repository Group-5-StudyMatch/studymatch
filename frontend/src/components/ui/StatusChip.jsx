// Usage: <StatusChip variant="academic" />  (variants: academic, coldStart, warning)
import { Chip } from '@mui/material'
import { colors } from '../../theme/theme'

// colours come from the palette in docs/ui-decisions.md:
// academic = success green, cold start = primary indigo, warning = warning amber
const VARIANTS = {
  academic: { label: 'Academic', color: colors.success },
  coldStart: { label: 'Cold start', color: colors.primary },
  warning: { label: 'Warning', color: colors.warning },
}

export default function StatusChip({ variant = 'academic', label }) {
  const style = VARIANTS[variant] ?? VARIANTS.warning

  return (
    <Chip
      size="small"
      variant="outlined"
      label={label ?? style.label}
      data-variant={variant}
      sx={{
        color: style.color,
        borderColor: style.color,
        bgcolor: colors.surface,
        fontWeight: 600,
      }}
    />
  )
}