import api from './api'
import { formatDateTime } from '@/utils/dateTimeFormatter.js'

export const useUsersService = () => {
    const mapUser = (u) => ({
        id: u.id,
        email: u.email,
        enabled: u.enabled,
        createdAt: formatDateTime(u.createdAt),
        updatedAt: formatDateTime(u.updatedAt),
        lastLoginAt: formatDateTime(u.lastLoginAt),
        role: u.role ?? null,
    })

    const getAllUsers = async () => {
        const res = await api.get('/users')
        return (res.data || []).map(mapUser)
    }

    const createUser = async ({ email, password, role }) => {
        const res = await api.post('/users', { email, password, role })
        return mapUser(res.data)
    }

    const updateUser = async (id, payload) => {
        const res = await api.put(`/users/${id}`, payload)
        return mapUser(res.data)
    }

    const deleteUser = async (id) => {
        await api.delete(`/users/${id}`)
    }

    return { getAllUsers, createUser, updateUser, deleteUser }
}