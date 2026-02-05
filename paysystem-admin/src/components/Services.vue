<script setup>
import { ref, computed } from 'vue'
import { useServicesStore } from '../stores/services.js'

const store = useServicesStore()

const headers = [
  { title: 'ID', key: 'id', sortable: true, width: '80px' },
  { title: 'Название', key: 'name', sortable: true },
  { title: 'Активен', key: 'enabled', sortable: true, align: 'center' },
  { title: 'Создан', key: 'createdat', sortable: true },
  { title: 'Обновлён', key: 'updatedat', sortable: true },
  { title: 'Удалён', key: 'removedat', sortable: true },
]

const loading = ref(false)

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

const handleRefresh = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 1000)
}
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <div class="header-with-icon">
        <v-icon size="32" color="#6d5efc">mdi-cog</v-icon>
        <h1>Сервисы</h1>
      </div>
      <div class="header-actions">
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
            <div v-if="value" class="date-cell" style="color: #d32f2f;">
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

<style scoped>
.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-with-icon {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-with-icon h1 {
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.date-cell {
  display: flex;
  align-items: center;
}
</style>