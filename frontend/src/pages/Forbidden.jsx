import { Link as RouterLink } from 'react-router-dom'
import { Box, Button, Stack, Typography } from '@mui/material'
import { useCurrentUser } from '../hooks/useCurrentUser'

export default function Forbidden() {
  const { logout } = useCurrentUser()

  return (
    <Box sx={{ textAlign: 'center', py: 8 }}>
      <Typography
        variant="h2"
        component="p"
        color="primary"
        sx={{ fontWeight: 700 }}
      >
        403
      </Typography>

      <Typography variant="h5" component="h2" sx={{ mb: 1 }}>
        Access denied
      </Typography>

      <Typography color="text.secondary" sx={{ mb: 3 }}>
        Your account does not have permission to access this page.
      </Typography>

      <Stack spacing={2} sx={{ alignItems: 'center' }}>
        <Button
          variant="contained"
          component={RouterLink}
          to="/"
        >
          Go to the start page
        </Button>

        <Button onClick={logout}>
          Sign out
        </Button>
      </Stack>
    </Box>
  )
}