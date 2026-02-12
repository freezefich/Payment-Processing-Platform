<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const email = ref('')
const password = ref('')
const errorMessage = ref('')
const showPassword = ref(false)
const loading = ref(false)
const router = useRouter()

const MOCK_USER = {
  email: 'admin@test.com',
  password: '123'
}

const handleLogin = () => {
  loading.value = true
  errorMessage.value = ''

  setTimeout(() => {
    if (email.value === MOCK_USER.email && password.value === MOCK_USER.password) {
      localStorage.setItem('isAuthenticated', 'true')
      router.push('/admin')
    } else {
      errorMessage.value = 'Неверный email или пароль'
      loading.value = false
    }
  }, 800)
}
</script>

<template>
  <div class="login-wrapper">
    <v-card class="pa-8 pa-md-10" max-width="480" width="100%" elevation="12" rounded="xl">
      <div class="text-center mb-8">
        <v-icon size="80" color="#6d5efc" class="mb-4 login-icon">
          mdi-bank-transfer
        </v-icon>
        <h2 class="text-h4 font-weight-bold mb-2">PaySystem</h2>
        <p class="text-body-2 text-medium-emphasis">
          Вход в административную панель
        </p>
      </div>

      <v-form @submit.prevent="handleLogin">
        <v-text-field
            v-model="email"
            type="email"
            label="Email"
            placeholder="Введите email"
            prepend-inner-icon="mdi-email-outline"
            variant="outlined"
            required
            color="#6d5efc"
            class="mb-3"
        />

        <v-text-field
            v-model="password"
            :type="showPassword ? 'text' : 'password'"
            label="Пароль"
            placeholder="Введите пароль"
            prepend-inner-icon="mdi-lock-outline"
            variant="outlined"
            required
            color="#6d5efc"
            class="mb-4"
        >
          <template #append-inner>
            <v-btn
                icon
                size="small"
                variant="text"
                @click="showPassword = !showPassword"
            >
              <v-icon>
                {{ showPassword ? 'mdi-eye-off' : 'mdi-eye' }}
              </v-icon>
            </v-btn>
          </template>
        </v-text-field>

        <v-btn
            type="submit"
            block
            size="large"
            prepend-icon="mdi-login"
            color="#6d5efc"
            :loading="loading"
            class="text-none font-weight-bold mb-4"
        >
          Войти
        </v-btn>

        <div class="text-center mt-3">
          <router-link to="/forgot-password">Забыли пароль?</router-link>
        </div>

        <v-alert
            v-if="errorMessage"
            type="error"
            icon="mdi-alert-circle"
            variant="tonal"
        >
          {{ errorMessage }}
        </v-alert>
      </v-form>

      <div class="text-center mt-4 text-caption text-medium-emphasis">
        <v-icon size="16" class="mr-1">mdi-shield-check</v-icon>
        Защищенное соединение
      </div>
    </v-card>
  </div>
</template>