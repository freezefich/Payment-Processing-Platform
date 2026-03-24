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
const isEdit = ref(false)
const form = ref({ name: '', username: '', password: '', balance: 0, isBlocked: false })

watch(() => props.modelValue, (val) => {
  if (!val) return
  isEdit.value = !!props.item
  form.value = props.item
      ? { name: props.item.name, username: props.item.username, password: '', isBlocked: props.item.isBlocked }
      : { name: '', username: '', password: '', balance: 0, isBlocked: false }
})

const close = () => emit('update:modelValue', false)

const handleSave = async () => {
  if (!valid.value) return
  try {
    if (isEdit.value) {
      await clientStore.editClient(props.item.id, form.value)
      notify.success('Клиент успешно обновлён')
    } else {
      await clientStore.addClient({ ...form.value, initialBalance: form.value.balance })
      notify.success('Клиент успешно создан')
    }
    emit('saved')
    close()
  } catch {
    notify.error('Не удалось сохранить клиента')
  }
}
</script>

<template>
  <v-dialog :model-value="modelValue" max-width="500" @update:model-value="close">
    <v-card :title="isEdit ? 'Редактировать клиента' : 'Новый клиент'">
      <v-card-text>
        <v-form v-model="valid" @submit.prevent="handleSave">
          <v-text-field
              v-model="form.name"
              label="Название"
              :rules="[v => !!v || 'Обязательно']"
          ></v-text-field>
          <v-text-field
              v-if="!isEdit"
              v-model="form.username"
              label="Username"
              :rules="[v => !!v || 'Обязательно']"
          ></v-text-field>
          <v-text-field
              v-model="form.password"
              label="Пароль"
              type="password"
              :placeholder="isEdit ? 'Оставьте пустым, чтобы не менять' : ''"
              :rules="isEdit ? [] : [v => !!v || 'Обязательно']"
          ></v-text-field>
          <v-text-field
              v-if="!isEdit"
              v-model.number="form.balance"
              label="Начальный баланс"
              type="number"
          ></v-text-field>
          <v-switch
              v-if="isEdit"
              v-model="form.isBlocked"
              label="Заблокирован"
              color="error"
          ></v-switch>
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="close">Отмена</v-btn>
        <v-btn color="#6d5efc" :loading="clientStore.loading" @click="handleSave">
          {{ isEdit ? 'Сохранить' : 'Создать' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>