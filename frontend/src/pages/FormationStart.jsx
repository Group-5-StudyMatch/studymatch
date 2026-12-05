import { Box, Button, Paper, Stack, Typography } from '@mui/material'
import { Link } from 'react-router-dom'

export default function FormationStart() {
  return (
    <Paper variant="outlined" sx={{ maxWidth: 850, mx: 'auto', p: { xs: 2, sm: 4 }, borderTop: '3px solid', borderTopColor: 'primary.dark' }}>
      <Stack spacing={2}>
        <Typography variant="overline" color="primary.dark" sx={{ letterSpacing: '0.1em' }}>Academic collaboration</Typography>
        <Typography variant="h4" component="h2">Plan a group formation</Typography>
        <Typography color="text.secondary">Select your students and choose how their competencies should be combined for the activity.</Typography>
        <Box><Button component={Link} to="/formations/new" variant="contained">New formation</Button></Box>
        <Typography variant="body2" color="text.secondary">The wizard creates a formation using the matching service. Formation history is not yet available on this screen.</Typography>
      </Stack>
    </Paper>
  )
}
