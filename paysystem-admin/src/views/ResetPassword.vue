<script setup>
import axios from "axios";
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useNotifyStore } from "@/stores/notify.store.js";

const route = useRoute();
const router = useRouter();
const notify = useNotifyStore();

const token = computed(() => String(route.query.token || ""));
const newPassword = ref("");
const confirm = ref("");
const loading = ref(false);
const errorMessage = ref("");

const canSubmit = computed(() => newPassword.value.length >= 6 && newPassword.value === confirm.value);

const submit = async () => {
  if (!token.value) {
    errorMessage.value = "Нет token в ссылке (?token=...)";
    notify.error(errorMessage.value);
    return;
  }
  if (!canSubmit.value) return;

  loading.value = true;
  errorMessage.value = "";

  try {
    const { data } = await axios.post("/api/auth/password/reset/confirm", {
      token: token.value,
      newPassword: newPassword.value,
    });

    localStorage.setItem("accessToken", data.accessToken);
    localStorage.setItem("refreshToken", data.refreshToken);
    localStorage.setItem("isAuthenticated", "true");

    notify.success("Пароль успешно сброшен");
    router.push("/admin");
  } catch (e) {
    const msg = e?.response?.data?.message || "Ошибка сброса пароля";
    errorMessage.value = msg;
    notify.error(errorMessage.value);
  } finally {
    loading.value = false;
  }
};
</script>


<template>
  <div class="login-wrapper">
    <v-card class="pa-8 pa-md-10" max-width="480" width="100%" elevation="12" rounded="xl">
      <div class="text-center mb-6">
        <h2 class="text-h5 font-weight-bold mb-2">Сброс пароля</h2>
        <p class="text-body-2 text-medium-emphasis">Введите новый пароль (mock).</p>
      </div>

      <v-form @submit.prevent="submit">
        <v-text-field
            v-model="newPassword"
            type="password"
            label="Новый пароль"
            placeholder="Минимум 6 символов"
            prepend-inner-icon="mdi-lock-outline"
            variant="outlined"
            required
            color="#6d5efc"
            class="mb-3"
        />

        <v-text-field
            v-model="confirm"
            type="password"
            label="Повторите пароль"
            prepend-inner-icon="mdi-lock-check-outline"
            variant="outlined"
            required
            color="#6d5efc"
            class="mb-4"
        />

        <v-btn
            type="submit"
            block
            size="large"
            color="#6d5efc"
            :loading="loading"
            :disabled="!canSubmit"
            class="text-none font-weight-bold"
        >
          Сбросить пароль
        </v-btn>

      </v-form>

      <div class="text-center mt-4">
        <router-link to="/login">Назад к входу</router-link>
      </div>
    </v-card>
  </div>
</template>
