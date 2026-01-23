<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router';

const router = useRouter();

const logout = () => {
  localStorage.removeItem('isAuthenticated');
  router.push('/login');
};

const menuItems = [
  { title: 'Клиенты', value: 'clients' },
  { title: 'Сервисы', value: 'services' },
  { title: 'Реквизиты', value: 'requisites' },
]

const activeSection = ref(menuItems[0].value)

const activeTitle = computed(
  () => menuItems.find((item) => item.value === activeSection.value)?.title ?? ''
)
</script>

<template>
  <v-app>
    <v-layout class="admin-layout">
      <v-navigation-drawer width="260" permanent class="drawer">
        <div class="drawer-header">
          <p class="brand-title">PaySystem</p>
          <p class="brand-subtitle">Админ панель</p>
           <button @click="logout">Выйти</button>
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
            @click="activeSection = item.value"
          >
            <v-list-item-title>{{ item.title }}</v-list-item-title>
          </v-list-item>
        </v-list>

        <template #append>
          <div class="logout-block">
            <v-btn block color="primary" variant="elevated" href="/login">
              Выход
            </v-btn>
          </div>
        </template>
      </v-navigation-drawer>

      <v-main>
        <div class="content-shell">
          <div class="content-header">
            <h1>{{ activeTitle }}</h1>
            <p class="content-subtitle">Базовый контейнер для будущего контента.</p>
          </div>

          <v-card class="content-card" variant="outlined">
            <v-card-text>
              <p>
                Здесь будет отображаться информация выбранного раздела. Сейчас это статическая заглушка.
              </p>
              <p class="muted">
                Используйте меню слева, чтобы выбрать нужный раздел. Кнопка "Выход" временно ведет на
                /login.
              </p>
            </v-card-text>
          </v-card>
        </div>
      </v-main>
    </v-layout>
  </v-app>
</template>

<style scoped>
.admin-layout {
  background: #f5f6fa;
  min-height: 100vh;
}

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

.content-shell {
  padding: 32px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.content-header h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #1f2933;
}

.content-subtitle {
  margin: 8px 0 0;
  color: #4b5563;
}

.content-card {
  background: #ffffff;
}

.muted {
  color: #6b7280;
  margin-top: 8px;
}
</style>
