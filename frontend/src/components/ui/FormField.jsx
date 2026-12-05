// Usage: <FormField name="name" label="Name" value={form.name} onChange={handleChange} error={errors.name} />
import { TextField } from '@mui/material'

// a labelled text input; any other prop (type, value, onChange, select, children...)
// goes straight to the MUI TextField. Needs a name (or an id) to link label and input.
export default function FormField({ label, name, id, error, helperText, ...rest }) {
  return (
    <TextField
      id={id ?? name}
      name={name}
      label={label}
      error={Boolean(error)}
      // the error text replaces the helper text, right under the input
      helperText={error || helperText}
      fullWidth
      margin="normal"
      {...rest}
    />
  )
}