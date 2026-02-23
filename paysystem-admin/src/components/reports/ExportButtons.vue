<template>
  <div class="card">
    <div class="row">
      <div class="title">Экспорт</div>
      <div class="actions">
        <button class="btn" @click="$emit('csv')" :disabled="loading || !hasData">CSV</button>
        <button class="btn" @click="$emit('xlsx')" :disabled="loading || !hasData">XLSX</button>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  loading: { type: Boolean, default: false },
  hasData: { type: Boolean, default: false },
})
defineEmits(['csv', 'xlsx'])
</script>

<style scoped>
.card { background:#fff; border:1px solid #e6e6e6; border-radius: 14px; padding: 14px; margin-bottom: 14px; }
.row { display:flex; justify-content:space-between; align-items:center; }
.title { font-weight: 800; }
.actions { display:flex; gap: 10px; }
.btn { padding: 10px 12px; border-radius:10px; border:1px solid #ddd; background:#fff; cursor:pointer; }
.btn:disabled { opacity:.6; cursor:not-allowed; }
</style>