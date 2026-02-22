import { defineStore } from 'pinia'
import { useUsersService } from '@/services/users.service'

const usersService = useUsersService()

export const useUsersStore = defineStore('users', {
    state: () => ({
        items: [],
        loading: false,
        error: null,
    }),

    getters: {
        allUsers: (s) => s.items,
    },

    actions: {
        async fetchUsers() {
            this.loading = true
            this.error = null
            try {
                this.items = await usersService.getAllUsers()
            } catch (e) {
                this.error = e?.message || 'Failed to load users'
            } finally {
                this.loading = false
            }
        },

        async createUser(payload) {
            this.loading = true
            this.error = null
            try {
                const created = await usersService.createUser(payload)
                this.items = [created, ...this.items]
                return created
            } catch (e) {
                this.error = e?.response?.data?.message || e?.message || 'Failed to create user'
                throw e
            } finally {
                this.loading = false
            }
        },

        async updateUser(id, payload) {
            this.loading = true
            this.error = null
            try {
                const updated = await usersService.updateUser(id, payload)
                this.items = this.items.map((u) => (u.id === id ? updated : u))
                return updated
            } catch (e) {
                this.error = e?.response?.data?.message || e?.message || 'Failed to update user'
                throw e
            } finally {
                this.loading = false
            }
        },

        async deleteUser(id) {
            this.loading = true
            this.error = null
            try {
                await usersService.deleteUser(id)
                this.items = this.items.filter((u) => u.id !== id)
            } catch (e) {
                this.error = e?.response?.data?.message || e?.message || 'Failed to delete user'
                throw e
            } finally {
                this.loading = false
            }
        },
    },
})