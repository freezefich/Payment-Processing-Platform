<template>
  <div class="card">
    <div class="grid">
      <div class="field">
        <label>Дата от</label>
        <input type="datetime-local" v-model="local.dateFrom" :disabled="loading" />
      </div>

      <div class="field">
        <label>Дата до</label>
        <input type="datetime-local" v-model="local.dateTo" :disabled="loading" />
      </div>

      <div class="field">
        <label>Статус</label>
        <input v-model="local.status" placeholder="SUCCESS / FAILED ..." :disabled="loading" />
      </div>

      <div class="field">
        <label>Service ID</label>
        <input type="number" v-model="local.serviceId" placeholder="например 1" :disabled="loading" />
      </div>

      <div class="field">
        <label>Client ID</label>
        <input type="number" v-model="local.clientId" placeholder="например 10" :disabled="loading" />
      </div>

      <div class="field">
        <label>Реквизит</label>
        <input v-model="local.requisite" placeholder="996..." :disabled="loading" />
      </div>

      <div class="field">
        <label>Сумма от</label>
        <input type="number" step="0.01" v-model="local.amountFrom" :disabled="loading" />
      </div>

      <div class="field">
        <label>Сумма до</label>
        <input type="number" step="0.01" v-model="local.amountTo" :disabled="loading" />
      </div>

      <div class="buttons">
        <button class="btn primary" @click="apply" :disabled="loading">Применить</button>
        <button class="btn" @click="$emit('reset')" :disabled="loading">Сброс</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, watch } from 'vue'

const props = defineProps({
  filters: { type: Object, required: true },
  loading: { type: Boolean, default: false },
})
const emit = defineEmits(['apply', 'reset'])

const local = reactive({
  dateFrom: props.filters.dateFrom || '',
  dateTo: props.filters.dateTo || '',
  status: props.filters.status || '',
  serviceId: props.filters.serviceId || '',
  clientId: props.filters.clientId || '',
  requisite: props.filters.requisite || '',
  amountFrom: props.filters.amountFrom || '',
  amountTo: props.filters.amountTo || '',
})

watch(
  () => props.filters,
  (f) => {
    local.dateFrom = f.dateFrom || ''
    local.dateTo = f.dateTo || ''
    local.status = f.status || ''
    local.serviceId = f.serviceId || ''
    local.clientId = f.clientId || ''
    local.requisite = f.requisite || ''
    local.amountFrom = f.amountFrom || ''
    local.amountTo = f.amountTo || ''
  },
  { deep: true }
)

function apply() {
  emit('apply', { ...local })
}
</script>

<style scoped>
.card { background:#fff; border:1px solid #e6e6e6; border-radius: 14px; padding: 14px; margin-bottom: 14px; }
.grid { display:grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; align-items: end; }
.field { display:flex; flex-direction:column; gap: 6px; }
label { font-size: 12px; color:#666; }
input { padding: 10px; border:1px solid #ddd; border-radius: 10px; }
.buttons { display:flex; gap: 10px; justify-content:flex-end; grid-column: span 4; }
.btn { padding: 10px 12px; border-radius:10px; border:1px solid #ddd; background:#fff; cursor:pointer; }
.btn.primary { background:#6c63ff; border-color:#6c63ff; color:#fff; }
.btn:disabled { opacity:.6; cursor:not-allowed; }
@media (max-width: 900px) { .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } .buttons { grid-column: span 2; } }
</style>