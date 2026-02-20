export const formatDateTime = (dateTimeString) => {
  if (!dateTimeString) return null

  const date = new Date(dateTimeString)

  return date.toLocaleString('ru-RU', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}
