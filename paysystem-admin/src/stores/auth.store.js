import { defineStore } from 'pinia'

const STORAGE_KEY = 'mockUser'

const DEFAULT_USER = {
    fullName: 'Erkin Koshoev',
    role: 'ADMIN',
}

export const useAuthStore = defineStore('auth', {
    state: () => ({
        user: null,
    }),

    getters: {
        userName: (s) => s.user?.fullName ?? '—',
        userRole: (s) => s.user?.role ?? '—',
        userInitial: (s) => (s.user?.fullName?.[0] ?? '?').toUpperCase(),
    },

    actions: {
        initMock() {
            const saved = localStorage.getItem(STORAGE_KEY)
            if (saved) {
                try {
                    this.user = JSON.parse(saved)
                    return
                } catch {
                }
            }

            this.user = DEFAULT_USER
            localStorage.setItem(STORAGE_KEY, JSON.stringify(DEFAULT_USER))
        },

        logout() {
            this.user = null
            localStorage.removeItem(STORAGE_KEY)
        },
    },
})
