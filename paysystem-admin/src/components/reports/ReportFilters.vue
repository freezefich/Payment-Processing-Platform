<template>
  <div class="card">
    <div class="grid">
      <div class="field">
        <label>Дата от</label>
        <input type="date" v-model="local.dateFrom" :max="today" :disabled="loading" />
      </div>

      <div class="field">
        <label>Дата до</label>
        <input type="date" v-model="local.dateTo" :min="local.dateFrom" :max="today" :disabled="loading" />
      </div>

      <div class="field">
        <label>Статус</label>
        <select v-model="local.status" :disabled="loading">
          <option value="">Все статусы</option>
          <option value="SUCCESS">SUCCESS</option>
          <option value="FAILED">FAILED</option>
          <option value="REFUNDED">REFUNDED</option>
        </select>
      </div>

      <div class="field">
        <label>Service ID</label>
        <input type="number" min="0" v-model="local.serviceId" placeholder="например 1" :disabled="loading" />
      </div>

      <div class="field">
        <label>Client ID</label>
        <input type="number" min="0" v-model="local.clientId" placeholder="например 10" :disabled="loading" />
      </div>

      <div class="field">
        <label>Реквизит</label>
        <input v-model="local.requisite" placeholder="996..." :disabled="loading" />
      </div>

      <div class="field">
        <label>Сумма от</label>
        <input type="number" step="0.01" min="0" v-model="local.amountFrom" :disabled="loading" />
      </div>

      <div class="field">
        <label>Сумма до</label>
        <input type="number" step="0.01" min="0" v-model="local.amountTo" :disabled="loading" />
      </div>

      <div class="buttons">
        <button class="btn primary" @click="apply" :disabled="loading">Применить</button>
        <button class="btn" @click="onReset" :disabled="loading">Сброс</button>
      </div>
    </div>

    <div v-if="dateError" class="date-error">
      ⚠ {{ dateError }}
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'

const props = defineProps({
  filters: { type: Object, required: true },
  loading: { type: Boolean, default: false },
})
const emit = defineEmits(['apply', 'reset'])

const dateError = ref(null)
const today = new Date().toISOString().split('T')[0]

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

watch([() => local.dateFrom, () => local.dateTo], () => {
  validateDateRange()
})

function validateDateRange() {
  if (!local.dateFrom || !local.dateTo) {
    dateError.value = null
    return true
  }
  const from = new Date(local.dateFrom)
  const to = new Date(local.dateTo)
  const maxTo = new Date(from)
  maxTo.setMonth(maxTo.getMonth() + 1)
  if (to > maxTo) {
    dateError.value = 'Диапазон дат не может превышать 1 месяц'
    return false
  }
  dateError.value = null
  return true
}

function apply() {
  if (!validateDateRange()) return
  emit('apply', { ...local })
}

function onReset() {
  dateError.value = null
  emit('reset')
}
</script>

<style scoped>
.card { background:#fff; border:1px solid #e6e6e6; border-radius: 14px; padding: 14px; margin-bottom: 14px; }
.grid { display:grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; align-items: end; }
.field { display:flex; flex-direction:column; gap: 6px; }
label { font-size: 12px; color:#666; }
input, select { padding: 10px; border:1px solid #ddd; border-radius: 10px; background:#fff; }
.buttons { display:flex; gap: 10px; justify-content:flex-end; grid-column: span 4; }
.btn { padding: 10px 12px; border-radius:10px; border:1px solid #ddd; background:#fff; cursor:pointer; }
.btn.primary { background:#6c63ff; border-color:#6c63ff; color:#fff; }
.btn:disabled { opacity:.6; cursor:not-allowed; }
.date-error { margin-top: 10px; background: #fdecec; border: 1px solid #f7caca; border-radius: 10px; padding: 10px 14px; color: #c0392b; font-size: 13px; }
@media (max-width: 900px) { .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } .buttons { grid-column: span 2; } }
</style>