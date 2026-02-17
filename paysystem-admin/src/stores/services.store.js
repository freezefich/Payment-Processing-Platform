import { defineStore } from 'pinia'
import { useServicesService } from '@/services/services.service'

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
                const errorMessage = error.response?.data?.error_message 
                    || error.response?.data?.message 
                    || error.message 
                    || 'Ошибка при загрузке сервисов'
                this.error = errorMessage
                console.error('Error fetching services:', error)
                throw error
            } finally {
                this.loading = false
            }
        },
    },
})
