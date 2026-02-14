<script setup>
import { ref, computed } from "vue";

const currentPassword = ref("");
const newPassword = ref("");
const confirm = ref("");
const loading = ref(false);
const ok = ref(false);
const errorMessage = ref("");

const canSubmit = computed(() => newPassword.value.length >= 6 && newPassword.value === confirm.value);

const submit = () => {
  if (!canSubmit.value) return;

  loading.value = true;
  ok.value = false;
  errorMessage.value = "";

  setTimeout(() => {
    // mock: пароль "изменили"
    ok.value = true;
    loading.value = false;

    currentPassword.value = "";
    newPassword.value = "";
    confirm.value = "";
  }, 700);
};
</script>

<template>
  <div class="login-wrapper">
    <v-card class="pa-8 pa-md-10" max-width="480" width="100%" elevation="12" rounded="xl">
      <div class="text-center mb-6">
        <h2 class="text-h5 font-weight-bold mb-2">Смена пароля</h2>
        <p class="text-body-2 text-medium-emphasis">Доступно только в админке (mock).</p>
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
  </div>
</template>
