import api from './api'

export const useAccountsService = () => {
  const getAllAccounts = async (page = 0, size = 20) => {
    try {
      console.log('Fetching accounts from API...', { page, size })
      const response = await api.get('/accounts', {
        params: { page, size }
      })
      
      console.log('Accounts response:', response.data)
      console.log('Response data type:', typeof response.data)
      console.log('Is array:', Array.isArray(response.data))
      
      if (!response.data) {
        console.warn('No data in accounts response')
        return []
      }
      
      let accountsArray = []
      
      if (Array.isArray(response.data)) {
        accountsArray = response.data
      } else if (response.data.content && Array.isArray(response.data.content)) {
        accountsArray = response.data.content
      } else if (response.data._embedded) {
        const embeddedKey = Object.keys(response.data._embedded)[0]
        accountsArray = response.data._embedded[embeddedKey] || []
      } else {
        console.error('Unknown accounts response format:', response.data)
        return []
      }
      
      console.log('Extracted accounts array:', accountsArray)
      console.log('Accounts count:', accountsArray.length)
      
      if (accountsArray.length === 0) {
        console.warn('Accounts array is empty')
        return []
      }
      
      const mapped = accountsArray.map(account => {
        if (!account) {
          console.warn('Null account in array')
          return null
        }
        
        return {
          id: account.account_id,
          serviceId: account.account_service_id,
          serviceName: account.serviceName || 'Неизвестный сервис', 
          requisite: account.account_requisite,
          fullName: account.account_full_name,
          balance: parseFloat(account.account_balance || 0),
          enabled: account.account_enabled ?? true,
          createdAt: formatDateTime(account.account_created_at),
          updatedAt: account.account_updated_at ? formatDateTime(account.account_updated_at) : null,
          removedAt: null, 
        }
      }).filter(account => account !== null)
      
      console.log('Mapped accounts:', mapped)
      return mapped
    } catch (error) {
      console.error('Error fetching accounts:', error)
      console.error('Error response:', error.response?.data)
      console.error('Error status:', error.response?.status)
      console.error('Error message:', error.message)
      throw error
    }
  }

  return {
    getAllAccounts,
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
