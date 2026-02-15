import api from './api'

export const useClientsService = () => {
  const getAllClients = async () => {
    try {
      console.log('Fetching clients from API...')
      const response = await api.get('/clients')
      console.log('Clients response:', response.data)
      
      if (!response.data) {
        console.warn('No data in clients response')
        return []
      }
      
      if (!Array.isArray(response.data)) {
        console.error('Clients response is not an array:', response.data)
        return []
      }
      
      const mapped = response.data.map(client => {
        if (!client) {
          console.warn('Null client in array')
          return null
        }
        
        return {
          id: client.client_id,
          name: client.client_name,
          username: client.client_username,
          balance: parseFloat(client.client_balance || 0),
          isBlocked: client.client_isBlocked ?? false,
          createdAt: formatDateTime(client.client_createdAt),
          updatedAt: client.client_updatedAt ? formatDateTime(client.client_updatedAt) : null,
        }
      }).filter(client => client !== null)
      
      console.log('Mapped clients:', mapped)
      return mapped
    } catch (error) {
      console.error('Error fetching clients:', error)
      console.error('Error response:', error.response?.data)
      console.error('Error status:', error.response?.status)
      throw error
    }
  }

  return {
    getAllClients,
  }
}

const formatDateTime = (dateTimeString) => {
  if (!dateTimeString) return null
  try {
    const date = new Date(dateTimeString)
    return date.toLocaleString('ru-RU', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    })
  } catch (e) {
    return dateTimeString
  }
}
