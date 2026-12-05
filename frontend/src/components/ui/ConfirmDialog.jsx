// Usage: <ConfirmDialog open={open} title="Submit?" message="..." onConfirm={submit} onCancel={() => setOpen(false)} />
import { useId } from 'react'
import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogContentText,
  DialogTitle,
} from '@mui/material'

export default function ConfirmDialog({
  open,
  title,
  message,
  confirmLabel = 'Confirm',
  cancelLabel = 'Cancel',
  onConfirm,
  onCancel,
}) {
  const titleId = useId()
  const messageId = useId()

  return (
    <Dialog
      open={open}
      // called for the Esc key and for a click outside the dialog
      onClose={() => onCancel?.()}
      aria-labelledby={titleId}
      aria-describedby={messageId}
    >
      <DialogTitle id={titleId}>{title}</DialogTitle>

      <DialogContent>
        <DialogContentText id={messageId}>{message}</DialogContentText>
      </DialogContent>

      <DialogActions>
        {/* Cancel has the focus first, so Enter never confirms by accident */}
        <Button autoFocus onClick={() => onCancel?.()}>
          {cancelLabel}
        </Button>
        <Button variant="contained" onClick={() => onConfirm?.()}>
          {confirmLabel}
        </Button>
      </DialogActions>
    </Dialog>
  )
}