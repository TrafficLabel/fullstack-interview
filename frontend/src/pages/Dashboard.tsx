import { useEffect, useState } from 'react'
import { Card, CardContent, Typography, Box } from '@mui/material'
import { LineChart } from '@mui/x-charts/LineChart'
import client from '../api/client'

interface Stats {
  clicks: { today: number; week: number; month: number; daily: Record<string, number> }
  registrations: { today: number; week: number; month: number; daily: Record<string, number> }
  deposits: { today: number; week: number; month: number; daily: Record<string, { count: number; amount: number }> }
  withdrawals: { today: number; week: number; month: number; daily: Record<string, { count: number; amount: number }> }
}

export default function Dashboard() {
  const [stats, setStats] = useState<Stats | null>(null)

  useEffect(() => {
    client.get('/api/dashboard/stats').then(r => setStats(r.data))
  }, [])

  if (!stats) return null

  const allDays = [...new Set([
    ...Object.keys(stats.clicks.daily),
    ...Object.keys(stats.registrations.daily),
    ...Object.keys(stats.deposits.daily),
    ...Object.keys(stats.withdrawals.daily),
  ])].sort()

  const clickData = allDays.map(d => stats.clicks.daily[d] || 0)
  const regData = allDays.map(d => stats.registrations.daily[d] || 0)
  const depData = allDays.map(d => stats.deposits.daily[d]?.count || 0)
  const wdData = allDays.map(d => stats.withdrawals.daily[d]?.count || 0)

  return (
    <Box>
      <Box display="flex" gap={2} mb={2} flexWrap="wrap">
        {([
          ['Clicks Today', stats.clicks.today, 'Clicks 7d', stats.clicks.week, 'Clicks 30d', stats.clicks.month],
        ]).flat().length && (
          <>
            <StatCard label="Clicks Today" value={stats.clicks.today} />
            <StatCard label="Clicks 7d" value={stats.clicks.week} />
            <StatCard label="Clicks 30d" value={stats.clicks.month} />
          </>
        )}
      </Box>
      <Box display="flex" gap={2} mb={2} flexWrap="wrap">
        <StatCard label="Registrations Today" value={stats.registrations.today} />
        <StatCard label="Registrations 7d" value={stats.registrations.week} />
        <StatCard label="Registrations 30d" value={stats.registrations.month} />
      </Box>
      <Box display="flex" gap={2} mb={2} flexWrap="wrap">
        <StatCard label="Deposits Today" value={stats.deposits.today} />
        <StatCard label="Deposits 7d" value={stats.deposits.week} />
        <StatCard label="Deposits 30d" value={stats.deposits.month} />
      </Box>
      <Box display="flex" gap={2} mb={3} flexWrap="wrap">
        <StatCard label="Withdrawals Today" value={stats.withdrawals.today} />
        <StatCard label="Withdrawals 7d" value={stats.withdrawals.week} />
        <StatCard label="Withdrawals 30d" value={stats.withdrawals.month} />
      </Box>
      {allDays.length > 0 && (
        <Card>
          <CardContent>
            <Typography variant="h6" mb={1}>Daily Activity (Last 30 Days)</Typography>
            <LineChart
              xAxis={[{ data: allDays.map((_, i) => i), scaleType: 'point', valueFormatter: (v) => allDays[v] || '' }]}
              series={[
                { data: clickData, label: 'Clicks' },
                { data: regData, label: 'Registrations' },
                { data: depData, label: 'Deposits' },
                { data: wdData, label: 'Withdrawals' },
              ]}
              height={350}
            />
          </CardContent>
        </Card>
      )}
    </Box>
  )
}

function StatCard({ label, value }: { label: string; value: number }) {
  return (
    <Card sx={{ flex: '1 1 200px', minWidth: 180 }}>
      <CardContent>
        <Typography color="textSecondary" variant="body2">{label}</Typography>
        <Typography variant="h4">{value}</Typography>
      </CardContent>
    </Card>
  )
}
