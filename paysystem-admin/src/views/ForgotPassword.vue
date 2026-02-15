<script setup>
import axios from "axios";
import { ref } from "vue";

const email = ref("");
const loading = ref(false);
const done = ref(false);
const errorMessage = ref("");

const submit = async () => {
  loading.value = true;
  errorMessage.value = "";
  done.value = false;

  try {
    await axios.post("/api/auth/password/reset/request", { email: email.value });
    done.value = true;
  } catch (e) {
    errorMessage.value = e?.response?.data?.message || "Не удалось отправить письмо";
  } finally {
    loading.value = false;
  }
};
</script>


<template>
  <div class="login-wrapper">
    <v-card class="pa-8 pa-md-10" max-width="480" width="100%" elevation="12" rounded="xl">
      <div class="text-center mb-6">
        <h2 class="text-h5 font-weight-bold mb-2">Восстановление пароля</h2>
        <p class="text-body-2 text-medium-emphasis">
          Введите email — отправим ссылку для сброса (mock).
        </p>
      </div>

      <v-form @submit.prevent="submit">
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

        <v-btn type="submit" block size="large" color="#6d5efc" :loading="loading" class="text-none font-weight-bold">
          Отправить
        </v-btn>

        <v-alert v-if="done" type="success" variant="tonal" class="mt-4">
          Если email существует — письмо отправлено.
        </v-alert>

        <v-alert v-if="errorMessage" type="error" variant="tonal" class="mt-4">
          {{ errorMessage }}
        </v-alert>
      </v-form>

      <div class="text-center mt-4">
        <router-link to="/login">Назад к входу</router-link>
      </div>

      <div class="text-center mt-2 text-caption text-medium-emphasis">
        Пример: <router-link to="/reset-password?token=demo">перейти на сброс пароля</router-link>
      </div>
    </v-card>
  </div>
</template>
