import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Box, Card, CardContent, Typography, Button, Dialog, DialogTitle, DialogContent, DialogActions, TextField } from '@mui/material'
import { DataGrid, GridPaginationModel } from '@mui/x-data-grid'
import client from '../api/client'

export default function AffiliateDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [affiliate, setAffiliate] = useState<any>(null)
  const [links, setLinks] = useState([])
  const [total, setTotal] = useState(0)
  const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({ page: 0, pageSize: 20 })
  const [open, setOpen] = useState(false)
  const [name, setName] = useState('')
  const [targetUrl, setTargetUrl] = useState('')

  useEffect(() => {
    client.get(`/api/affiliates/${id}`).then(r => setAffiliate(r.data))
  }, [id])

  useEffect(() => { loadLinks(paginationModel) }, [id, paginationModel])

  const loadLinks = (model: GridPaginationModel) => {
    client.get(`/api/affiliates/${id}/links?page=${model.page}&size=${model.pageSize}`).then(r => {
      setLinks(r.data.content)
      setTotal(r.data.totalElements)
    })
  }

  const handleCreate = async () => {
    await client.post(`/api/affiliates/${id}/links`, { name, targetUrl })
    setOpen(false); setName(''); setTargetUrl('')
    loadLinks(paginationModel)
  }

  if (!affiliate) return null

  return (
    <Box>
      <Card sx={{ mb: 2 }}>
        <CardContent>
          <Typography variant="h5">{affiliate.name}</Typography>
          <Typography color="textSecondary">{affiliate.email}</Typography>
          <Typography>Total Clicks: {affiliate.totalClicks}</Typography>
        </CardContent>
      </Card>
      <Button variant="contained" sx={{ mb: 2 }} onClick={() => setOpen(true)}>Create Link</Button>
      <DataGrid
        rows={links} columns={[
          { field: 'id', headerName: 'ID', width: 70 },
          { field: 'name', headerName: 'Name', flex: 1 },
          { field: 'key', headerName: 'Key', width: 120 },
          { field: 'clickCount', headerName: 'Clicks', width: 100 },
        ]}
        rowCount={total}
        paginationMode="server"
        paginationModel={paginationModel}
        onPaginationModelChange={setPaginationModel}
        pageSizeOptions={[20]}
        onRowClick={(params) => navigate(`/links/${params.id}`)}
        autoHeight
      />
      <Dialog open={open} onClose={() => setOpen(false)}>
        <DialogTitle>Create Link</DialogTitle>
        <DialogContent>
          <TextField fullWidth label="Name" margin="dense" value={name} onChange={e => setName(e.target.value)} />
          <TextField fullWidth label="Target URL" margin="dense" value={targetUrl} onChange={e => setTargetUrl(e.target.value)} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleCreate}>Create</Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
