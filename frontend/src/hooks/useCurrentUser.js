import { useContext } from 'react'
import { AuthContext } from '../context/AuthContext'

export function useCurrentUser() {
const auth = useContext(AuthContext)

if (!auth) {
  throw new Error(
    'useCurrentUser must be used inside AuthProvider'
  )
}

return auth  

}