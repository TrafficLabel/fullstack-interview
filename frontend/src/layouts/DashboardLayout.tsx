import { Outlet, useNavigate, useLocation } from 'react-router-dom'
import { AppBar, Toolbar, Typography, Drawer, List, ListItemButton, ListItemText, Box, Button } from '@mui/material'
import { useAuth } from '../auth/AuthContext'

const DRAWER_WIDTH = 220

export default function DashboardLayout() {
  const { logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  return (
    <Box sx={{ display: 'flex' }}>
      <AppBar position="fixed" sx={{ zIndex: 1201 }}>
        <Toolbar>
          <Typography variant="h6" sx={{ flexGrow: 1 }}>Affiliate Demo</Typography>
          <Button color="inherit" onClick={() => { logout(); navigate('/login') }}>Logout</Button>
        </Toolbar>
      </AppBar>
      <Drawer variant="permanent" sx={{ width: DRAWER_WIDTH, '& .MuiDrawer-paper': { width: DRAWER_WIDTH, mt: '64px' } }}>
        <List>
          <ListItemButton selected={location.pathname === '/'} onClick={() => navigate('/')}>
            <ListItemText primary="Dashboard" />
          </ListItemButton>
          <ListItemButton selected={location.pathname.startsWith('/affiliates')} onClick={() => navigate('/affiliates')}>
            <ListItemText primary="Affiliates" />
          </ListItemButton>
        </List>
      </Drawer>
      <Box component="main" sx={{ flexGrow: 1, p: 3, mt: '64px', ml: `${DRAWER_WIDTH}px` }}>
        <Outlet />
      </Box>
    </Box>
  )
}
