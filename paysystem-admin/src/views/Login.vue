<template>
  <div class="login-container">
    <h2>Вход в систему</h2>
    <form @submit.prevent="handleLogin">
      <div class="input-group">
        <label>Email:</label>
        <input type="email" v-model="email" required placeholder="admin@example.com" />
      </div>
      <div class="input-group">
        <label>Пароль:</label>
        <input type="password" v-model="password" required placeholder="123456" />
      </div>
      <button type="submit">Войти</button>
      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const email = ref('');
const password = ref('');
const errorMessage = ref('');
const router = useRouter();

// "Фейковая база данных"
const MOCK_USER = {
  email: 'admin@test.com',
  password: '123'
};

const handleLogin = () => {
  if (email.value === MOCK_USER.email && password.value === MOCK_USER.password) {
    // Сохраняем "флаг" входа (потом заменим на токен)
    localStorage.setItem('isAuthenticated', 'true');
    // Перенаправляем на админку
    router.push('/admin');
  } else {
    errorMessage.value = 'Неверный email или пароль';
  }
};
</script>

<style scoped>
.login-container {
  max-width: 400px;
  margin: 100px auto;
  padding: 20px;
  border: 1px solid #ccc;
  border-radius: 8px;
}
.input-group {
  margin-bottom: 15px;
  display: flex;
  flex-direction: column;
}
.error {
  color: red;
  margin-top: 10px;
}
button {
  width: 100%;
  padding: 10px;
  cursor: pointer;
}
</style>