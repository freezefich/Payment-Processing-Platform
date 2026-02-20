<script setup>
import { ref, computed, onMounted } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useClientsStore } from "../stores/clients.store.js"

const headers = [
  { title: 'ID', key: 'id', width: '80px', align: 'start' },
  { title: 'Имя', key: 'name', align: 'start' },
  { title: 'Username', key: 'username', align: 'start' },
  { title: 'Баланс', key: 'balance', align: 'start' },
  { title: 'Активен', key: 'isBlocked', align: 'center' },
  { title: 'Создан', key: 'createdAt', align: 'start' },
]

const clientStore = useClientsStore()
const loading = computed(() => clientStore.loading)
const error = computed(() => clientStore.error)

const items = computed(() => clientStore.allClients)

const statusLabel = (value) => value ? 'Нет' : 'Да'

const handleRefresh = async () => {
  try {
    await clientStore.fetchClients()
  } catch (error) {
    console.error('Failed to refresh clients:', error)
    // Ошибка уже сохранена в store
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
            @click:close="clientStore.error = null"
        >
          {{ error }}
        </v-alert>
        
        <v-data-table
            :headers="headers"
            :items="items"
            :loading="loading"
            item-key="id"
            items-per-page="10"
        >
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
        </v-data-table>
      </v-card-text>
    </v-card>
  </div>
</template>