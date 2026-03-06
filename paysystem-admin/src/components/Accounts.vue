<script setup>
import { ref, computed, onMounted } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useAccountsStore } from '../stores/accounts.store'
import { useServicesStore } from '../stores/services.store'
import { useAuthStore } from '../stores/auth.store'
import { useNotifyStore } from '@/stores/notify.store.js'

const accountStore = useAccountsStore()
const servicesStore = useServicesStore()
const authStore = useAuthStore()
const notify = useNotifyStore()

const isAdmin = computed(() => authStore.isAdmin)

const headers = computed(() => {
  const baseHeaders = [
    { title: 'ID', key: 'id', width: '80px', align: 'start' },
    { title: 'Сервис', key: 'serviceName', align: 'start' },
    { title: 'Реквизит', key: 'requisite', align: 'start' },
    { title: 'ФИО', key: 'fullName', align: 'start' },
    { title: 'Баланс', key: 'balance', align: 'start' },
    { title: 'Активен', key: 'enabled', align: 'center' },
    { title: 'Создан', key: 'createdAt', align: 'start' },
  ]

  if (isAdmin.value) {
    baseHeaders.push({ title: 'Действия', key: 'actions', align: 'end', sortable: false })
  }

  return baseHeaders
})

const loading = computed(() => accountStore.loading || servicesStore.loading)
const error = computed(() => accountStore.error || servicesStore.error)
const items = computed(() => accountStore.allAccounts)

const dialog = ref(false)
const valid = ref(false)
const isEdit = ref(false)
const editedId = ref(null)

const deleteDialog = ref(false)
const idToDelete = ref(null)

const form = ref({
  serviceId: null,
  requisite: '',
  fullName: '',
  balance: 0,
  enabled: true
})

const serviceOptions = computed(() => servicesStore.allServices.map(s => ({
  title: s.name,
  value: s.id
})))

const openCreate = () => {
  isEdit.value = false
  form.value = { serviceId: null, requisite: '', fullName: '', balance: 0, enabled: true }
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
    await accountStore.removeAccount(idToDelete.value)
    notify.success('Реквизит успешно удалён')
    deleteDialog.value = false
    idToDelete.value = null
  } catch (e) {
    notify.error(accountStore.error || 'Не удалось удалить реквизит')
  }
}

const handleSave = async () => {
  if (!valid.value) return
  try {
    if (isEdit.value) {
      await accountStore.editAccount(editedId.value, form.value)
      notify.success('Реквизит успешно обновлён')
    } else {
      await accountStore.addAccount(form.value)
      notify.success('Реквизит успешно создан')
    }
    dialog.value = false
  } catch (e) {
    notify.error(accountStore.error || 'Не удалось сохранить реквизит')
  }
}

const handleRefresh = async () => {
  try {
    if (servicesStore.items.length === 0) await servicesStore.fetchServices()
    await accountStore.fetchAccounts()
  } catch (e) {
    notify.error(error.value || 'Не удалось загрузить реквизиты')
  }
}

onMounted(() => handleRefresh())
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <div class="d-flex align-center ga-3">
        <v-icon size="32" color="#6d5efc">mdi-credit-card</v-icon>
        <h1>Реквизиты</h1>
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
        <v-alert
            v-if="error"
            type="error"
            variant="tonal"
            class="mb-4"
            closable
            @click:close="accountStore.error = null"
        >
          {{ error }}
        </v-alert>

        <v-data-table
            :headers="headers"
            :items="items"
            :loading="loading"
            item-key="id"
        >
          <template #item.balance="{ value }">
            <div class="balance-cell">
              <v-icon size="16" class="mr-1">mdi-currency-usd</v-icon>
              <span>{{ (value || 0).toFixed(2) }}</span>
            </div>
          </template>

          <template #item.enabled="{ value }">
            <v-chip :color="value ? 'success' : 'error'" variant="tonal" size="small">
              {{ value ? 'Да' : 'Нет' }}
            </v-chip>
          </template>

          <template #item.actions="{ item }">
            <div v-if="isAdmin" class="d-flex ga-2 justify-end">
              <v-btn icon="mdi-pencil" variant="text" size="small" color="primary" @click="openEdit(item)"></v-btn>
              <v-btn icon="mdi-delete" variant="text" size="small" color="error"
                     @click="confirmDelete(item.id)"></v-btn>
            </div>
          </template>

        </v-data-table>
      </v-card-text>
    </v-card>
  </div>

  <v-dialog v-model="dialog" max-width="500">
    <v-card :title="isEdit ? 'Редактировать реквизит' : 'Добавить реквизит'">
      <v-card-text>
        <v-form v-model="valid" @submit.prevent="handleSave">
          <v-select
              v-if="!isEdit"
              v-model="form.serviceId"
              :items="serviceOptions"
              label="Сервис"
              :rules="[v => !!v || 'Выберите сервис']"
          ></v-select>
          <v-text-field
              v-if="!isEdit"
              v-model="form.requisite"
              label="Реквизит (номер)"
              :rules="[v => !!v || 'Обязательное поле']"
          ></v-text-field>

          <v-text-field v-model="form.fullName" label="ФИО"></v-text-field>
          <v-text-field v-model.number="form.balance" label="Баланс" type="number"></v-text-field>
          <v-switch v-model="form.enabled" label="Активен" color="success"></v-switch>
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="dialog = false">Отмена</v-btn>
        <v-btn color="#6d5efc" :loading="loading" @click="handleSave">Сохранить</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <v-dialog v-model="deleteDialog" max-width="450">
    <v-card>
      <v-card-title class="d-flex align-center ga-2">
        <v-icon color="error">mdi-alert-circle</v-icon>
        Подтверждение удаления
      </v-card-title>
      <v-card-text>
        Вы действительно хотите удалить этот реквизит? Данные будут помечены как удаленные и перестанут отображаться в
        списке.
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="deleteDialog = false">Отмена</v-btn>
        <v-btn
            color="error"
            variant="elevated"
            :loading="accountStore.loading"
            @click="handleConfirmDelete"
        >
          Удалить
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>