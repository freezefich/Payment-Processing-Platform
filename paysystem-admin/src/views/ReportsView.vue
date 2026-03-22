<template>
  <div class="page">
    <div class="header">
      <div class="title">
        <h1>Отчёты по платежам</h1>
      </div>

      <div class="actions">
        <button class="btn" @click="store.load" :disabled="store.loading">⟳ Обновить</button>
      </div>
    </div>

    <div v-if="store.error" class="error-banner">
      ⚠ {{ store.error }}
    </div>

    <ReportFilters
      :filters="store.filters"
      :loading="store.loading"
      @apply="onApply"
      @reset="onReset"
    />

    <ReportAggregations :data="store.agg" :loading="store.loading" />

    <ExportButtons
      :loading="store.loading"
      :hasData="store.totalElements > 0"
      @csv="onCsv"
      @xlsx="onXlsx"
    />

    <ReportTable
      :rows="store.rows"
      :loading="store.loading"
      :page="store.page"
      :size="store.size"
      :total="store.totalElements"
      @pageChange="store.changePage"
    />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useReportsStore } from '@/stores/reports.store'
import { useNotifyStore } from '@/stores/notify.store.js'
import { downloadPaymentsCsv, downloadPaymentsXlsx } from '@/services/reports.service'

import ReportFilters from '@/components/reports/ReportFilters.vue'
import ReportAggregations from '@/components/reports/ReportAggregations.vue'
import ExportButtons from '@/components/reports/ExportButtons.vue'
import ReportTable from '@/components/reports/ReportTable.vue'

const store = useReportsStore()
const notify = useNotifyStore()

onMounted(async () => {
  await store.load()
})

async function onApply(filters) {
  store.setFilters(filters)
  await store.load()
}

async function onReset() {
  store.reset()
  await store.load()
}

async function onCsv() {
  if (!validateExportDateRange()) return
  try {
    await downloadPaymentsCsv(store.filters)
    notify.success('CSV успешно скачан')
  } catch (e) {
    const errorMessage = e?.response?.data?.error_message || e?.message || 'Ошибка при скачивании CSV'
    notify.error(errorMessage)
  }
}

async function onXlsx() {
  if (!validateExportDateRange()) return
  try {
    await downloadPaymentsXlsx(store.filters)
    notify.success('XLSX успешно скачан')
  } catch (e) {
    const errorMessage = e?.response?.data?.error_message || e?.message || 'Ошибка при скачивании XLSX'
    notify.error(errorMessage)
  }
}

function validateExportDateRange() {
  const { dateFrom, dateTo } = store.filters
  if (!dateFrom || !dateTo) {
    notify.warning('Для экспорта укажите дату от и дату до (диапазон не более 1 месяца)')
    return false
  }
  const from = new Date(dateFrom)
  const to = new Date(dateTo)
  const maxTo = new Date(from)
  maxTo.setMonth(maxTo.getMonth() + 1)
  if (to > maxTo) {
    notify.warning('Диапазон дат для экспорта не может превышать 1 месяц')
    return false
  }
  return true
}
</script>

<style scoped>
.page { padding: 18px; }
.header { display:flex; justify-content:space-between; align-items:center; margin-bottom: 14px; }
.title h1 { margin:0; font-size: 26px; }
.actions .btn {
  padding: 10px 12px; border-radius: 10px; border: 1px solid #ddd;
  background: #fff; cursor: pointer;
}
.actions .btn:disabled { opacity:.6; cursor:not-allowed; }
.error-banner {
  background: #fdecec;
  border: 1px solid #f7caca;
  border-radius: 10px;
  padding: 12px 16px;
  color: #c0392b;
  margin-bottom: 14px;
  font-size: 14px;
}
</style>


