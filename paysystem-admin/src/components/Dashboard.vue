<script setup>
import { onMounted, ref, computed } from "vue";
import { getDashboardMetrics } from "../services/dashboard.service.js";

const loading = ref(false);
const error = ref("");
const period = ref("7d");

const metrics = ref({
  totalPayments: 0,
  successPayments: 0,
  failedPayments: 0,
  rollbackPayments: 0,
  manualFinalizations: 0,
});

const cards = computed(() => [
  { title: "Всего платежей", value: metrics.value.totalPayments, icon: "mdi-cash-multiple" },
  { title: "Успешные", value: metrics.value.successPayments, icon: "mdi-check-circle-outline" },
  { title: "Ошибки", value: metrics.value.failedPayments, icon: "mdi-alert-circle-outline" },
  { title: "Rollback", value: metrics.value.rollbackPayments, icon: "mdi-backup-restore" },
  { title: "Ручные финализации", value: metrics.value.manualFinalizations, icon: "mdi-account-check-outline" },
]);

const load = async () => {
  loading.value = true;
  error.value = "";

  try {
    metrics.value = await getDashboardMetrics(period.value);
  } catch (e) {
    error.value = e?.message || "Не удалось загрузить метрики";
  } finally {
    loading.value = false;
  }
};

onMounted(load);
</script>

<template>
  <div>
    <div class="d-flex align-center justify-space-between mb-4">
      <div>
        <h2 class="text-h5 font-weight-bold">Дашборд</h2>
        <div class="text-body-2 text-medium-emphasis">Ключевые метрики платежной системы</div>
      </div>

      <div class="d-flex ga-2">
        <v-select
            v-model="period"
            :items="[
            { title: 'Сегодня', value: 'today' },
            { title: '7 дней', value: '7d' },
            { title: '30 дней', value: '30d' }
          ]"
            item-title="title"
            item-value="value"
            density="compact"
            variant="outlined"
            style="max-width: 160px"
            @update:modelValue="load"
        />
        <v-btn variant="outlined" prepend-icon="mdi-refresh" @click="load" :loading="loading">
          Обновить
        </v-btn>
      </div>
    </div>

    <v-alert v-if="error" type="error" variant="tonal" class="mb-4">
      {{ error }}
    </v-alert>

    <v-row>
      <v-col v-for="c in cards" :key="c.title" cols="12" sm="6" md="4" lg="3">
        <v-card rounded="xl" elevation="10" class="pa-4">
          <div class="d-flex align-center justify-space-between">
            <div>
              <div class="text-caption text-medium-emphasis">{{ c.title }}</div>
              <div class="text-h5 font-weight-bold mt-1">
                <span v-if="!loading">{{ c.value }}</span>
                <v-skeleton-loader v-else type="text" />
              </div>
            </div>
            <v-icon size="34" color="#6d5efc">{{ c.icon }}</v-icon>
          </div>
        </v-card>
      </v-col>
    </v-row>
  </div>
</template>