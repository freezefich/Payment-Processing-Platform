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
import { downloadPaymentsCsv, downloadPaymentsXlsx } from '@/services/reports.service'

import ReportFilters from '@/components/reports/ReportFilters.vue'
import ReportAggregations from '@/components/reports/ReportAggregations.vue'
import ExportButtons from '@/components/reports/ExportButtons.vue'
import ReportTable from '@/components/reports/ReportTable.vue'

const store = useReportsStore()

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
  await downloadPaymentsCsv(store.filters)
}

async function onXlsx() {
  await downloadPaymentsXlsx(store.filters)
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
</style>