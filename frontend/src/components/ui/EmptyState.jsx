// Usage: <EmptyState title="No students yet" message="Create the first student." action={<Button>New</Button>} />
import { Box, Paper, Typography } from '@mui/material'
import InboxOutlinedIcon from '@mui/icons-material/InboxOutlined'

export default function EmptyState({ title, message, action }) {
  return (
    <Paper variant="outlined" sx={{ p: 4, textAlign: 'center', borderRadius: '8px' }}>
      <InboxOutlinedIcon
        aria-hidden="true"
        sx={{ fontSize: 40, color: 'text.secondary', mb: 1 }}
      />

      {title && (
        <Typography variant="h6" component="p">
          {title}
        </Typography>
      )}

      {message && (
        <Typography
          variant={title ? 'body2' : 'body1'}
          sx={{ color: 'text.secondary', mt: title ? 0.5 : 0 }}
        >
          {message}
        </Typography>
      )}

      {action && <Box sx={{ mt: 2 }}>{action}</Box>}
    </Paper>
  )
}