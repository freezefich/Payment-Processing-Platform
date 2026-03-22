import {defineStore} from 'pinia'
import {useAccountsService} from '@/services/accounts.service'
import {useServicesStore} from './services.store'

const accountsService = useAccountsService()

export const useAccountsStore = defineStore('accounts', {
    state: () => ({
        items: [],
        loading: false,
        error: null,
    }),

    getters: {
        allAccounts(state) {
            const servicesStore = useServicesStore()
            return state.items.map(account => {
                const service = servicesStore.allServices.find(s => s.id === account.serviceId)
                return {
                    ...account,
                    serviceName: service?.name || 'Неизвестный сервис'
                }
            })
        }
    },

    actions: {
        async fetchAccounts(page = 0, size = 20) {
            this.loading = true
            this.error = null
            try {
                this.items = await accountsService.getAllAccounts(page, size)
            } catch (error) {
                this.error = error.response?.data?.message || error.message || 'Ошибка загрузки'
                throw error
            } finally {
                this.loading = false
            }
        },

        async addAccount(accountData) {
            this.loading = true
            this.error = null
            try {
                const res = await accountsService.createAccount(accountData)

                const newAcc = {
                    id: res.id,
                    serviceId: res.serviceId,
                    serviceName: res.serviceName,
                    requisite: res.requisite,
                    fullName: res.fullName,
                    balance: res.balance,
                    enabled: res.enabled,
                    createdAt: res.createdAt,
                    updatedAt: res.updatedAt,
                    removedAt: null
                }

                this.items.unshift(newAcc)
                return newAcc
            } catch (error) {
                this.error = error.response?.data?.message || 'Ошибка создания'
                throw error
            } finally {
                this.loading = false
            }
        },

        async editAccount(id, formData) {
            console.log('Вызван метод editAccount для ID:', id)
            this.loading = true
            try {
                const updated = await accountsService.updateAccount(id, formData)
                const index = this.items.findIndex(item => item.id === id)
                if (index !== -1) {
                    this.items[index] = {
                        ...this.items[index],
                        fullName: updated.account_full_name,
                        balance: parseFloat(updated.account_balance || 0),
                        enabled: updated.account_enabled
                    }
                }
                return updated
            } catch (error) {
                this.error = error.response?.data?.message || error.message
                throw error
            } finally {
                this.loading = false
            }
        },

        async removeAccount(id) {
            try {
                await accountsService.deleteAccount(id)
                this.items = this.items.filter(item => item.id !== id)
            } catch (error) {
                this.error = error.response?.data?.message || error.message
                throw error
            }
        }
    }
})