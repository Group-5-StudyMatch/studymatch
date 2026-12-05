// Usage: <PageSkeleton rows={4} label="Loading students" />
import { Paper, Skeleton, Stack, Typography } from '@mui/material'

export default function PageSkeleton({ rows = 4, label = 'Loading…' }) {
  return (
    <Paper variant="outlined" aria-busy="true" sx={{ p: 3, borderRadius: '8px' }}>
      <Typography role="status" variant="body2" sx={{ color: 'text.secondary', mb: 1 }}>
        {label}
      </Typography>

      <Stack spacing={1}>
        <Skeleton variant="text" width="40%" height={36} />
        {Array.from({ length: rows }, (_, index) => (
          <Skeleton key={index} variant="rounded" height={28} />
        ))}
      </Stack>
    </Paper>
  )
}