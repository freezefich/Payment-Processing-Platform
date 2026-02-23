<script setup>
import { computed, ref, watch } from 'vue'
import { usePaymentsStore } from '@/stores/payments.store.js'
import { useAuthStore } from '@/stores/auth.store'
import { PAYMENT_STATUS } from '@/constants/paymentStatus.js'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  paymentId: { type: [Number, String], default: null },
})

const emit = defineEmits(['update:modelValue'])

const paymentsStore = usePaymentsStore()

const auth = useAuthStore()
const canFinalize = computed(() => auth.isIncidentManager || auth.isAdmin)

const loading = ref(false)
const error = ref(null)
const payment = ref(null)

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
    console.error(e)
  } finally {
    loading.value = false
  }
}

watch(
  () => [props.modelValue, props.paymentId],
  async ([open]) => {
    if (open) await load()
  }
)

const close = () => (isOpen.value = false)

const finalize = async () => {
  if (!payment.value) return
  loading.value = true
  error.value = null
  try {
    await paymentsStore.finalizePayment(payment.value.id)
    await load()
  } catch (e) {
    error.value = 'Финализация не удалась'
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-dialog v-model="isOpen" max-width="720">
    <v-card>
      <v-card-title class="d-flex align-center justify-space-between">
        <div class="d-flex align-center ga-3">
          <span>Детали платежа №{{ paymentId }}</span>

          <v-btn v-if="payment && payment.status === PAYMENT_STATUS.IN_PROGRESS && canFinalize" color="#6d5efc" size="small" variant="tonal"
            :loading="loading" @click="finalize">
            Финализировать
          </v-btn>
        </div>

        <v-btn icon variant="text" @click="close">
          <v-icon>mdi-close</v-icon>
        </v-btn>
      </v-card-title>


      <v-card-text>
        <v-alert v-if="error" type="error" variant="tonal" class="mb-3" closable>
          {{ error }}
        </v-alert>

        <div v-if="loading" class="py-6 text-center">
          <v-progress-circular indeterminate />
        </div>

        <div v-else-if="payment">
          <v-list density="compact">
            <v-list-item title="ID" :subtitle="payment.id" />
            <v-list-item title="Client ID" :subtitle="payment.clientId" />
            <v-list-item title="Service ID" :subtitle="payment.serviceId" />
            <v-list-item title="Реквизит" :subtitle="payment.requisite" />
            <v-list-item title="Сумма" :subtitle="payment.amount" />
            <v-list-item title="Статус" :subtitle="payment.status" />
            <v-list-item title="Создан" :subtitle="payment.createdAt || '—'" />
            <v-list-item title="Финализирован" :subtitle="payment.finalizedAt || '—'" />
          </v-list>
        </div>

        <div v-else class="text-medium-emphasis">
          Нет данных
        </div>
      </v-card-text>

      <v-card-actions class="justify-end">
        <v-btn variant="text" @click="close">Закрыть</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
