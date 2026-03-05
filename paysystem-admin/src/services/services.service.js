import api from './api'

export const useServicesService = () => {
    const getAllServices = async () => {
        try {
            const response = await api.get('/services')

            if (!response.data || !Array.isArray(response.data)) {
                return []
            }

            return response.data.map(service => {
                if (!service) return null
                return {
                    id: service.service_id,
                    name: service.service_name,
                    enabled: service.service_enabled ?? true,
                    createdat: service.service_createdAt,
                    updatedat: service.service_updatedAt,
                    removedat: service.service_removedAt || null,
                }
            }).filter(service => service !== null)
        } catch (error) {
            throw error
        }
    }

    const createService = async (serviceData) => {
        try {
            const response = await api.post('/services', {
                name: serviceData.name,
                description: serviceData.description || "",
                enabled: serviceData.enabled ?? true
            })

            const service = response.data
            return {
                id: service.service_id,
                name: service.service_name,
                enabled: service.service_enabled ?? true,
                createdat: service.service_createdAt,
                updatedat: null,
                removedat: null,
            }
        } catch (error) {
            throw error
        }
    }

    const updateService = async (id, serviceData) => {
        try {
            const response = await api.put(`/services/${id}`, {
                name: serviceData.name,
                enabled: serviceData.enabled
            })
            return response.data
        } catch (error) {
            throw error
        }
    }

    const deleteService = async (id) => {
        try {
            await api.delete(`/services/${id}`)
        } catch (error) {
            throw error
        }
    }

    return {
        getAllServices,
        createService,
        updateService,
        deleteService
    }
}