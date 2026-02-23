import { useAuthStore } from '@/stores/auth.store'
import { ROLES } from '@/constants/role.js'

const ROUTE_ROLES = {
    'AdminServices': [ROLES.ADMIN, ROLES.MANAGER],
    'AdminAccounts': [ROLES.ADMIN, ROLES.MANAGER],
    'AdminClients': [ROLES.ADMIN, ROLES.MANAGER],
    'AdminPayments': [ROLES.ADMIN, ROLES.MANAGER, ROLES.INCIDENT_MANAGER],
}

export const requireAuth = (to, from, next) => {
    if (localStorage.getItem('isAuthenticated') !== 'true') {
        return next('/login')
    }

    const auth = useAuthStore()
    const allowed = ROUTE_ROLES[to.name]

    if (allowed && !allowed.includes(auth.userRole)) {
        return next('/admin')
    }

    next()
}