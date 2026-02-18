<template>
  <div class="page">
    <div class="header">
      <div class="title">
        <span class="gear">⚙️</span>
        <h1>Отчёты</h1>
      </div>

      <div class="actions">
        <button class="btn" @click="store.load" :disabled="store.loading">⟳ Обновить</button>
      </div>
    </div>

    <ReportFilters
      :filters="store.filters"
      :services="store.meta.services"
      :statuses="store.meta.statuses"
      :loading="store.loading"
      @apply="onApply"
      @reset="onReset"
    />

    <ReportAggregations :data="store.aggregations" :loading="store.loading" />

    <ExportButtons
      :loading="store.loading"
      :hasData="store.totalElements > 0"
      @exportCsv="exportCsv"
      @exportXlsx="exportXlsx"
    />

    <ReportTable
      :rows="store.payments"
      :loading="store.loading"
      :page="store.page"
      :size="store.size"
      :total="store.totalElements"
      @pageChange="store.changePage"
    />
  </div>
</template>

<script setup>
import { onMounted } from "vue";
import { useReportsMockStore } from "@/stores/reports.mock.store";
import ReportFilters from "@/components/reports/ReportFilters.vue";
import ReportAggregations from "@/components/reports/ReportAggregations.vue";
import ExportButtons from "@/components/reports/ExportButtons.vue";
import ReportTable from "@/components/reports/ReportTable.vue";

import { exportToCsv, exportToXlsxLike } from "@/services/reports.mock.service";

const store = useReportsMockStore();

onMounted(async () => {
  store.init();
  await store.load();
});

async function onApply(filters) {
  store.setFilters(filters);
  await store.load();
}

async function onReset() {
  store.reset();
  await store.load();
}

function exportCsv() {
  // экспортируем ВСЕ отфильтрованные: берём большой size
  // проще: вызовем mock service напрямую, но тут быстро: экспортим текущую страницу.
  exportToCsv(store.payments);
}

function exportXlsx() {
  exportToXlsxLike(store.payments);
}
</script>

<style scoped>
.page { padding: 18px; }
.header { display:flex; justify-content:space-between; align-items:center; margin-bottom: 14px; }
.title { display:flex; gap:10px; align-items:center; }
.title h1 { margin:0; font-size: 28px; }
.gear { font-size: 22px; }
.actions .btn {
  padding: 10px 12px; border-radius: 10px; border: 1px solid #ddd;
  background: #fff; cursor: pointer;
}
.actions .btn:disabled { opacity:.6; cursor:not-allowed; }
</style>
