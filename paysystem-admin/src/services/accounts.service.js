import api from './api'
import {formatDateTime} from '@/utils/dateTimeFormatter.js'

export const useAccountsService = () => {
    const getAllAccounts = async (page = 0, size = 20) => {
        try {
            const response = await api.get('/accounts', {
                params: {page, size}
            })

            if (!response.data) return []

            let accountsArray = []

            if (Array.isArray(response.data)) {
                accountsArray = response.data
            } else if (response.data.content && Array.isArray(response.data.content)) {
                accountsArray = response.data.content
            } else if (response.data._embedded) {
                const embeddedKey = Object.keys(response.data._embedded)[0]
                accountsArray = response.data._embedded[embeddedKey] || []
            } else {
                return []
            }

            if (accountsArray.length === 0) return []

            return accountsArray
                .filter(account => account !== null)
                .map(account => ({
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
                }))
        } catch (error) {
            throw error
        }
    }

    const createAccount = async (accountData) => {
        try {
            const response = await api.post('/accounts', {
                serviceId: accountData.serviceId,
                requisite: accountData.requisite,
                fullName: accountData.fullName,
                balance: accountData.balance
            })

            const account = response.data
            return {
                id: account.account_id,
                serviceId: account.account_service_id,
                serviceName: account.serviceName || 'Неизвестный сервис',
                requisite: account.account_requisite,
                fullName: account.account_full_name,
                balance: parseFloat(account.account_balance || 0),
                enabled: account.account_enabled ?? true,
                createdAt: formatDateTime(account.account_created_at),
                updatedAt: null,
                removedAt: null,
            }
        } catch (error) {
            throw error
        }
    }

    const updateAccount = async (id, accountData) => {
        try {
            const response = await api.put(`/accounts/${id}`, {
                fullName: accountData.fullName,
                balance: accountData.balance,
                enabled: accountData.enabled
            })
            return response.data
        } catch (error) {
            throw error
        }
    }

    const deleteAccount = async (id) => {
        try {
            await api.delete(`/accounts/${id}`)
        } catch (error) {
            throw error
        }
    }

    return {
        getAllAccounts,
        createAccount,
        updateAccount,
        deleteAccount
    }
}