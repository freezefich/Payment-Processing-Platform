import { createRouter, createWebHistory } from 'vue-router'
import { requireAuth } from '@/services/auth.guard.service.js'
import Login from '../views/Login.vue'
import Admin from '../views/Admin.vue'
import Accounts from '../components/Accounts.vue'
import Services from '../components/Services.vue'
import Clients from '../components/Clients.vue'
import ForgotPassword from '../views/ForgotPassword.vue'
import ResetPassword from '../views/ResetPassword.vue'
import ChangePassword from '../views/ChangePassword.vue'
import Payments from '../components/Payments.vue'
import WelcomeView from '../views/WelcomeView.vue'
import Users from '../components/Users.vue'
import ReportsView from '../views/ReportsView.vue'
import Dashboard from '../components/Dashboard.vue'
import UserProfileView from '../views/UserProfileView.vue'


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
    path: '/profile',
    component: UserProfileView,
    beforeEnter: requireAuth
  },
  {
    path: '/admin',
    component: Admin,
    beforeEnter: requireAuth,
    children: [
      {
        path: '',
        name: 'Welcome',
        component: WelcomeView
      },
      {
        path: 'services',
        name: 'AdminServices',
        component: Services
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
        path: 'reports',
        name: 'AdminReports',
        component: ReportsView
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: Dashboard
      },
      {
        path: 'payments',
        name: 'AdminPayments',
        component: Payments
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: Users
      }
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
