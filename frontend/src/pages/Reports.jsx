import { useState } from 'react'
import useAuth from '../context/useAuth'
import { getPdf, getExcel, downloadBlob } from '../api/reports'
import LoadingState from '../components/LoadingState'
import ErrorState from '../components/ErrorState'

function defaultMonth() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

export default function Reports() {
  const { user } = useAuth()
  const [month, setMonth] = useState(defaultMonth())
  const [loadingPdf, setLoadingPdf] = useState(false)
  const [loadingExcel, setLoadingExcel] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  if (!user || !user.id) {
    return <div className="p-6">Please sign in to download reports.</div>
  }

  async function downloadReport(type) {
    setError('')
    setSuccess('')
    try {
      if (type === 'pdf') {
        setLoadingPdf(true)
        const blob = await getPdf(user.id, month)
        downloadBlob(blob, `expenses-${month}.pdf`)
        setSuccess('PDF download started.')
      } else {
        setLoadingExcel(true)
        const blob = await getExcel(user.id, month)
        downloadBlob(blob, `expenses-${month}.xlsx`)
        setSuccess('Excel download started.')
      }
    } catch (err) {
      setError(err.message || 'Failed to download report')
    } finally {
      setLoadingPdf(false)
      setLoadingExcel(false)
    }
  }

  return (
    <div className="p-6 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="text-xl font-semibold">Reports</h2>
          <p className="text-sm text-gray-600">Download monthly expense reports in PDF or Excel.</p>
        </div>
        <div className="flex items-center gap-3">
          <label className="text-sm text-gray-600">Month</label>
          <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} className="border px-3 py-2 rounded" />
        </div>
      </div>

      {(loadingPdf || loadingExcel) && <LoadingState />}
      {error && <ErrorState message={error} onRetry={() => { setError(''); setSuccess('') }} />}
      {success && <div className="p-3 bg-green-50 text-green-700 rounded">{success}</div>}

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <button
          onClick={() => downloadReport('pdf')}
          disabled={loadingPdf || loadingExcel}
          className="w-full rounded bg-blue-600 text-white py-3 disabled:opacity-50"
        >
          {loadingPdf ? 'Downloading PDF...' : 'Download PDF'}
        </button>

        <button
          onClick={() => downloadReport('excel')}
          disabled={loadingPdf || loadingExcel}
          className="w-full rounded bg-green-600 text-white py-3 disabled:opacity-50"
        >
          {loadingExcel ? 'Downloading Excel...' : 'Download Excel'}
        </button>
      </div>
    </div>
  )
}
