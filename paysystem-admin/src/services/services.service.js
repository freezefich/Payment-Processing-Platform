import api from './api'

export const useServicesService = () => {
  const getAllServices = async () => {
    try {
      console.log('Fetching services from API...')
      const response = await api.get('/services')
      console.log('Services response:', response.data)
      
      if (!response.data) {
        console.warn('No data in services response')
        return []
      }
      
      if (!Array.isArray(response.data)) {
        console.error('Services response is not an array:', response.data)
        return []
      }
      
      const mapped = response.data.map(service => {
        if (!service) {
          console.warn('Null service in array')
          return null
        }
        
        return {
          id: service.service_id,
          name: service.service_name,
          enabled: true,
          createdat: new Date().toISOString(),
          updatedat: new Date().toISOString(),
          removedat: null,
        }
      }).filter(service => service !== null)
      
      console.log('Mapped services:', mapped)
      return mapped
    } catch (error) {
      console.error('Error fetching services:', error)
      console.error('Error response:', error.response?.data)
      console.error('Error status:', error.response?.status)
      throw error
    }
  }

  return {
    getAllServices,
  }
}
