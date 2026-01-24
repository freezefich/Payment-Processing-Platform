<template>
  <div class="login-container">
    <h2>Вход в систему</h2>
    <form @submit.prevent="handleLogin">
      <div class="input-group">
        <label>Email:</label>
        <input type="email" v-model="email" required placeholder="Введите адрес электронной почты" />
      </div>
      <div class="input-group">
        <label>Пароль:</label>
        <input type="password" v-model="password" required placeholder="Введите пароль" />
      </div>
      <!-- Кнопка теперь имеет класс для стилизации, если захочешь -->
      <button type="submit" class="login-button">Войти</button>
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

const MOCK_USER = {
  email: 'admin@test.com',
  password: '123'
};

const handleLogin = () => {
  if (email.value === MOCK_USER.email && password.value === MOCK_USER.password) {
    localStorage.setItem('isAuthenticated', 'true');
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
  padding: 30px;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  font-family: Arial, sans-serif;
}

h2 {
  text-align: center;
  color: #333;
  margin-bottom: 20px;
}

.input-group {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
}

.input-group label {
  margin-bottom: 5px;
  font-weight: bold;
  color: #555;
}

input {
  padding: 12px;
  border: 1px solid #ccc;
  border-radius: 6px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.3s;
}

input:focus {
  border-color: #4CAF50;
}

.login-button {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  font-weight: bold;
  color: white;
  background-color: #4CAF50;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  outline: none;
}


.login-button:hover {
  background-color: #45a049;
  box-shadow: 0 2px 8px rgba(76, 175, 80, 0.4);
}

.login-button:active {
  background-color: #3e8e41;
  transform: scale(0.98);
}

.error {
  color: #d32f2f;
  background: #ffebee;
  padding: 10px;
  border-radius: 4px;
  margin-top: 15px;
  text-align: center;
  font-size: 14px;
}
</style>