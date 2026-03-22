<script setup>
import { onMounted, ref, computed, watch } from "vue";
import { getDashboardMetrics } from "../services/dashboard.service.js";
import { useWebSocket } from '@/composables/useWebSocket'

const loading = ref(false);
const error = ref("");
const period = ref("7d");
const dateFrom = ref("");
const dateTo = ref("");
const useCustomRange = ref(false);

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

const today = new Date().toISOString().split("T")[0];
const rangeError = ref("");

const validateRange = () => {
  if (!useCustomRange.value) return true;
  if (!dateFrom.value || !dateTo.value) {
    rangeError.value = "";
    return false;
  }
  const from = new Date(dateFrom.value);
  const to = new Date(dateTo.value);
  if (from > to) {
    rangeError.value = "Дата начала не может быть позже даты конца";
    return false;
  }
  const diffMs = to - from;
  const diffDays = diffMs / (1000 * 60 * 60 * 24);
  if (diffDays > 31) {
    rangeError.value = "Диапазон не может превышать 1 месяц";
    return false;
  }
  rangeError.value = "";
  return true;
};

const load = async () => {
  if (!validateRange()) return;

  loading.value = true;
  error.value = "";

  try {
    if (useCustomRange.value && dateFrom.value && dateTo.value) {
      metrics.value = await getDashboardMetrics({
        dateFrom: dateFrom.value + "T00:00:00",
        dateTo: dateTo.value + "T23:59:59",
      });
    } else {
      metrics.value = await getDashboardMetrics({ period: period.value });
    }
  } catch (e) {
    error.value = "Ошибка сервера попробуйте позже";
  } finally {
    loading.value = false;
  }
};

watch(period, (val) => {
  if (val !== 'custom') {
    useCustomRange.value = false;
    dateFrom.value = "";
    dateTo.value = "";
    rangeError.value = "";
    load();
  } else {
    useCustomRange.value = true;
  }
});

watch([dateFrom, dateTo], () => {
  if (useCustomRange.value) load();
});

onMounted(load);

useWebSocket('/topic/payments', load)
</script>

<template>
  <div>
    <div class="d-flex align-center justify-space-between mb-4 flex-wrap ga-2">
      <div>
        <h2 class="text-h5 font-weight-bold">Дашборд</h2>
        <div class="text-body-2 text-medium-emphasis">Ключевые метрики платежной системы</div>
      </div>

      <div class="d-flex align-center flex-wrap ga-2">
        <v-select
            v-model="period"
            :items="[
              { title: 'Сегодня', value: 'today' },
              { title: '7 дней', value: '7d' },
              { title: '30 дней', value: '30d' },
              { title: 'Произвольный', value: 'custom' },
            ]"
            item-title="title"
            item-value="value"
            density="compact"
            variant="outlined"
            style="max-width: 160px; height: 40px"
            hide-details
        />

        <template v-if="useCustomRange">
          <v-text-field
              v-model="dateFrom"
              type="date"
              label="От"
              density="compact"
              variant="outlined"
              style="max-width: 170px"
              :max="today"
              hide-details
          />
          <v-text-field
              v-model="dateTo"
              type="date"
              label="До"
              density="compact"
              variant="outlined"
              style="max-width: 170px"
              :min="dateFrom"
              :max="today"
              hide-details
          />
        </template>

        <v-btn icon variant="text" :loading="loading" @click="load">
          <v-icon>mdi-refresh</v-icon>
        </v-btn>
      </div>
    </div>

    <div v-if="rangeError" class="date-error">⚠ {{ rangeError }}</div>
    <div v-if="error" class="date-error">⚠ {{ error }}</div>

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

<style scoped>
.date-error {
  margin-bottom: 16px;
  background: #fdecec;
  border: 1px solid #f7caca;
  border-radius: 10px;
  padding: 10px 14px;
  color: #c0392b;
  font-size: 13px;
}
</style>
