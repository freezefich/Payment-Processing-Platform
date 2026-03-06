import { defineStore } from 'pinia'
import { useAuthService } from '@/services/auth.service'
import { jwtDecode } from 'jwt-decode'
import { ROLES, resolveRole } from '@/constants/role.js'

const authService = useAuthService()

const STORAGE_KEY = 'user'
const TOKEN_KEY = 'accessToken'
const REFRESH_TOKEN_KEY = 'refreshToken'
const AUTH_KEY = 'isAuthenticated'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        user: null,
        accessToken: null,
        refreshToken: null,
        isAuthenticated: false,
    }),

    getters: {
        userName: (s) => s.user?.fullName ?? s.user?.username ?? 'Unknown',
        userRole: (s) => s.user?.role ?? null,
        userRoles: (s) => s.user?.roles ?? [],
        userInitial: (s) => {
            const name = s.user?.fullName ?? s.user?.username ?? 'U'
            return name[0].toUpperCase()
        },

        isAdmin: (s) =>
            (s.user?.roles ?? []).includes(ROLES.ADMIN) ||
            s.user?.role === ROLES.ADMIN,

        isManager: (s) =>
            (s.user?.roles ?? []).includes(ROLES.MANAGER) ||
            s.user?.role === ROLES.MANAGER,

        isIncidentManager: (s) =>
            (s.user?.roles ?? []).includes(ROLES.INCIDENT_MANAGER) ||
            s.user?.role === ROLES.INCIDENT_MANAGER,

        isLoggedIn: (s) => s.isAuthenticated && s.accessToken !== null,
        getAccessToken: (s) => s.accessToken,
    },

    actions: {
        init() {
            const savedUser = localStorage.getItem(STORAGE_KEY)
            const savedToken = localStorage.getItem(TOKEN_KEY)
            const savedRefreshToken = localStorage.getItem(REFRESH_TOKEN_KEY)
            const isAuth = localStorage.getItem(AUTH_KEY) === 'true'

            if (savedUser && savedToken && isAuth && savedRefreshToken) {
                try {
                    this.user = JSON.parse(savedUser)
                    this.accessToken = savedToken
                    this.refreshToken = savedRefreshToken
                    this.isAuthenticated = true
                } catch (_) {
                    this.clearAuth()
                }
            }
        },

        setTokens(access, refresh) {
            this.accessToken = access
            this.refreshToken = refresh
            this.isAuthenticated = true

            localStorage.setItem(TOKEN_KEY, access)
            localStorage.setItem(REFRESH_TOKEN_KEY, refresh)
            localStorage.setItem(AUTH_KEY, 'true')
        },

        clearAuth() {
            this.user = null
            this.accessToken = null
            this.refreshToken = null
            this.isAuthenticated = false

            localStorage.removeItem(TOKEN_KEY)
            localStorage.removeItem(REFRESH_TOKEN_KEY)
            localStorage.removeItem(AUTH_KEY)
            localStorage.removeItem(STORAGE_KEY)
        },

        async login(credentials) {
            try {
                const response = await authService.login(credentials)

                const access = response.data?.accessToken
                const refresh = response.data?.refreshToken

                if (!access || !refresh) {
                    throw new Error('Login response missing tokens')
                }

                const payload = jwtDecode(access)
                const roles = payload.roles || []

                this.user = {
                    username: credentials.email,
                    fullName: credentials.email,
                    role: resolveRole(roles), // старое поле оставляем
                    roles,                    // новое поле добавляем
                }

                localStorage.setItem(STORAGE_KEY, JSON.stringify(this.user))
                this.setTokens(access, refresh)

                return response.data
            } catch (error) {
                this.clearAuth()
                throw error
            }
        },

        async refresh() {
            if (!this.refreshToken) throw new Error('No refresh token')

            const resp = await authService.refresh({ refreshToken: this.refreshToken })

            const access = resp.data?.accessToken
            const refresh = resp.data?.refreshToken

            if (!access || !refresh) {
                throw new Error('Refresh response missing tokens')
            }

            this.setTokens(access, refresh)
            return resp.data
        },

        async logout() {
            const refresh = this.refreshToken

            this.clearAuth()

            try {
                if (refresh) await authService.logout({ refreshToken: refresh })
            } catch (_) {}
        },
    },
})