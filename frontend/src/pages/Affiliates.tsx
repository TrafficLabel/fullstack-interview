import { useState, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { Box, Button, Dialog, DialogTitle, DialogContent, DialogActions, TextField } from '@mui/material'
import { DataGrid, GridPaginationModel } from '@mui/x-data-grid'
import client from '../api/client'

export default function Affiliates() {
  const navigate = useNavigate()
  const [rows, setRows] = useState([])
  const [total, setTotal] = useState(0)
  const [paginationModel, setPaginationModel] = useState<GridPaginationModel>({ page: 0, pageSize: 20 })
  const [open, setOpen] = useState(false)
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')

  const load = useCallback((model: GridPaginationModel) => {
    client.get(`/api/affiliates?page=${model.page}&size=${model.pageSize}`).then(r => {
      setRows(r.data.content)
      setTotal(r.data.totalElements)
    })
  }, [])

  useState(() => { load(paginationModel) })

  const handlePageChange = (model: GridPaginationModel) => {
    setPaginationModel(model)
    load(model)
  }

  const handleCreate = async () => {
    await client.post('/api/affiliates', { name, email })
    setOpen(false); setName(''); setEmail('')
    load(paginationModel)
  }

  return (
    <Box>
      <Button variant="contained" sx={{ mb: 2 }} onClick={() => setOpen(true)}>Create Affiliate</Button>
      <DataGrid
        rows={rows} columns={[
          { field: 'id', headerName: 'ID', width: 70 },
          { field: 'name', headerName: 'Name', flex: 1 },
          { field: 'email', headerName: 'Email', flex: 1 },
        ]}
        rowCount={total}
        paginationMode="server"
        paginationModel={paginationModel}
        onPaginationModelChange={handlePageChange}
        pageSizeOptions={[20]}
        onRowClick={(params) => navigate(`/affiliates/${params.id}`)}
        autoHeight
      />
      <Dialog open={open} onClose={() => setOpen(false)}>
        <DialogTitle>Create Affiliate</DialogTitle>
        <DialogContent>
          <TextField fullWidth label="Name" margin="dense" value={name} onChange={e => setName(e.target.value)} />
          <TextField fullWidth label="Email" margin="dense" value={email} onChange={e => setEmail(e.target.value)} />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleCreate}>Create</Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
