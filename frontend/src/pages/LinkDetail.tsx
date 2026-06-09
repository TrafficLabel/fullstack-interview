import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { Box, Card, CardContent, Typography, Button, TextField, IconButton, Snackbar } from '@mui/material'
import ContentCopyIcon from '@mui/icons-material/ContentCopy'
import { DataGrid, GridPaginationModel } from '@mui/x-data-grid'
import client from '../api/client'

export default function LinkDetail() {
  const { id } = useParams()
  const [link, setLink] = useState<any>(null)
  const [clicks, setClicks] = useState<any>({ content: [], totalElements: 0 })
  const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({ page: 0, pageSize: 50 })
  const [copied, setCopied] = useState(false)

  const load = () => {
    client.get(`/api/links/${id}?page=${paginationModel.page}&size=${paginationModel.pageSize}`).then(r => {
      setLink(r.data)
      setClicks(r.data.clicks)
    })
  }

  useEffect(() => { load() }, [id])

  const generateClicks = async () => {
    await client.post('/api/mock/generate-clicks', { linkId: Number(id), count: 100 })
    load()
  }

  const copyUrl = () => {
    navigator.clipboard.writeText(`${window.location.origin}/r/${link.key}`)
    setCopied(true)
  }

  if (!link) return null

  return (
    <Box>
      <Card sx={{ mb: 2 }}>
        <CardContent>
          <Typography variant="h5">{link.name}</Typography>
          <Typography>Target: {link.targetUrl}</Typography>
          <Box display="flex" alignItems="center" gap={1} mt={1}>
            <Typography>Redirect URL: {window.location.origin}/r/{link.key}</Typography>
            <IconButton size="small" onClick={copyUrl}><ContentCopyIcon fontSize="small" /></IconButton>
          </Box>
          <Typography>Total Clicks: {link.clickCount}</Typography>
        </CardContent>
      </Card>
      <Button variant="contained" sx={{ mb: 2 }} onClick={generateClicks}>Generate 100 Mock Clicks</Button>
      <DataGrid
        rows={clicks.content}
        columns={[
          { field: 'id', headerName: 'ID', width: 70 },
          { field: 'clickedAt', headerName: 'Time', flex: 1 },
          { field: 'ipAddress', headerName: 'IP', width: 140 },
          { field: 'userAgent', headerName: 'User Agent', flex: 1 },
        ]}
        rowCount={clicks.totalElements}
        paginationMode="server"
        paginationModel={paginationModel}
        onPaginationModelChange={setPaginationModel}
        pageSizeOptions={[50]}
        autoHeight
      />
      <Snackbar open={copied} autoHideDuration={2000} onClose={() => setCopied(false)} message="Copied!" />
    </Box>
  )
}
