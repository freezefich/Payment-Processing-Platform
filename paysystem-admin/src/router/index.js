import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Admin from '../views/Admin.vue'
import Accounts from '../components/Accounts.vue'
import Services from '../components/Services.vue'
import Clients from '../components/Clients.vue'
import ForgotPassword from '../views/ForgotPassword.vue'
import ResetPassword from '../views/ResetPassword.vue'
import ChangePassword from '../views/ChangePassword.vue'
import Payments from '../components/Payments.vue'
import ReportsView from '../views/ReportsView.vue'



const requireAuth = (to, from, next) => {
  if (localStorage.getItem('isAuthenticated') === 'true') {
    next()
  } else {
    next('/login')
  }
}

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    component: Login
  },
  {
    path: '/forgot-password',
    component: ForgotPassword
  },
  {
    path: '/reset-password',
    component: ResetPassword
  },
  {
    path: '/change-password',
    component: ChangePassword,
    beforeEnter: requireAuth
  },
  {
    path: '/admin',
    component: Admin,
    beforeEnter: requireAuth,
    children: [
      {
        path: '',
        redirect: '/admin/services'
      },
      {
        path: 'services',
        name: 'AdminServices',
        component: Services
      },
      {
        path: 'reports',
        name: 'AdminReports',
        component: ReportsView
      },
      {
        path: 'accounts',
        name: 'AdminAccounts',
        component: Accounts
      },
      {
        path: 'clients',
        name: 'AdminClients',
        component: Clients
      },
      {
        path: 'payments',
        name: 'AdminPayments',
        component: Payments
      }

    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
