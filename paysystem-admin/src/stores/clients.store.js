import {defineStore} from 'pinia'
import {useClientsService} from '@/services/clients.service'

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
                throw error
            } finally {
                this.loading = false
            }
        },

        async addClient(clientData) {
            this.loading = true
            this.error = null
            try {
                const newClient = await clientsService.createClient(clientData)
                this.items.unshift(newClient)
                return newClient
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка при создании клиента'
                throw error
            } finally {
                this.loading = false
            }
        },

        async editClient(id, formData) {
            this.loading = true
            this.error = null
            try {
                const updated = await clientsService.updateClient(id, formData)
                const index = this.items.findIndex(item => item.id === id)
                if (index !== -1) {
                    this.items[index] = {
                        ...this.items[index],
                        name: updated.client_name,
                        balance: parseFloat(updated.client_balance || 0),
                        isBlocked: updated.client_isBlocked
                    }
                }
                return updated
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка при обновлении клиента'
                throw error
            } finally {
                this.loading = false
            }
        },

        async removeClient(id) {
            this.loading = true
            this.error = null
            try {
                await clientsService.deleteClient(id)
                this.items = this.items.filter(item => item.id !== id)
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка при удалении клиента'
                throw error
            } finally {
                this.loading = false
            }
        }
    }
})