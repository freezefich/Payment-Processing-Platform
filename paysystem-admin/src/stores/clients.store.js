import { defineStore } from 'pinia'
import { useClientsService } from '@/services/clients.service'

const clientsService = useClientsService()

export const useClientsStore = defineStore('clients', {
    state: () => ({
        items: [],
        loading: false,
        error: null,
    }),

    getters: {
        allClients(state) {
            return state.items
        },
    },

    actions: {
        async fetchClients() {
            this.loading = true
            this.error = null
            try {
                this.items = await clientsService.getAllClients()
            } catch (error) {
                const errorMessage = error.response?.data?.error_message 
                    || error.response?.data?.message 
                    || error.message 
                    || 'Ошибка при загрузке клиентов'
                this.error = errorMessage
                console.error('Error fetching clients:', error)
                throw error
            } finally {
                this.loading = false
            }
        },
    },
})
