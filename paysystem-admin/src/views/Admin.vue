<script setup>
import {onMounted, computed, ref, watch} from 'vue'
import {useRouter, useRoute} from 'vue-router'
import {useAuthStore} from '../stores/auth.store'
import { ROLES } from '@/constants/role.js'

  const router = useRouter()
  const route = useRoute()
  const auth = useAuthStore()

  const DRAWER_WIDTH = 260
  const RAIL_WIDTH = 72
  const collapsed = ref(false)

  const toggleDrawer = () => {
    collapsed.value = !collapsed.value
  }

  onMounted(() => {
    const saved = localStorage.getItem('admin_drawer_collapsed')
    if (saved != null) collapsed.value = saved === '1'
  })

  watch(collapsed, (v) => {
    localStorage.setItem('admin_drawer_collapsed', v ? '1' : '0')
  })

  const userName = computed(() => auth.userName)
  const userRole = computed(() => auth.userRole)
  const userInitial = computed(() => auth.userInitial)
  const menuItems = [
    {
      title: 'Дашборд',
      value: 'dashboard',
      path: '/admin/dashboard',
      icon: 'mdi-view-dashboard',
      roles: [ROLES.ADMIN, ROLES.INCIDENT_MANAGER]
    },
    {
      title: 'Пользователи',
      value: 'users',
      path: '/admin/users',
      icon: 'mdi-account-multiple',
      roles: [ROLES.ADMIN]
    },
    {
      title: 'Клиенты',
      value: 'clients',
      path: '/admin/clients',
      icon: 'mdi-account-group',
      roles: [ROLES.ADMIN, ROLES.MANAGER]
    },
    {
      title: 'Сервисы',
      value: 'services',
      path: '/admin/services',
      icon: 'mdi-cog',
      roles: [ROLES.ADMIN, ROLES.MANAGER]
    },
    {
      title: 'Реквизиты',
      value: 'accounts',
      path: '/admin/accounts',
      icon: 'mdi-credit-card',
      roles: [ROLES.ADMIN, ROLES.MANAGER]
    },
    {
      title: 'Платежи',
      value: 'payments',
      path: '/admin/payments',
      icon: 'mdi-cash-multiple',
      roles: [ROLES.ADMIN, ROLES.MANAGER, ROLES.INCIDENT_MANAGER]
    },
    {
      title: 'Отчеты',
      value: 'reports',
      path: '/admin/reports',
      icon: 'mdi-chart-box',
      roles: [ROLES.ADMIN, ROLES.MANAGER, ROLES.INCIDENT_MANAGER]
    },
  ]

  const visibleMenuItems = computed(() => {
    const role = userRole.value
    return menuItems.filter(item => !item.roles || item.roles.includes(role))
  })

const activeSection = computed(() => {
  const match = menuItems.find((item) => route.path.startsWith(item.path))
  return match?.value ?? 'services'
})

const handleMenuClick = (path) => {
  router.push(path).catch(() => {
  })
}

const handleLogout = () => {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <v-app>
    <v-app-bar app height="64" elevation="0" color="#2f3f4f">
      <v-container fluid class="d-flex align-center justify-space-between pa-0 px-4">
        <v-icon color="white" size="40" class="logo-icon">mdi-bank-transfer</v-icon>

        <div class="d-flex align-center ga-4">
          <v-chip
              size="small"
              variant="tonal"
              prepend-icon="mdi-shield-account"
              class="d-none d-md-inline-flex"
          >
            {{ userRole }}
          </v-chip>

          <v-divider vertical class="topbar-divider"/>

          <div class="d-flex align-center ga-3">
            <span class="text-subtitle-2 font-weight-medium d-none d-sm-inline text-white">
              {{ userName }}
            </span>

            <v-menu location="bottom end" offset="8">
              <template #activator="{ props }">
                <v-avatar v-bind="props" size="36" color="#6d5efc" class="cursor-pointer">
                  <span class="text-subtitle-1 font-weight-bold">{{ userInitial }}</span>
                </v-avatar>
              </template>

              <v-list>
                <v-list-item prepend-icon="mdi-account-circle" link>
                  <v-list-item-title>Профиль</v-list-item-title>
                </v-list-item>
                <v-list-item prepend-icon="mdi-cog" link>
                  <v-list-item-title>Настройки</v-list-item-title>
                </v-list-item>
                <v-list-item prepend-icon="mdi-lock-reset" @click="router.push('/change-password')">
                  <v-list-item-title>Сменить пароль</v-list-item-title>
                </v-list-item>
                <v-divider class="my-1"/>
                <v-list-item prepend-icon="mdi-logout" class="text-error" @click="handleLogout">
                  <v-list-item-title>Выйти</v-list-item-title>
                </v-list-item>
              </v-list>
            </v-menu>
          </div>
        </div>
      </v-container>
    </v-app-bar>

    <v-navigation-drawer
        app
        permanent
        class="drawer"
        :width="DRAWER_WIDTH"
        :rail="collapsed"
        :rail-width="RAIL_WIDTH"
    >
      <div class="drawer-header">
        <v-btn
            icon
            size="small"
            variant="text"
            @click="toggleDrawer"
        >
          <v-icon size="20" color="white">
            {{ collapsed ? 'mdi-chevron-right' : 'mdi-chevron-left' }}
          </v-icon>
        </v-btn>

        <div v-show="!collapsed" class="drawer-brand">
          <p class="brand-title">PaySystem</p>
          <p class="brand-subtitle">Админ панель</p>
        </div>
      </div>

      <v-divider class="drawer-divider"/>

      <v-list density="compact" nav class="px-2 mt-2">
        <v-list-item
            v-for="item in visibleMenuItems"
            :key="item.value"
            :value="item.value"
            :active="activeSection === item.value"
            :prepend-icon="item.icon"
            rounded="lg"
            class="nav-item"
            @click="handleMenuClick(item.path)"
        >
          <v-list-item-title v-if="!collapsed">
            {{ item.title }}
          </v-list-item-title>

        </v-list-item>
      </v-list>

      <template #append>
        <div v-show="!collapsed" class="pa-4">
          <v-divider class="drawer-divider mb-3"/>
          <div class="text-caption text-medium-emphasis d-flex align-center">
            <v-icon size="16" class="mr-2">mdi-information-outline</v-icon>
            Версия 1.0.0
          </div>
        </div>
      </template>
    </v-navigation-drawer>

    <v-main class="main-bg">
      <v-container fluid class="pa-6">
        <div class="content-container">
          <router-view/>
        </div>
      </v-container>
    </v-main>
  </v-app>
</template>