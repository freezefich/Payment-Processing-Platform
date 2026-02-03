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
  { title: 'Клиенты', value: 'clients', path: '/admin/clients' },
  { title: 'Сервисы', value: 'services', path: '/admin/services' },
  { title: 'Реквизиты', value: 'accounts', path: '/admin/accounts' }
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
            <div class="brand-logo">
              <span class="logo-placeholder">LOGO</span>
            </div>
          </div>
        </div>

        <div class="topbar-right">
          <v-chip size="small" variant="tonal" class="role-chip d-none d-md-inline-flex">
            Role: {{ userRole }}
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
                <v-list-item class="user-menu-item" title="Профиль" />
                <v-divider />
                <v-list-item class="user-menu-item user-menu-logout" title="Выйти" @click="handleLogout" />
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
            <svg
                viewBox="0 0 24 24"
                width="16"
                height="16"
                fill="none"
                stroke="currentColor"
                stroke-width="3"
                stroke-linecap="round"
                stroke-linejoin="round"
                style="transition: transform 0.3s ease"
                :style="{ transform: collapsed ? 'rotate(180deg)' : 'rotate(0deg)' }"
            >
              <polyline points="15 18 9 12 15 6"></polyline>
            </svg>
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
            rounded="lg"
            class="nav-item"
            @click="handleMenuClick(item.path)"
        >
          <v-list-item-title>
            {{ collapsed ? item.title.charAt(0) : item.title }}
          </v-list-item-title>
        </v-list-item>
      </v-list>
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
}

.brand-logo {
  width: 54px;
  height: 30px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px dashed rgba(255, 255, 255, 0.2);
}

.logo-placeholder {
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.4);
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
}

.drawer--rail .nav-item { text-align: center; }

.nav-item.v-list-item--active {
  background: rgba(255, 255, 255, 0.12);
}

.main-content {
  background: #f5f6fa;
  min-height: 100vh;
}

.content-wrapper { padding: 24px; }

.content-container {
  max-width: 1280px;
  margin: 0 auto;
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
</style>