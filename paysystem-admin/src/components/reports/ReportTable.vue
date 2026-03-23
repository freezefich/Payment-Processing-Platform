<template>
  <div class="card">
    <div class="tableWrap">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Дата создания</th>
            <th>Клиент</th>
            <th>Сервис</th>
            <th>Реквизиты</th>
            <th class="right">Сумма</th>
            <th>Статус</th>
            <th>Дата завершения</th>
          </tr>
        </thead>

        <tbody v-if="loading">
          <tr><td colspan="8" class="muted">Загрузка...</td></tr>
        </tbody>

        <tbody v-else-if="rows.length === 0">
          <tr><td colspan="8" class="muted">Нет данных</td></tr>
        </tbody>

        <tbody v-else>
          <tr v-for="r in rows" :key="r.id">
            <td>{{ r.id }}</td>
            <td>{{ dt(r.createdAt) }}</td>
            <td>{{ r.clientUsername }}</td>
            <td>{{ r.serviceName }}</td>
            <td>{{ r.requisite }}</td>
            <td class="right">{{ money(r.amount) }}</td>
            <td><span class="badge" :class="badgeClass(r.status)">{{ r.status }}</span></td>
            <td>{{ dt(r.finalizedAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pager">
      <button class="btn" @click="prev" :disabled="loading || page <= 0">Назад</button>
      <div class="info">
        Стр. <b>{{ page + 1 }}</b> из <b>{{ totalPages }}</b> · Всего: <b>{{ total }}</b>
      </div>
      <button class="btn" @click="next" :disabled="loading || page >= totalPages - 1">Вперёд</button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  rows: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  page: { type: Number, default: 0 },
  size: { type: Number, default: 20 },
  total: { type: Number, default: 0 },
})
const emit = defineEmits(['pageChange'])

const totalPages = computed(() => Math.max(1, Math.ceil((props.total || 0) / (props.size || 20))))

function prev() { emit('pageChange', props.page - 1) }
function next() { emit('pageChange', props.page + 1) }

function money(v) {
  if (v === null || v === undefined) return '—'
  return Number(v).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}
function dt(v) {
  if (!v) return '—'
  return String(v).replace('T', ' ').slice(0, 19)
}
function badgeClass(s) {
  if (s === 'SUCCESS') return 'ok'
  if (s === 'FAILED' || s === 'REFUND_FAILED' || s === 'EXPIRED') return 'bad'
  if (s === 'IN_PROGRESS' || s === 'CREATED' || s === 'REFUND_IN_PROGRESS') return 'warn'
  if (s === 'REFUNDED') return 'refunded'
  return 'neutral'
}
</script>

<style scoped>
.card { background:#fff; border:1px solid #e6e6e6; border-radius: 14px; padding: 14px; }
.tableWrap { overflow:auto; }
.table { width:100%; border-collapse: collapse; }
th, td { padding: 10px; border-bottom:1px solid #eee; text-align:left; white-space: nowrap; }
.right { text-align:right; }
.muted { color:#888; text-align:center; padding: 18px; }
.badge { padding: 6px 10px; border-radius: 999px; font-size: 12px; border:1px solid #eee; }
.badge.ok { background:#eaf8ef; border-color:#cdeed8; }
.badge.bad { background:#fdecec; border-color:#f7caca; }
.badge.warn { background:#fff7e6; border-color:#ffe0a3; }
.badge.refunded { background:#e8f0fe; border-color:#b3c9fb; }
.badge.neutral { background:#f3f3f3; }
.pager { display:flex; align-items:center; justify-content:space-between; margin-top: 12px; }
.btn { padding: 10px 12px; border-radius:10px; border:1px solid #ddd; background:#fff; cursor:pointer; }
.btn:disabled { opacity:.6; cursor:not-allowed; }
.info { color:#444; }
</style>