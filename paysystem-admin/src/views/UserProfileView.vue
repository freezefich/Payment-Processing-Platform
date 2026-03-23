<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth.store'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = async () => {
  await authStore.logout()
  router.push('/login')
}
</script>

<template>
  <v-container max-width="600" class="py-8">
    <v-btn variant="text" prepend-icon="mdi-arrow-left" class="text-none mb-4" @click="router.back()">
      Назад
    </v-btn>

    <v-card>
      <v-card-title class="d-flex align-center ga-3 pa-6 pb-2">
        <v-avatar color="#6d5efc" size="48">
          <span class="text-h6 text-white">{{ authStore.userInitial }}</span>
        </v-avatar>
        <span class="text-h6">Профиль</span>
      </v-card-title>

      <v-card-text class="pa-6 pt-2">
        <v-list density="compact">
          <v-list-item prepend-icon="mdi-account-outline">
            <span class="text-caption text-medium-emphasis">Электронная почта</span>
            <div class="font-weight-medium">{{ authStore.userName }}</div>
          </v-list-item>
          <v-list-item prepend-icon="mdi-shield-account-outline">
            <span class="text-caption text-medium-emphasis">Роль</span>
            <div class="font-weight-medium">{{ authStore.userRoleLabel }}</div>
          </v-list-item>
        </v-list>

        <v-divider class="my-2" />

        <v-list-item prepend-icon="mdi-lock-reset" title="Сменить пароль" subtitle="Изменить текущий пароль аккаунта"
          rounded="lg" @click="router.push('/change-password')">
          <template #append>
            <v-icon>mdi-chevron-right</v-icon>
          </template>
        </v-list-item>
        <v-divider class="my-4" />
        <v-list-item prepend-icon="mdi-logout" title="Выйти" subtitle="Завершить текущую сессию" rounded="lg"
          class="text-error" @click="handleLogout">
          <template #append>
            <v-icon color="error">mdi-chevron-right</v-icon>
          </template>
        </v-list-item>
      </v-card-text>
    </v-card>
  </v-container>
</template>