import api from '@/services/api' // если путь другой — поправь под ваш axios instance

function normalizeLocalDateTime(v) {
  // input datetime-local даёт "YYYY-MM-DDTHH:mm"
  if (!v) return undefined
  const s = String(v).trim()
  if (!s) return undefined
  return s.length === 16 ? `${s}:00` : s // добавим секунды
}

function cleanParams(obj) {
  const out = {}
  Object.entries(obj || {}).forEach(([k, v]) => {
    if (v === null || v === undefined) return
    const s = String(v).trim()
    if (s === '') return
    out[k] = v
  })
  return out
}

export function fetchPaymentsReport(params) {
  const p = cleanParams({
    ...params,
    dateFrom: normalizeLocalDateTime(params?.dateFrom),
    dateTo: normalizeLocalDateTime(params?.dateTo),
  })

  return api.get('/reports/payments', { params: p })
}

export function fetchPaymentsAggByStatuses() {
  return api.get('/reports/payments/aggregations/statuses')
}

export async function downloadPaymentsCsv(filters) {
  const params = cleanParams({
    ...filters,
    dateFrom: normalizeLocalDateTime(filters?.dateFrom),
    dateTo: normalizeLocalDateTime(filters?.dateTo),
  })

  const res = await api.get('/reports/payments/export.csv', {
    params,
    responseType: 'blob',
  })

  downloadBlob(res.data, 'payments.csv')
}

export async function downloadPaymentsXlsx(filters) {
  const params = cleanParams({
    ...filters,
    dateFrom: normalizeLocalDateTime(filters?.dateFrom),
    dateTo: normalizeLocalDateTime(filters?.dateTo),
  })

  const res = await api.get('/reports/payments/export.xlsx', {
    params,
    responseType: 'blob',
  })

  downloadBlob(res.data, 'payments.xlsx')
}

function downloadBlob(blobData, filename) {
  const blob = new Blob([blobData])
  const url = window.URL.createObjectURL(blob)

  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  a.remove()

  window.URL.revokeObjectURL(url)
}