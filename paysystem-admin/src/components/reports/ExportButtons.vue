<template>
  <div class="card">
    <div class="row">
      <div class="title">Выгрузка</div>
      <div class="actions">
        <button class="btn" @click="$emit('exportCsv')" :disabled="loading || !hasData">CSV</button>
        <button class="btn" @click="$emit('exportXlsx')" :disabled="loading || !hasData">XLS/XLSX</button>
      </div>
    </div>
    <div class="hint">Сейчас экспортирует текущую страницу (потом подключим API экспорт).</div>
  </div>
</template>

<script setup>
defineProps({
  loading: { type: Boolean, default: false },
  hasData: { type: Boolean, default: false },
});
defineEmits(["exportCsv", "exportXlsx"]);
</script>

<style scoped>
.card { background:#fff; border:1px solid #e6e6e6; border-radius: 14px; padding: 14px; margin-bottom: 14px; }
.row { display:flex; justify-content:space-between; align-items:center; }
.title { font-weight: 800; }
.actions { display:flex; gap: 10px; }
.btn { padding: 10px 12px; border-radius:10px; border:1px solid #ddd; background:#fff; cursor:pointer; }
.btn:disabled { opacity:.6; cursor:not-allowed; }
.hint { margin-top: 8px; font-size: 12px; color:#777; }
</style>
