<script setup>
import { ref, watch } from 'vue'
import { useClientsStore } from '@/stores/clients.store.js'
import { useNotifyStore } from '@/stores/notify.store.js'

const props = defineProps({
  modelValue: Boolean,
  item: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const clientStore = useClientsStore()
const notify = useNotifyStore()

const valid = ref(false)
const loading = ref(false)
const form = ref({ type: 'DEPOSIT', amount: null, comment: '' })

watch(() => props.modelValue, (val) => {
  if (val) form.value = { type: 'DEPOSIT', amount: null, comment: '' }
})

const close = () => emit('update:modelValue', false)

const amountRules = [
  v => (!!v && v > 0) || 'Введите сумму',
  v => form.value.type !== 'WITHDRAWAL' || v <= (props.item?.balance || 0)
      || `Недостаточно средств (доступно: ${(props.item?.balance || 0).toFixed(2)} сом)`
]

const handleSave = async () => {
  if (!valid.value) return
  loading.value = true
  try {
    await clientStore.updateBalance(props.item.id, form.value)
    notify.success(form.value.type === 'DEPOSIT' ? 'Баланс пополнен' : 'Средства списаны')
    emit('saved')
    close()
  } catch {
    notify.error('Не удалось провести транзакцию')
  } finally {
    loading.value = false
  }
}

const typeOptions = [
  { title: 'Пополнение', value: 'DEPOSIT' },
  { title: 'Списание', value: 'WITHDRAWAL' }
]
</script>

<template>
  <v-dialog :model-value="modelValue" max-width="420" @update:model-value="close">
    <v-card :title="`Баланс — ${item?.name}`">
      <v-card-text>
        <v-form v-model="valid">
          <v-select
              v-model="form.type"
              :items="typeOptions"
              label="Тип операции"
          ></v-select>
          <v-text-field
              v-model.number="form.amount"
              label="Сумма"
              type="number"
              :rules="amountRules"
          ></v-text-field>
          <v-text-field
              v-model="form.comment"
              label="Комментарий"
          ></v-text-field>
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="close">Отмена</v-btn>
        <v-btn color="#6d5efc" variant="elevated" :loading="loading" @click="handleSave">
          Провести
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>