import axios from 'axios'
import { useAuthStore } from '@/stores/auth.store'
import { useNotifyStore } from '@/stores/notify.store.js'

const api = axios.create({
    baseURL: '/api',
    withCredentials: true,
    headers: {
        'Content-Type': 'application/json',
    },
})

const raw = axios.create({
    baseURL: '/api',
    withCredentials: true,
    headers: {
        'Content-Type': 'application/json',
    },
})

// lock + очередь запросов
let isRefreshing = false
let refreshQueue = []

function flushQueue(error, newAccessToken) {
    refreshQueue.forEach(({ resolve, reject, config }) => {
        if (error) {
            reject(error)
        } else {
            config.headers = config.headers ?? {}
            config.headers.Authorization = `Bearer ${newAccessToken}`
            resolve(api(config))
        }
    })
    refreshQueue = []
}

function toUserMessage(error) {
    const data = error?.response?.data

    if (typeof data === 'string' && data.trim()) return data
    if (data?.message) return data.message
    if (data?.error_message) return data.error_message
    if (data?.error) return data.error

    const status = error?.response?.status
    if (status === 400) return 'Некорректные данные. Проверьте поля.'
    if (status === 401) return 'Сессия истекла. Войдите заново.'
    if (status === 403) return 'Недостаточно прав для выполнения действия.'
    if (status === 404) return 'Ресурс не найден.'
    if (status >= 500) return 'Ошибка сервера. Попробуйте позже.'

    if (error?.code === 'ECONNABORTED') return 'Превышено время ожидания ответа.'
    return 'Ошибка сети. Проверьте интернет и попробуйте снова.'
}

api.interceptors.request.use(
    (config) => {
        const authStore = useAuthStore()
        const token = authStore.accessToken

        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }

        return config
    },
    (error) => Promise.reject(error)
)

api.interceptors.response.use(
    (response) => response,
    async (error) => {
        const status = error.response?.status
        const originalRequest = error.config

        if (!originalRequest) {
            try {
                useNotifyStore().error(toUserMessage(error))
            } catch (_) {}
            return Promise.reject(error)
        }

        const isAuthError = status === 401 || status === 403
        if (!isAuthError) {
            try {
                useNotifyStore().error(toUserMessage(error))
            } catch (_) {}
            return Promise.reject(error)
        }

        const url = originalRequest.url || ''
        if (
            url.includes('/auth/login') ||
            url.includes('/auth/refresh') ||
            url.includes('/auth/password/reset')
        ) {
            try {
                useNotifyStore().error(toUserMessage(error))
            } catch (_) {}
            return Promise.reject(error)
        }

        if (originalRequest._retry) {
            try {
                useNotifyStore().error(toUserMessage(error))
            } catch (_) {}
            return Promise.reject(error)
        }
        originalRequest._retry = true

        const authStore = useAuthStore()

        if (!authStore.refreshToken) {
            authStore.logout()
            window.location.href = '/login'
            return Promise.reject(error)
        }

        if (isRefreshing) {
            return new Promise((resolve, reject) => {
                refreshQueue.push({ resolve, reject, config: originalRequest })
            })
        }

        isRefreshing = true

        try {
            const refreshResp = await raw.post('/auth/refresh', {
                refreshToken: authStore.refreshToken,
            })

            const newAccess = refreshResp.data?.accessToken
            const newRefresh = refreshResp.data?.refreshToken

            if (!newAccess || !newRefresh) {
                throw new Error('Refresh response missing tokens')
            }

            authStore.accessToken = newAccess
            authStore.refreshToken = newRefresh
            authStore.isAuthenticated = true

            localStorage.setItem('accessToken', newAccess)
            localStorage.setItem('refreshToken', newRefresh)
            localStorage.setItem('isAuthenticated', 'true')

            flushQueue(null, newAccess)

            originalRequest.headers = originalRequest.headers ?? {}
            originalRequest.headers.Authorization = `Bearer ${newAccess}`
            return api(originalRequest)
        } catch (refreshError) {
            flushQueue(refreshError, null)

            authStore.logout()
            window.location.href = '/login'

            try {
                useNotifyStore().error('Сессия истекла. Войдите заново.')
            } catch (_) {}

            return Promise.reject(refreshError)
        } finally {
            isRefreshing = false
        }
    }
)

export default api