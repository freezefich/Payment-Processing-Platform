<script setup>
import { ref, computed, onMounted } from 'vue'
import { useServicesStore } from '../stores/services.store.js'

const store = useServicesStore()

const headers = [
  { title: 'ID', key: 'id', sortable: true, width: '80px' },
  { title: 'Название', key: 'name', sortable: true },
  { title: 'Активен', key: 'enabled', sortable: true, align: 'center' },
  { title: 'Создан', key: 'createdat', sortable: true },
  { title: 'Обновлён', key: 'updatedat', sortable: true },
  { title: 'Удалён', key: 'removedat', sortable: true },
]

const loading = computed(() => store.loading)
const error = computed(() => store.error)

const items = computed(() => store.allServices)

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
    console.error('Failed to refresh services:', error)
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
        <v-btn color="#6d5efc" prepend-icon="mdi-plus" variant="elevated">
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
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>
</template>