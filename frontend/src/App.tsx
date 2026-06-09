import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { CssBaseline } from '@mui/material'
import { AuthProvider } from './auth/AuthContext'
import { AuthGuard } from './auth/AuthGuard'
import DashboardLayout from './layouts/DashboardLayout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Affiliates from './pages/Affiliates'
import AffiliateDetail from './pages/AffiliateDetail'
import LinkDetail from './pages/LinkDetail'

export default function App() {
  return (
    <AuthProvider>
      <CssBaseline />
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route element={<AuthGuard><DashboardLayout /></AuthGuard>}>
            <Route path="/" element={<Dashboard />} />
            <Route path="/affiliates" element={<Affiliates />} />
            <Route path="/affiliates/:id" element={<AffiliateDetail />} />
            <Route path="/links/:id" element={<LinkDetail />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
