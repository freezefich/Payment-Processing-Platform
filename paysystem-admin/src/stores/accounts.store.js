import { defineStore } from 'pinia'
import { useAccountsService } from '@/services/accounts.service'
import { useServicesStore } from './services.store'

const accountsService = useAccountsService()

export const useAccountsStore = defineStore('accounts', {
  state: () => ({
    items: [],
    loading: false,
    error: null,
  }),

  getters: {
    allAccounts(state) {
      try {
        const servicesStore = useServicesStore()
        return state.items.map(account => {
          const service = servicesStore.allServices.find(s => s.id === account.serviceId)
          return {
            ...account,
            serviceName: service?.name || 'Неизвестный сервис'
          }
        })
      } catch (error) {
        return state.items.map(account => ({
          ...account,
          serviceName: account.serviceName || 'Неизвестный сервис'
        }))
      }
    }
  },

  actions: {
    async fetchAccounts(page = 0, size = 20) {
      this.loading = true
      this.error = null
      try {
        this.items = await accountsService.getAllAccounts(page, size)
      } catch (error) {
        const errorMessage = error.response?.data?.error_message 
          || error.response?.data?.message 
          || error.message 
          || 'Ошибка при загрузке аккаунтов'
        this.error = errorMessage
        console.error('Error fetching accounts:', error)
        throw error
      } finally {
        this.loading = false
      }
    },
  },
})
