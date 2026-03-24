import api from './api'
import {formatDateTime} from '@/utils/dateTimeFormatter.js'

export const useClientsService = () => {
    const getAllClients = async () => {
        try {
            const response = await api.get('/clients')

            if (!response.data || !Array.isArray(response.data)) return []

            return response.data.map(client => {
                if (!client) return null
                return {
                    id: client.client_id,
                    name: client.client_name,
                    username: client.client_username,
                    balance: parseFloat(client.client_balance || 0),
                    isBlocked: client.client_isBlocked ?? false,
                    createdAt: formatDateTime(client.client_createdAt),
                    updatedAt: client.client_updatedAt ? formatDateTime(client.client_updatedAt) : null,
                }
            }).filter(client => client !== null)
        } catch (error) {
            throw error
        }
    }

    const createClient = async (clientData) => {
        try {
            const response = await api.post('/clients', {
                name: clientData.name,
                username: clientData.username,
                password: clientData.password,
                initialBalance: clientData.initialBalance
            })

            const client = response.data
            return {
                id: client.client_id,
                name: client.client_name,
                username: client.client_username,
                balance: parseFloat(client.client_balance || 0),
                isBlocked: client.client_isBlocked ?? false,
                createdAt: formatDateTime(client.client_createdAt),
                updatedAt: null,
            }
        } catch (error) {
            throw error
        }
    }

    const updateClient = async (id, clientData) => {
        try {
            const response = await api.put(`/clients/${id}`, {
                name: clientData.name,
                password: clientData.password || null,
                balance: clientData.balance,
                isBlocked: clientData.isBlocked
            })
            return response.data
        } catch (error) {
            throw error
        }
    }

    const updateBalance = async (clientId, balanceData) => {
        try {
            await api.post(`/clients/${clientId}/balance`, {
                type: balanceData.type,
                amount: balanceData.amount,
                comment: balanceData.comment
            })
        } catch (error) {
            throw error
        }
    }

    const deleteClient = async (id) => {
        try {
            await api.delete(`/clients/${id}`)
        } catch (error) {
            throw error
        }
    }


    const getClientIps = async (clientId) => {
        const response = await api.get(`/clients/${clientId}`)
        return response.data.client_allowedIps || []
    }

    const addClientIp = async (clientId, ip) => {
        const response = await api.put(`/clients/${clientId}`, {
            addAllowedIps: [ip]
        })
        return response.data.client_allowedIps || []
    }

    const removeClientIp = async (clientId, ipId) => {
        const response = await api.put(`/clients/${clientId}`, {
            removeAllowedIpIds: [ipId]
        })
        return response.data.client_allowedIps || []
    }

    const toggleClientIp = async (clientId, ipId, active) => {
        const response = await api.put(`/clients/${clientId}`, {
            updateAllowedIps: [{ id: ipId, active }]
        })
        return response.data.client_allowedIps || []
    }

    return {
        getAllClients,
        createClient,
        updateClient,
        updateBalance,
        deleteClient,
        getClientIps,
        addClientIp,
        removeClientIp,
        toggleClientIp,
    }

}