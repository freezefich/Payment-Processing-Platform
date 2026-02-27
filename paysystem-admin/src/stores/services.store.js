import {defineStore} from 'pinia'
import {useServicesService} from '@/services/services.service'

const servicesService = useServicesService()

export const useServicesStore = defineStore('services', {
    state: () => ({
        items: [],
        loading: false,
        error: null,
    }),

    getters: {
        allServices() {
            return this.items
        },
        activeServices() {
            return this.items.filter((s) => s.enabled && !s.removedat)
        },
    },

    actions: {
        async fetchServices() {
            this.loading = true
            this.error = null
            try {
                this.items = await servicesService.getAllServices()
            } catch (error) {
                this.error = error.response?.data?.message || error.message || 'Ошибка при загрузке сервисов'
                throw error
            } finally {
                this.loading = false
            }
        },

        async addService(serviceData) {
            this.loading = true
            this.error = null
            try {
                const newService = await servicesService.createService(serviceData)
                this.items.unshift(newService)
                return newService
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка при создании сервиса'
                throw error
            } finally {
                this.loading = false
            }
        },

        async editService(id, serviceData) {
            this.loading = true
            this.error = null
            try {
                const updated = await servicesService.updateService(id, serviceData)
                const index = this.items.findIndex(item => item.id === id)
                if (index !== -1) {
                    this.items[index] = {
                        ...this.items[index],
                        name: updated.service_name,
                        enabled: updated.service_enabled
                    }
                }
                return updated
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка при обновлении сервиса'
                throw error
            } finally {
                this.loading = false
            }
        },

        async removeService(id) {
            this.loading = true
            this.error = null
            try {
                await servicesService.deleteService(id)
                this.items = this.items.filter(item => item.id !== id)
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка при удалении сервиса'
                throw error
            } finally {
                this.loading = false
            }
        }
    },
})