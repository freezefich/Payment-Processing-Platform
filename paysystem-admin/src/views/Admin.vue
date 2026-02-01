<script setup>
import { onMounted, computed, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '../stores/auth.store'

const router = useRouter()
const route = useRoute()

const DRAWER_WIDTH = 260

const auth = useAuthStore()

onMounted(() => {
  if (!auth.user) auth.initMock()
})

const userName = computed(() => auth.userName)
const userRole = computed(() => auth.userRole)
const userInitial = computed(() => auth.userInitial)

const menuItems = [
  { title: 'Клиенты', value: 'clients', path: '/admin/clients', icon: 'mdi-account-multiple-outline' },
  { title: 'Сервисы', value: 'services', path: '/admin/services', icon: 'mdi-apps' },
  { title: 'Реквизиты', value: 'accounts', path: '/admin/accounts', icon: 'mdi-bank-outline' }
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
              <v-icon icon="mdi-square-rounded" size="16" />
            </div>
            <div class="brand-title">Payment System</div>
          </div>
        </div>

        <div class="topbar-right">
          <v-chip
              size="small"
              variant="tonal"
              class="role-chip d-none d-md-inline-flex"
          >
            Role: {{ userRole }}
          </v-chip>

          <div class="topbar-sep"></div>

          <div class="user-box">
            <div class="user-hello">
              {{ userName }}
            </div>

            <v-menu location="bottom end" offset="8">
              <template #activator="{ props }">
                <v-avatar v-bind="props" size="34" class="user-avatar">
                  <span class="user-initial">{{ userInitial }}</span>
                </v-avatar>
              </template>

              <v-list
                  class="user-menu"
                  density="compact"
                  min-width="180"
              >
                <v-list-item
                    class="user-menu-item"
                    prepend-icon="mdi-account-outline"
                    title="Профиль"
                />

                <v-divider />

                <v-list-item
                    class="user-menu-item user-menu-logout"
                    prepend-icon="mdi-logout"
                    title="Выйти"
                    @click="handleLogout"
                />
              </v-list>
            </v-menu>

          </div>
        </div>
      </div>
    </v-app-bar>


    <v-navigation-drawer
        app
        permanent
        :width="DRAWER_WIDTH"
        class="drawer"
    >
      <div class="drawer-header">
        <p class="brand-title-left">PaySystem</p>
        <p class="brand-subtitle">Админ панель</p>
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
          <template #prepend>
            <v-icon :icon="item.icon" />
          </template>

          <v-list-item-title>{{ item.title }}</v-list-item-title>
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

.topbar-left,
.topbar-right {
  display: flex;
  align-items: center;
}

.topbar-right {
  gap: 12px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-logo {
  width: 26px;
  height: 26px;
  border-radius: 8px;
  display: grid;
  place-items: center;
  background: rgba(255, 255, 255, 0.08);
}

.brand-title {
  font-weight: 800;
  letter-spacing: 0.2px;
}

.role-chip {
  color: rgba(234, 240, 246, 0.92);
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

.user-hello {
  font-weight: 600;
  color: rgba(234, 240, 246, 0.95);
}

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
}

.drawer-header {
  padding: 24px 20px 12px;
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

.divider {
  border-color: rgba(255, 255, 255, 0.08);
}

.nav-list {
  padding: 0 10px;
}

.nav-item {
  color: #e5e7eb;
  margin: 4px 0;
  position: relative;
}

.nav-item.v-list-item--active {
  background: rgba(255, 255, 255, 0.12);
}

.nav-item.v-list-item--active::before {
  content: "";
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 4px;
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.9);
}

.main-content {
  background: #f5f6fa;
  min-height: 100vh;
}

.content-wrapper {
  padding: 24px;
  box-sizing: border-box;
}

.content-container {
  max-width: 1280px;
  margin: 0 auto;
}

.user-menu {
  padding: 4px 0;
  border-radius: 10px;
}

.user-menu-item {
  padding-left: 12px !important;
  padding-right: 16px;
  min-height: 40px;
  font-weight: 500;
}

.user-menu-item :deep(.v-list-item__content) {
  padding-inline-start: 0;
}

.user-menu-item:hover {
  background: rgba(0, 0, 0, 0.04);
}

.user-menu-logout {
  color: #d32f2f;
}

.user-menu-logout:hover {
  background: rgba(211, 47, 47, 0.08);
}

.user-menu-item :deep(.v-list-item) {
  padding-inline-start: 0 !important;
  padding-inline-end: 0 !important;
}

.user-menu-item :deep(.v-list-item__content) {
  padding-inline-start: 0 !important;
}

.user-menu-item :deep(.v-list-item__prepend) {
  padding-inline-start: 0 !important;
  margin-inline-end: 10px !important;
}

.user-menu-item :deep(.v-list-item__spacer) {
  width: 0 !important;
}

</style>
