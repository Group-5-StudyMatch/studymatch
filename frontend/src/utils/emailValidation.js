// Basic email format check shared by the student and account forms.
// A fixed number of string scans keeps validation linear in the input length.
export function isValidEmail(value) {
  if (typeof value !== 'string') return false
  const email = value.trim()
  if (/\s/.test(email)) return false

  const at = email.indexOf('@')
  if (at <= 0 || at !== email.lastIndexOf('@')) return false

  // Require a dot with at least one domain character on each side.
  const dot = email.indexOf('.', at + 2)
  return dot !== -1 && dot < email.length - 1
}
