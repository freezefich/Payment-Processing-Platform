<script setup>
import axios from "axios";
import { ref, computed } from "vue";
import { useRouter } from "vue-router";

const router = useRouter();

const currentPassword = ref("");
const newPassword = ref("");
const confirm = ref("");
const loading = ref(false);
const ok = ref(false);
const errorMessage = ref("");

const showToast = ref(false);

const canSubmit = computed(
  () => newPassword.value.length >= 6 && newPassword.value === confirm.value
);

const submit = async () => {
  if (!canSubmit.value) return;

  loading.value = true;
  ok.value = false;
  errorMessage.value = "";

  try {
    const accessToken = localStorage.getItem("accessToken");
    if (!accessToken) throw new Error("Нет accessToken. Перезайдите в систему.");

    await axios.post(
      "/api/auth/password/change",
      {
        oldPassword: currentPassword.value,
        newPassword: newPassword.value,
      },
      {
        headers: {
          Authorization: `Bearer ${accessToken}`,
        },
      }
    );

    ok.value = true;

    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    localStorage.removeItem("isAuthenticated");

    showToast.value = true;

    setTimeout(() => {
      router.push("/login");
    }, 1200);
  } catch (e) {
    errorMessage.value =
      e?.response?.data?.message || e?.message || "Ошибка смены пароля";
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="login-wrapper">
    <v-card class="pa-8 pa-md-10" max-width="480" width="100%" elevation="12" rounded="xl">
      <div class="text-center mb-6">
        <h2 class="text-h5 font-weight-bold mb-2">Смена пароля</h2>
        <p class="text-body-2 text-medium-emphasis">Доступно только в админке.</p>
      </div>

      <v-form @submit.prevent="submit">
        <v-text-field
            v-model="currentPassword"
            type="password"
            label="Текущий пароль"
            prepend-inner-icon="mdi-lock-outline"
            variant="outlined"
            required
            color="#6d5efc"
            class="mb-3"
        />

        <v-text-field
            v-model="newPassword"
            type="password"
            label="Новый пароль"
            placeholder="Минимум 6 символов"
            prepend-inner-icon="mdi-lock-reset"
            variant="outlined"
            required
            color="#6d5efc"
            class="mb-3"
        />

        <v-text-field
            v-model="confirm"
            type="password"
            label="Повторите новый пароль"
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
          Сменить пароль
        </v-btn>

        <v-alert v-if="ok" type="success" variant="tonal" class="mt-4">
          Пароль успешно изменён.
        </v-alert>

        <v-alert v-if="errorMessage" type="error" variant="tonal" class="mt-4">
          {{ errorMessage }}
        </v-alert>
      </v-form>
    </v-card>

    <v-snackbar
        v-model="showToast"
        color="success"
        timeout="1500"
        location="top right"
    >
      Пароль изменён, войдите заново
    </v-snackbar>
  </div>
</template>
