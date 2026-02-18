<template>
  <div class="card">
    <div class="row">
      <div class="box">
        <div class="label">Всего платежей</div>
        <div class="value">{{ loading ? "..." : (data?.totalCount ?? "—") }}</div>
      </div>

      <div class="box">
        <div class="label">Сумма</div>
        <div class="value">{{ loading ? "..." : money(data?.totalAmount) }}</div>
      </div>

      <div class="box wide">
        <div class="label">По статусам</div>
        <div class="chips">
          <span v-for="(v,k) in (data?.byStatus || {})" :key="k" class="chip">{{ k }}: {{ v }}</span>
          <span v-if="!loading && !hasStatuses" class="muted">—</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  data: { type: Object, default: null },
  loading: { type: Boolean, default: false },
});

const hasStatuses = (() => {
  const m = props.data?.byStatus;
  return m && Object.keys(m).length > 0;
})();

function money(v) {
  if (v === null || v === undefined) return "—";
  return Number(v).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}
</script>

<style scoped>
.card { background:#fff; border:1px solid #e6e6e6; border-radius: 14px; padding: 14px; margin-bottom: 14px; }
.row { display:grid; grid-template-columns: 1fr 1fr 2fr; gap: 12px; }
.box { border:1px solid #eee; border-radius: 12px; padding: 12px; }
.box.wide { overflow: hidden; }
.label { font-size: 12px; color:#666; margin-bottom: 6px; }
.value { font-size: 20px; font-weight: 800; }
.chips { display:flex; gap:8px; flex-wrap:wrap; }
.chip { background:#f3f3ff; padding:6px 10px; border-radius: 999px; font-size: 13px; }
.muted { color:#999; }
@media (max-width: 900px) { .row { grid-template-columns: 1fr; } }
</style>
