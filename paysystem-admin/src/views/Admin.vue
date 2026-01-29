<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const DRAWER_WIDTH = 260

const menuItems = [
  { title: 'Клиенты', value: 'clients', path: '/admin/clients' },
  { title: 'Сервисы', value: 'services', path: '/admin/services' },
  { title: 'Реквизиты', value: 'requisites', path: '/admin/requisites' },
]

const activeSection = computed(() => {
  const match = menuItems.find((item) => route.path.startsWith(item.path))
  return match?.value ?? 'services'
})

const handleMenuClick = (path) => {
  router.push(path).catch(() => {})
}

const handleLogout = () => {
  localStorage.removeItem('isAuthenticated')
  router.push('/login')
}
</script>

<template>
  <v-app>
    <v-navigation-drawer
        app
        permanent
        :width="DRAWER_WIDTH"
        class="drawer"
    >
      <div class="drawer-header">
        <p class="brand-title">PaySystem</p>
        <p class="brand-subtitle">Админ панель</p>
      </div>

      <v-divider class="my-3 divider" />

      <v-list density="compact" nav>
        <v-list-item
            v-for="item in menuItems"
            :key="item.value"
            :value="item.value"
            :active="activeSection === item.value"
            rounded="lg"
            class="nav-item"
            @click="handleMenuClick(item.path)"
        >
          <v-list-item-title>{{ item.title }}</v-list-item-title>
        </v-list-item>
      </v-list>

      <template #append>
        <div class="logout-block">
          <v-btn
              block
              color="primary"
              variant="elevated"
              @click="handleLogout"
          >
            Выход
          </v-btn>
        </div>
      </template>
    </v-navigation-drawer>

    <v-main class="main-content">
      <div class="content-wrapper">
        <router-view />
      </div>
    </v-main>
  </v-app>
</template>

<style scoped>
.drawer {
  background: #0f1f3a;
  color: #e5e7eb;
}

.drawer-header {
  padding: 24px 20px 12px;
}

.brand-title {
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

.nav-item {
  color: #e5e7eb;
}

.nav-item.v-list-item--active {
  background: rgba(255, 255, 255, 0.12);
}

.logout-block {
  padding: 16px;
}

.main-content {
  background: #f5f6fa;
  min-height: 100vh;
}

.content-wrapper {
  padding: 24px;
  box-sizing: border-box;
}
</style>
