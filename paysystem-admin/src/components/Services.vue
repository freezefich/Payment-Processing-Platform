<script setup>
import { computed } from 'vue'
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
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <h1>Сервисы</h1>
      <p class="content-subtitle">
        Заглушка: отображение мок-данных из таблицы services.
      </p>
    </div>

    <v-card class="content-card" variant="outlined">
      <v-card-text>
        <v-data-table
            :headers="headers"
            :items="items"
            item-value="id"
            density="comfortable"
            :items-per-page="10"
            class="elevation-0"
        >
          <template #item.enabled="{ value }">
            <v-chip
                :color="value ? 'success' : 'error'"
                variant="tonal"
                size="small"
            >
              {{ value ? 'Да' : 'Нет' }}
            </v-chip>
          </template>

          <template #item.createdat="{ value }">
            {{ formatDate(value) }}
          </template>

          <template #item.updatedat="{ value }">
            {{ formatDate(value) }}
          </template>

          <template #item.removedat="{ value }">
            <span :class="{ 'text-error': value }">
              {{ formatDate(value) }}
            </span>
          </template>
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>
</template>

<style>
</style>
