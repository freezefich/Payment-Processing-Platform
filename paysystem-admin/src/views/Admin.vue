<script setup>
import { onMounted, computed, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth.store'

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
  if (!auth.user) auth.initMock()
})

watch(collapsed, (v) => {
  localStorage.setItem('admin_drawer_collapsed', v ? '1' : '0')
})

const userName = computed(() => auth.userName)
const userRole = computed(() => auth.userRole)
const userInitial = computed(() => auth.userInitial)

const menuItems = [
  {
    title: 'Клиенты',
    value: 'clients',
    path: '/admin/clients',
    icon: 'mdi-account-group',
    badge: 10
  },
  {
    title: 'Сервисы',
    value: 'services',
    path: '/admin/services',
    icon: 'mdi-cog',
    badge: 7
  },
  {
    title: 'Реквизиты',
    value: 'accounts',
    path: '/admin/accounts',
    icon: 'mdi-credit-card',
    badge: 10
  }
]

const activeSection = computed(() => {
  const match = menuItems.find((item) => route.path.startsWith(item.path))
  return match?.value ?? 'services'
})

const handleMenuClick = (path) => {
  router.push(path).catch(() => {})
}

const handleLogout = () => {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <v-app>
    <v-app-bar app height="64" elevation="0" class="topbar-dark">
      <div class="topbar">
        <div class="topbar-left">
          <div class="brand">
            <v-icon color="white" size="40" class="logo-icon">mdi-bank-transfer</v-icon>
          </div>
        </div>

        <div class="topbar-right">
          <v-chip size="small" variant="tonal" class="role-chip d-none d-md-inline-flex" prepend-icon="mdi-shield-account">
            {{ userRole }}
          </v-chip>

          <div class="topbar-sep"></div>

          <div class="user-box">
            <div class="user-hello">{{ userName }}</div>

            <v-menu location="bottom end" offset="8">
              <template #activator="{ props }">
                <v-avatar v-bind="props" size="34" class="user-avatar">
                  <span class="user-initial">{{ userInitial }}</span>
                </v-avatar>
              </template>

              <v-list class="user-menu" density="compact" min-width="180">
                <v-list-item class="user-menu-item" prepend-icon="mdi-account-circle">
                  <v-list-item-title>Профиль</v-list-item-title>
                </v-list-item>
                <v-list-item class="user-menu-item" prepend-icon="mdi-cog">
                  <v-list-item-title>Настройки</v-list-item-title>
                </v-list-item>
                <v-divider />
                <v-list-item
                    class="user-menu-item user-menu-logout"
                    prepend-icon="mdi-logout"
                    @click="handleLogout"
                >
                  <v-list-item-title>Выйти</v-list-item-title>
                </v-list-item>
              </v-list>
            </v-menu>
          </div>
        </div>
      </div>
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
        <div class="drawer-header-row">
          <div class="drawer-titles" v-if="!collapsed">
            <p class="brand-title-left">PaySystem</p>
            <p class="brand-subtitle">Админ панель</p>
          </div>

          <v-btn
              icon
              size="x-small"
              class="drawer-toggle"
              elevation="2"
              @click="toggleDrawer"
          >
            <v-icon size="16">
              {{ collapsed ? 'mdi-chevron-right' : 'mdi-chevron-left' }}
            </v-icon>
          </v-btn>
        </div>
      </div>

      <v-divider class="my-3 divider" />

      <v-list density="compact" nav class="nav-list">
        <v-list-item
            v-for="item in menuItems"
            :key="item.value"
            :value="item.value"
            :active="activeSection === item.value"
            :prepend-icon="item.icon"
            rounded="lg"
            class="nav-item"
            @click="handleMenuClick(item.path)"
        >
          <template #append v-if="!collapsed">
            <v-badge :content="item.badge" color="primary" inline />
          </template>
          <v-list-item-title v-if="!collapsed">
            {{ item.title }}
          </v-list-item-title>
        </v-list-item>
      </v-list>

      <template #append>
        <div class="drawer-footer" v-if="!collapsed">
          <v-divider class="divider mb-3" />
          <div class="footer-info">
            <v-icon size="16" class="mr-2">mdi-information-outline</v-icon>
            <span class="footer-text">Версия 1.0.0</span>
          </div>
        </div>
      </template>
    </v-navigation-drawer>

    <v-main class="main-content">
      <div class="content-wrapper">
        <div class="content-container">
          <router-view />
        </div>
      </div>
    </v-main>
  </v-app>
</template>

<style scoped>
.topbar-dark {
  background: #2f3f4f;
  color: #eaf0f6;
}

.topbar {
  width: 100%;
  padding: 0 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.topbar-left, .topbar-right {
  display: flex;
  align-items: center;
}

.topbar-right { gap: 12px; }

.brand {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.logo-icon {
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.logo-icon:hover {
  transform: scale(1.15) rotate(5deg);
  opacity: 0.9;
}

.topbar-sep {
  width: 1px;
  height: 22px;
  background: rgba(255, 255, 255, 0.18);
}

.user-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-hello { font-weight: 600; }

.user-avatar {
  background: #6d5efc;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.user-avatar:hover {
  transform: scale(1.1);
}

.user-initial {
  font-weight: 800;
  color: #fff;
}

.drawer {
  background: #0f1f3a;
  color: #e5e7eb;
  overflow: visible !important;
}

.drawer :deep(.v-navigation-drawer__content) {
  overflow: visible !important;
}

.drawer-header {
  padding: 24px 20px 12px;
  position: relative;
}

.brand-title-left {
  margin: 0;
  font-weight: 700;
  font-size: 18px;
  color: #ffffff;
}

.brand-subtitle {
  margin: 4px 0 0;
  color: #b3c1d1;
  font-size: 13px;
}

.divider { border-color: rgba(255, 255, 255, 0.08); }

.nav-list { padding: 0 10px; }

.nav-item {
  color: #e5e7eb;
  margin: 4px 0;
  transition: all 0.3s ease;
}

.nav-item:hover {
  transform: translateX(8px);
  background: rgba(255, 255, 255, 0.05);
}

.nav-item.v-list-item--active {
  background: rgba(109, 94, 252, 0.25);
  transform: translateX(4px);
}

.main-content {
  background: #f5f6fa;
  min-height: 100vh;
}

.content-wrapper { padding: 24px; }

.content-container {
  max-width: 1280px;
  margin: 0 auto;
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.drawer-header-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.drawer-toggle {
  position: absolute;
  right: -14px;
  top: 32px;
  background: #0f1f3a !important;
  color: #ffffff !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  z-index: 100;
  width: 28px !important;
  height: 28px !important;
  transition: all 0.3s ease;
}

.drawer-toggle:hover {
  background: #1a2b4a !important;
  border-color: rgba(255, 255, 255, 0.5) !important;
}

.user-menu-logout { color: #d32f2f; }

.drawer-footer {
  padding: 16px 20px;
}

.footer-info {
  display: flex;
  align-items: center;
  color: #b3c1d1;
  font-size: 12px;
}

.footer-text {
  opacity: 0.7;
}
</style>