<script setup>
import { ref, computed, onMounted } from 'vue'
import { useServicesStore } from '../stores/services.store.js'
import { useAuthStore } from '../stores/auth.store'

const store = useServicesStore()
const authStore = useAuthStore()

const isAdmin = computed(() => authStore.userRole === 'ROLE_ADMIN')

const headers = computed(() => {
  const baseHeaders = [
    { title: 'ID', key: 'id', sortable: true, width: '80px' },
    { title: 'Название', key: 'name', sortable: true },
    { title: 'Активен', key: 'enabled', sortable: true, align: 'center' },
    { title: 'Создан', key: 'createdat', sortable: true },
    { title: 'Обновлён', key: 'updatedat', sortable: true },
    { title: 'Удалён', key: 'removedat', sortable: true },
  ]

  if (isAdmin.value) {
    baseHeaders.push({ title: 'Действия', key: 'actions', sortable: false, align: 'end' })
  }

  return baseHeaders
})

const loading = computed(() => store.loading)
const error = computed(() => store.error)
const items = computed(() => store.allServices)

const dialog = ref(false)
const deleteDialog = ref(false)
const valid = ref(false)
const isEdit = ref(false)
const editedId = ref(null)
const idToDelete = ref(null)

const form = ref({
  name: '',
  enabled: true
})

const formatDate = (value) => {
  if (!value) return '—'
  try {
    const date = new Date(value)
    return date.toLocaleString('ru-RU', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    })
  } catch (e) {
    return String(value)
  }
}

const handleRefresh = async () => {
  try {
    await store.fetchServices()
  } catch (error) {
    console.error(error)
  }
}

const openCreate = () => {
  isEdit.value = false
  form.value = { name: '', enabled: true }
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
    await store.removeService(idToDelete.value)
    deleteDialog.value = false
  } catch (e) {
    console.error(e)
  }
}

const handleSave = async () => {
  if (!valid.value) return
  try {
    if (isEdit.value) {
      await store.editService(editedId.value, form.value)
    } else {
      await store.addService(form.value)
    }
    await store.fetchServices()
    dialog.value = false
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  if (store.items.length === 0) {
    await handleRefresh()
  }
})
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <div class="d-flex align-center ga-3">
        <v-icon size="32" color="#6d5efc">mdi-cog</v-icon>
        <h1>Сервисы</h1>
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
            @click:close="store.error = null"
        >
          {{ error }}
        </v-alert>

        <v-data-table
            :headers="headers"
            :items="items"
            :loading="loading"
            item-value="id"
            density="comfortable"
            :items-per-page="10"
        >
          <template #item.enabled="{ value }">
            <v-chip
                :color="value ? 'success' : 'error'"
                :prepend-icon="value ? 'mdi-check-circle' : 'mdi-close-circle'"
                variant="tonal"
                size="small"
            >
              {{ value ? 'Да' : 'Нет' }}
            </v-chip>
          </template>

          <template #item.createdat="{ value }">
            <div class="date-cell">
              <v-icon size="16" class="mr-1" color="success">mdi-calendar-plus</v-icon>
              {{ formatDate(value) }}
            </div>
          </template>

          <template #item.updatedat="{ value }">
            <div class="date-cell">
              <v-icon size="16" class="mr-1" color="info">mdi-calendar-edit</v-icon>
              {{ formatDate(value) }}
            </div>
          </template>

          <template #item.removedat="{ value }">
            <div v-if="value" class="date-cell removed">
              <v-icon size="16" class="mr-1">mdi-calendar-remove</v-icon>
              {{ formatDate(value) }}
            </div>
            <span v-else>—</span>
          </template>

          <template #item.actions="{ item }">
            <div v-if="isAdmin" class="d-flex ga-2 justify-end">
              <v-btn icon="mdi-pencil" variant="text" size="small" color="primary" @click="openEdit(item)"></v-btn>
              <v-btn icon="mdi-delete" variant="text" size="small" color="error" @click="confirmDelete(item.id)"></v-btn>
            </div>
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>

  <v-dialog v-model="dialog" max-width="500">
    <v-card :title="isEdit ? 'Редактировать сервис' : 'Новый сервис'">
      <v-card-text>
        <v-form v-model="valid" @submit.prevent="handleSave">
          <v-text-field
              v-model="form.name"
              label="Название"
              :rules="[v => !!v || 'Обязательно']"
          ></v-text-field>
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
        Удаление сервиса
      </v-card-title>
      <v-card-text>
        Вы уверены, что хотите удалить этот сервис?
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="deleteDialog = false">Отмена</v-btn>
        <v-btn color="error" variant="elevated" :loading="loading" @click="handleConfirmDelete">Удалить</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>