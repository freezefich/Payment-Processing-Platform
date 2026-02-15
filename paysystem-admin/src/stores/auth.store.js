import { defineStore } from 'pinia'
import { useAuthService } from '@/services/auth.service'

const authService = useAuthService() 

const STORAGE_KEY = 'user'
const TOKEN_KEY = 'accessToken'
const AUTH_KEY = 'isAuthenticated'

export const useAuthStore = defineStore('auth', {
    state: () => ({
        user: null,
        accessToken: null,
        isAuthenticated: false,
    }),

    getters: {
        userName: (s) => s.user?.fullName ?? s.user?.username ?? 'User',
        userRole: (s) => s.user?.role ?? 'USER',
        userInitial: (s) => {
            const name = s.user?.fullName ?? s.user?.username ?? 'U'
            return name[0].toUpperCase()
        },
        isLoggedIn: (s) => s.isAuthenticated && s.accessToken !== null,
        getAccessToken: (s) => s.accessToken,
    },

    actions: {
        init() {
            const savedUser = localStorage.getItem(STORAGE_KEY)
            const savedToken = localStorage.getItem(TOKEN_KEY)
            const isAuth = localStorage.getItem(AUTH_KEY) === 'true'

            if (savedUser && savedToken && isAuth) {
                try {
                    this.user = JSON.parse(savedUser)
                    this.accessToken = savedToken
                    this.isAuthenticated = true
                
                } catch (error) {
                    console.error('Failed to restore auth state:', error)
                    this.logout()
                }
            }
        },

        async login(credentials) {            
            try {
                const response = await authService.login(credentials)

                const token = response.data?.accessToken
                
                if (!token) {
                    throw new Error('Токен не получен от сервера')
                }
                
                this.accessToken = token
                this.isAuthenticated = true
                this.user = {
                    username: credentials.email,
                    fullName: credentials.email,
                    role: 'USER' // Можно декодировать из JWT токена при необходимости
                }

                localStorage.setItem(TOKEN_KEY, token)
                localStorage.setItem(AUTH_KEY, 'true')
                localStorage.setItem(STORAGE_KEY, JSON.stringify(this.user))

                return response.data
            } catch (error) {
                this.logout()
                throw error
            }
        },

        logout() {
            this.user = null
            this.accessToken = null
            this.isAuthenticated = false

            localStorage.removeItem(TOKEN_KEY)
            localStorage.removeItem(AUTH_KEY)
            localStorage.removeItem(STORAGE_KEY)
            
            authService.logout()
        }
    }
})