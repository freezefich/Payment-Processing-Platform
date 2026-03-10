<script setup>
import { computed, onMounted, ref } from 'vue'
import { usePaymentsStore } from '@/stores/payments.store.js'
import PaymentDetailsDialog from '@/components/PaymentDetailsDialog.vue'
import { PAYMENT_STATUS } from '@/constants/paymentStatus.js'
import { useNotifyStore } from '@/stores/notify.store.js'

const paymentsStore = usePaymentsStore()
const notify = useNotifyStore()

const headers =[
  { title: 'ID', key: 'id', width: '90px', align: 'start' },
  { title: 'Client ID', key: 'clientId', width: '110px', align: 'start' },
  { title: 'Service ID', key: 'serviceId', width: '110px', align: 'start' },
  { title: 'Реквизит', key: 'requisite', align: 'start' },
  { title: 'Сумма', key: 'amount', align: 'start' },
  { title: 'Статус', key: 'status', align: 'center' },
  { title: 'Создан', key: 'createdAt', align: 'start' },
  { title: 'Финализирован', key: 'finalizedAt', align: 'start' },
  { title: 'Действия', key: 'actions', align: 'end', sortable: false, width: '140px' }
]

const loading = computed(() => paymentsStore.loading)
const error = computed(() => paymentsStore.error)
const items = computed(() => paymentsStore.allPayments)

const page = computed(() => paymentsStore.page)
const size = computed(() => paymentsStore.size)
const totalPages = computed(() => paymentsStore.totalPages)

const STATUS_MAP = {
  [PAYMENT_STATUS.CREATED]: { color: 'info', icon: 'mdi-plus-circle' },
  [PAYMENT_STATUS.IN_PROGRESS]: { color: 'warning', icon: 'mdi-progress-clock' },
  [PAYMENT_STATUS.SUCCESS]: { color: 'success', icon: 'mdi-check-circle' },
  [PAYMENT_STATUS.FAILED]: { color: 'error', icon: 'mdi-close-circle' },[PAYMENT_STATUS.EXPIRED]: { color: 'grey', icon: 'mdi-timer-off' },[PAYMENT_STATUS.REFUND_IN_PROGRESS]: { color: 'warning', icon: 'mdi-cash-refund' },
  [PAYMENT_STATUS.REFUNDED]: { color: 'success', icon: 'mdi-cash-check' },
  [PAYMENT_STATUS.REFUND_FAILED]: { color: 'error', icon: 'mdi-cash-remove' },
}

const statusUi = (status) => ({
  color: STATUS_MAP[status]?.color || 'secondary',
  icon: STATUS_MAP[status]?.icon || 'mdi-help-circle',
  label: status,
})

const detailsOpen = ref(false)
const selectedPaymentId = ref(null)

const openDetails = (id) => {
  selectedPaymentId.value = id
  detailsOpen.value = true
}

const handleRefresh = async () => {
  try {
    await paymentsStore.fetchPayments()
  } catch (e) {
    notify.error('Ошибка сервера попробуйте позже')
  }
}

const goPrev = async () => {
  await paymentsStore.prevPage()
}

const goNext = async () => {
  await paymentsStore.nextPage()
}

onMounted(async () => {
  if (paymentsStore.items.length === 0) {
    await handleRefresh()
  }
})
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <div class="d-flex align-center ga-3">
        <v-icon size="32" color="#6d5efc">mdi-cash-multiple</v-icon>
        <h1>Платежи</h1>
      </div>

      <div class="d-flex ga-2">
        <v-btn icon variant="text" :loading="loading" @click="handleRefresh">
          <v-icon>mdi-refresh</v-icon>
        </v-btn>
      </div>
    </div>

    <v-card class="content-card" variant="outlined">
      <v-card-text>
        <!-- Верхнюю ручную пагинацию удалили -->

        <v-data-table
          :headers="headers"
          :items="items"
          :loading="loading"
          item-key="id"
          :items-per-page="size"
        >
          <template #item.amount="{ value }">
            <div class="amount-cell">
              <v-icon size="16" class="mr-1">mdi-currency-usd</v-icon>
              <span>{{ (value ?? 0).toFixed(2) }}</span>
            </div>
          </template>

          <template #item.status="{ value }">
            <v-chip :color="statusUi(value).color" :prepend-icon="statusUi(value).icon" variant="tonal" size="small">
              {{ statusUi(value).label }}
            </v-chip>
          </template>

          <template #item.finalizedAt="{ value }">
            <span>{{ value || '—' }}</span>
          </template>

          <template #item.actions="{ item }">
            <v-btn
              size="small"
              variant="tonal"
              color="#6d5efc"
              :disabled="loading"
              @click="openDetails(item.id)"
            >
              Детали
            </v-btn>
          </template>

          <!-- Используем слот #bottom, чтобы заменить дефолтную пагинацию на вашу серверную -->
          <template #bottom>
            <div class="d-flex align-center justify-space-between pt-4 pb-2">
              <div class="text-caption">
                Страница: <b>{{ page + 1 }}</b> / <b>{{ totalPages }}</b>
              </div>

              <div class="d-flex ga-2">
                <v-btn variant="text" :disabled="loading || page <= 0" @click="goPrev">
                  <v-icon start>mdi-chevron-left</v-icon>
                  Назад
                </v-btn>

                <v-btn variant="text" :disabled="loading || page + 1 >= totalPages" @click="goNext">
                  Вперёд
                  <v-icon end>mdi-chevron-right</v-icon>
                </v-btn>
              </div>
            </div>
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>

    <PaymentDetailsDialog
      v-model="detailsOpen"
      :payment-id="selectedPaymentId"
    />
  </div>
</template>