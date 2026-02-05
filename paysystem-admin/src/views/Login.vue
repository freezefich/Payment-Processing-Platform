<template>
  <div class="login-wrapper">
    <div class="login-container">
      <div class="login-header">
        <div class="login-logo">
          <v-icon size="80" color="#6d5efc" class="wallet-icon">mdi-bank-transfer</v-icon>
        </div>
        <h2>PaySystem</h2>
        <p class="login-subtitle">Вход в административную панель</p>
      </div>

      <form @submit.prevent="handleLogin">
        <div class="input-group">
          <v-text-field
              v-model="email"
              type="email"
              label="Email"
              placeholder="Введите email"
              prepend-inner-icon="mdi-email-outline"
              variant="outlined"
              required
              color="#6d5efc"
          />
        </div>

        <div class="input-group">
          <v-text-field
              v-model="password"
              :type="showPassword ? 'text' : 'password'"
              label="Пароль"
              placeholder="Введите пароль"
              prepend-inner-icon="mdi-lock-outline"
              variant="outlined"
              required
              color="#6d5efc"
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
        </div>

        <v-btn
            type="submit"
            class="login-button"
            block
            size="large"
            prepend-icon="mdi-login"
            color="#6d5efc"
            :loading="loading"
        >
          Войти
        </v-btn>

        <v-alert
            v-if="errorMessage"
            type="error"
            class="mt-4"
            icon="mdi-alert-circle"
            variant="tonal"
        >
          {{ errorMessage }}
        </v-alert>
      </form>

      <div class="login-footer">
        <v-icon size="16" class="mr-1">mdi-shield-check</v-icon>
        <span>Защищенное соединение</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const email = ref('');
const password = ref('');
const errorMessage = ref('');
const showPassword = ref(false);
const loading = ref(false);
const router = useRouter();

const MOCK_USER = {
  email: 'admin@test.com',
  password: '123'
};

const handleLogin = () => {
  loading.value = true;
  errorMessage.value = '';

  setTimeout(() => {
    if (email.value === MOCK_USER.email && password.value === MOCK_USER.password) {
      localStorage.setItem('isAuthenticated', 'true');
      router.push('/admin');
    } else {
      errorMessage.value = 'Неверный email или пароль';
      loading.value = false;
    }
  }, 800);
};
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.login-container {
  max-width: 420px;
  width: 100%;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  font-family: Arial, sans-serif;
  background: white;
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-logo {
  margin-bottom: 20px;
  display: inline-block;
}

.wallet-icon {
  animation: smoothPulse 7s ease-in-out infinite;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes smoothPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.02);
    opacity: 0.97;
  }
}

.login-logo:hover .wallet-icon {
  animation: none;
  transform: scale(1.06) rotate(3deg);
}

.login-header h2 {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  color: #333;
}

.login-subtitle {
  margin: 8px 0 0;
  color: #666;
  font-size: 14px;
}

.input-group {
  margin-bottom: 16px;
}

.login-button {
  margin-top: 8px;
  text-transform: none;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.login-footer {
  margin-top: 24px;
  text-align: center;
  color: #999;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>