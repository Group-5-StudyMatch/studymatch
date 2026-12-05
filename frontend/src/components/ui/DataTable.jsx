// Usage: <DataTable columns={[{ field: 'name', header: 'Name' }]} rows={students} loading={loading} emptyMessage="No students yet." search />
import { useId, useState } from 'react'
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
} from '@mui/material'
import EmptyState from './EmptyState'
import PageSkeleton from './PageSkeleton'

// columns: [{ field, header, render?(row) }]. A column without render shows row[field].
// With search on, rows are filtered by the text typed in the search box,
// looking at searchFields (default: the field of every column), ignoring case.
export default function DataTable({
  columns,
  rows = [],
  loading = false,
  emptyMessage = 'No data to show.',
  search = false,
  searchLabel = 'Search',
  searchFields,
  getRowId = (row) => row.id,
  ariaLabel,
}) {
  const searchId = useId()
  const [query, setQuery] = useState('')

  // 1. loading: show a skeleton instead of the table
  if (loading) {
    return <PageSkeleton rows={5} label="Loading…" />
  }

  // 2. no data at all: show the empty message
  if (rows.length === 0) {
    return <EmptyState message={emptyMessage} />
  }

  const fields = searchFields ?? columns.map((column) => column.field)
  const text = query.trim().toLowerCase()

  const visibleRows =
    search && text
      ? rows.filter((row) =>
        fields.some((field) =>
          String(row[field] ?? '').toLowerCase().includes(text)
        )
      )
      : rows

  return (
    <Box>
      {search && (
        <Box sx={{ display: 'flex', gap: 1, alignItems: 'center', mb: 2 }}>
          <TextField
            id={searchId}
            type="search"
            size="small"
            fullWidth
            label={searchLabel}
            value={query}
            onChange={(event) => setQuery(event.target.value)}
          />

          {query && (
            <Button type="button" onClick={() => setQuery('')}>
              Clear
            </Button>
          )}
        </Box>
      )}

      {visibleRows.length === 0 ? (
        <EmptyState message="No results match your search." />
      ) : (
        <TableContainer component={Paper} variant="outlined" sx={{ borderRadius: '8px' }}>
          <Table aria-label={ariaLabel}>
            <TableHead>
              <TableRow>
                {columns.map((column) => (
                  <TableCell key={column.field} sx={{ fontWeight: 600 }}>
                    {column.header}
                  </TableCell>
                ))}
              </TableRow>
            </TableHead>

            <TableBody>
              {visibleRows.map((row) => (
                <TableRow key={getRowId(row)} hover>
                  {columns.map((column) => (
                    <TableCell key={column.field}>
                      {column.render ? column.render(row) : row[column.field]}
                    </TableCell>
                  ))}
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Box>
  )
}