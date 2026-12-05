// Usage: <ErrorState message="Could not load the students." onRetry={reload} />
import { Alert, AlertTitle, Button } from '@mui/material'

export default function ErrorState({
  message = 'Something went wrong.',
  title,
  onRetry,
}) {
  return (
    <Alert
      severity="error"
      action={
        onRetry ? (
          <Button color="inherit" size="small" onClick={() => onRetry()}>
            Retry
          </Button>
        ) : undefined
      }
    >
      {title && <AlertTitle>{title}</AlertTitle>}
      {message}
    </Alert>
  )
}