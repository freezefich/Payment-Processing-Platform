<script setup>
import { ref, computed, onMounted } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useClientsStore } from "../stores/clients.store.js"
import { useAuthStore } from "../stores/auth.store.js"
import { useNotifyStore } from '@/stores/notify.store.js'

const clientStore = useClientsStore()
const authStore = useAuthStore()
const notify = useNotifyStore()

const isAdmin = computed(() => authStore.isAdmin)

const headers = computed(() => {
  const baseHeaders = [
    { title: 'ID', key: 'id', width: '80px', align: 'start' },
    { title: 'Имя', key: 'name', align: 'start' },
    { title: 'Username', key: 'username', align: 'start' },
    { title: 'Баланс', key: 'balance', align: 'start' },
    { title: 'Активен', key: 'isBlocked', align: 'center' },
    { title: 'Создан', key: 'createdAt', align: 'start' },
  ]

  if (isAdmin.value) {
    baseHeaders.push({ title: 'Действия', key: 'actions', align: 'end', sortable: false })
  }

  return baseHeaders
})

const loading = computed(() => clientStore.loading)
const error = computed(() => clientStore.error)
const items = computed(() => clientStore.allClients)

const dialog = ref(false)
const deleteDialog = ref(false)
const valid = ref(false)
const isEdit = ref(false)
const editedId = ref(null)
const idToDelete = ref(null)

const form = ref({
  name: '',
  username: '',
  password: '',
  balance: 0,
  isBlocked: false
})

const statusLabel = (value) => value ? 'Нет' : 'Да'

const handleRefresh = async () => {
  try {
    await clientStore.fetchClients()
  } catch (e) {
    notify.error(clientStore.error || 'Не удалось загрузить клиентов')
  }
}

const openCreate = () => {
  isEdit.value = false
  form.value = { name: '', username: '', password: '', balance: 0, isBlocked: false }
  dialog.value = true
}

const openEdit = (item) => {
  isEdit.value = true
  editedId.value = item.id
  form.value = { ...item }
  dialog.value = true
}

const confirmDelete = (id) => {
  idToDelete.value = id
  deleteDialog.value = true
}

const handleConfirmDelete = async () => {
  try {
    await clientStore.removeClient(idToDelete.value)
    notify.success('Клиент успешно удалён')
    deleteDialog.value = false
  } catch (e) {
    notify.error(clientStore.error || 'Не удалось удалить клиента')
  }
}

const handleSave = async () => {
  if (!valid.value) return
  try {
    if (isEdit.value) {
      await clientStore.editClient(editedId.value, form.value)
      notify.success('Клиент успешно обновлён')
    } else {
      await clientStore.addClient({ ...form.value, initialBalance: form.value.balance })
      notify.success('Клиент успешно создан')
    }
    await clientStore.fetchClients()
    dialog.value = false
  } catch (e) {
    notify.error(clientStore.error || 'Не удалось сохранить клиента')
  }
}

onMounted(async () => {
  if (clientStore.items.length === 0) {
    await handleRefresh()
  }
})
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <div class="d-flex align-center ga-3">
        <v-icon size="32" color="#6d5efc">mdi-account-group</v-icon>
        <h1>Клиенты</h1>
      </div>
      <div class="d-flex ga-2">
        <v-btn icon variant="text" :loading="loading" @click="handleRefresh">
          <v-icon>mdi-refresh</v-icon>
        </v-btn>

        <v-btn
            v-if="isAdmin"
            color="#6d5efc"
            prepend-icon="mdi-plus"
            variant="elevated"
            @click="openCreate"
        >
          Добавить
        </v-btn>
      </div>
    </div>

    <v-card class="content-card" variant="outlined">
      <v-card-text>

        <v-data-table :headers="headers" :items="items" :loading="loading" item-key="id">

          <template #item.balance="{ value }">
            <div class="balance-cell">
              <v-icon size="16" class="mr-1">mdi-currency-usd</v-icon>
              <span>{{ (value || 0).toFixed(2) }}</span>
            </div>
          </template>

          <template #item.isBlocked="{ value }">
            <v-chip
                :color="value ? 'error' : 'success'"
                :prepend-icon="value ? 'mdi-close-circle' : 'mdi-check-circle'"
                variant="tonal"
                size="small"
            >
              {{ statusLabel(value) }}
            </v-chip>
          </template>

          <template #item.actions="{ item }">
            <div class="d-flex ga-2 justify-end">
              <v-btn icon="mdi-pencil" variant="text" size="small" color="primary" @click="openEdit(item)"></v-btn>
              <v-btn icon="mdi-delete" variant="text" size="small" color="error" @click="confirmDelete(item.id)"></v-btn>
            </div>
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>

  <v-dialog v-model="dialog" max-width="500">
    <v-card :title="isEdit ? 'Редактировать клиента' : 'Новый клиент'">
      <v-card-text>
        <v-form v-model="valid" @submit.prevent="handleSave">
          <v-text-field v-model="form.name" label="ФИО" :rules="[v => !!v || 'Обязательно']"></v-text-field>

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

          <v-text-field v-model.number="form.balance" label="Баланс" type="number"></v-text-field>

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
        <v-btn variant="text" @click="dialog = false">Отмена</v-btn>
        <v-btn color="#6d5efc" :loading="loading" @click="handleSave">
          {{ isEdit ? 'Сохранить' : 'Создать' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <v-dialog v-model="deleteDialog" max-width="450">
    <v-card>
      <v-card-title class="d-flex align-center ga-2">
        <v-icon color="error">mdi-alert-circle</v-icon>
        Удаление клиента
      </v-card-title>
      <v-card-text>
        Вы уверены, что хотите удалить клиента?
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="deleteDialog = false">Отмена</v-btn>
        <v-btn color="error" variant="elevated" @click="handleConfirmDelete">Удалить</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>