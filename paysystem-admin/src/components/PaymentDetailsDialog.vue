<script setup>
import { computed, ref, watch } from 'vue'
import { usePaymentsStore } from '@/stores/payments.store.js'
import { useAuthStore } from '@/stores/auth.store'
import { PAYMENT_STATUS } from '@/constants/paymentStatus.js'
import { useNotifyStore } from '@/stores/notify.store.js'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  paymentId: { type: [Number, String], default: null },
})

const emit = defineEmits(['update:modelValue'])

const paymentsStore = usePaymentsStore()
const auth = useAuthStore()
const notify = useNotifyStore()

const canFinalize = computed(() => auth.isIncidentManager || auth.isAdmin)

const canRefund = computed(() => auth.isIncidentManager)
const canShowRefund = computed(() => payment.value?.status === PAYMENT_STATUS.SUCCESS)

const loading = ref(false)
const error = ref(null)
const payment = ref(null)

const showRefundForm = ref(false)
const refundReason = ref('')
const refundLoading = ref(false)

const isOpen = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v),
})

const load = async () => {
  if (!props.paymentId) return
  loading.value = true
  error.value = null
  try {
    payment.value = await paymentsStore.getPaymentById(props.paymentId)
  } catch (e) {
    error.value = 'Не удалось загрузить детали платежа'
    notify.error(error.value)
  } finally {
    loading.value = false
  }
}

watch(
    () => [props.modelValue, props.paymentId],
    async ([open]) => {
      if (open) {
        showRefundForm.value = false
        refundReason.value = ''
        await load()
      }
    }
)

const close = () => (isOpen.value = false)

const finalize = async () => {
  if (!payment.value) return
  loading.value = true
  error.value = null
  try {
    await paymentsStore.finalizePayment(payment.value.id)
    notify.success('Платёж успешно финализирован')
    await load()
  } catch (e) {
    error.value = 'Финализация не удалась'
    notify.error(error.value)
  } finally {
    loading.value = false
  }
}

const startRefund = () => {
  if (!canRefund.value) return
  error.value = null
  showRefundForm.value = true
  refundReason.value = ''
}

const cancelRefund = () => {
  showRefundForm.value = false
  refundReason.value = ''
}

const confirmRefund = async () => {
  if (!payment.value) return

  const reason = refundReason.value.trim()
  if (!reason) {
    error.value = 'Причина rollback обязательна'
    notify.error(error.value)
    return
  }

  refundLoading.value = true
  error.value = null
  try {
    await paymentsStore.refundPayment(payment.value.id, reason)
    notify.success('Rollback успешно выполнен')
    await load()
    showRefundForm.value = false
    refundReason.value = ''
  } catch (e) {
    error.value =
        e.response?.data?.message ||
        e.response?.data?.error_message ||
        'Rollback (refund) не удался'
    notify.error(error.value)
  } finally {
    refundLoading.value = false
  }
}
</script>

<template>
  <v-dialog v-model="isOpen" max-width="720">
    <v-card>
      <v-card-title class="d-flex align-center justify-space-between">
        <div class="d-flex align-center ga-3">
          <span>Детали платежа №{{ paymentId }}</span>

          <v-btn
              v-if="payment && payment.status === PAYMENT_STATUS.IN_PROGRESS && canFinalize"
              color="#6d5efc"
              size="small"
              variant="tonal"
              :loading="loading"
              :disabled="refundLoading"
              @click="finalize"
          >
            Финализировать
          </v-btn>
        </div>

        <v-btn icon variant="text" @click="close">
          <v-icon>mdi-close</v-icon>
        </v-btn>
      </v-card-title>

      <v-card-text>

        <div v-if="loading" class="py-6 text-center">
          <v-progress-circular indeterminate />
        </div>

        <div v-else-if="payment">
          <v-list density="compact">
            <v-list-item title="ID" :subtitle="payment.id" class="payment-detail-item"/>
            <v-list-item title="Client ID" :subtitle="payment.clientId" class="payment-detail-item"/>
            <v-list-item title="Service ID" :subtitle="payment.serviceId" class="payment-detail-item"/>
            <v-list-item title="Реквизит" :subtitle="payment.requisite" class="payment-detail-item"/>
            <v-list-item title="Сумма" :subtitle="payment.amount" class="payment-detail-item"/>
            <v-list-item title="Статус" :subtitle="payment.status" class="payment-detail-item" />
            <v-list-item title="Создан" :subtitle="payment.createdAt || '—'" class="payment-detail-item"/>
            <v-list-item title="Финализирован" :subtitle="payment.finalizedAt || '—'" class="payment-detail-item"/>
          </v-list>

          <v-expand-transition>
            <div v-if="showRefundForm" class="mt-4">

              <v-textarea
                  v-model="refundReason"
                  label="Причина rollback *"
                  placeholder="Например: двойная оплата, ошибка оператора, запрос клиента..."
                  rows="3"
                  auto-grow
                  variant="outlined"
                  :disabled="refundLoading"
              />

              <div class="d-flex justify-end ga-2 mt-3">
                <v-btn variant="text" :disabled="refundLoading" @click="cancelRefund">
                  Отмена
                </v-btn>

                <v-btn
                    color="error"
                    variant="flat"
                    :loading="refundLoading"
                    :disabled="refundReason.trim().length === 0"
                    @click="confirmRefund"
                >
                  Подтвердить rollback
                </v-btn>
              </div>
            </div>
          </v-expand-transition>
        </div>

        <div v-else class="text-medium-emphasis">
          Нет данных
        </div>
      </v-card-text>
      <v-card-actions>
        <div class="actions-right">
          <v-btn
              v-if="canShowRefund && canRefund && !showRefundForm"
              color="error"
              variant="tonal"
              :loading="refundLoading"
              :disabled="loading"
              @click="startRefund"
          >
            Rollback (Refund)
          </v-btn>

          <v-btn
              variant="text"
              :disabled="refundLoading"
              @click="close"
          >
            Закрыть
          </v-btn>
        </div>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<style scoped>
.actions-right {
  width: 100%;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  padding: 0 24px 16px 24px;
}
.payment-detail-item :deep(.v-list-item-title) {
  color: rgba(0, 0, 0, 0.6) !important;
  --v-high-emphasis-opacity: 0.6;   /* понижаем opacity заголовка */
}

.payment-detail-item :deep(.v-list-item-subtitle) {
  color: rgba(0, 0, 0, 1) !important;
  --v-medium-emphasis-opacity: 1;   /* убираем полупрозрачность subtitle */
  opacity: 1 !important;
}
</style>