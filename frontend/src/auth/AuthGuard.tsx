import { Navigate } from 'react-router-dom'
import { useAuth } from './AuthContext'
import { CircularProgress, Box } from '@mui/material'
import { ReactNode } from 'react'

export function AuthGuard({ children }: { children: ReactNode }) {
  const { user, loading } = useAuth()
  if (loading) return <Box display="flex" justifyContent="center" mt={10}><CircularProgress /></Box>
  if (!user) return <Navigate to="/login" />
  return <>{children}</>
}
