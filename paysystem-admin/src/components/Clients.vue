<script setup>
import { ref, computed } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useClientsStore } from "../stores/clients.store.js";

const headers = [
  { title: 'ID', key: 'id', width: '80px', align: 'start' },
  { title: 'Имя', key: 'name', align: 'start' },
  { title: 'Username', key: 'username', align: 'start' },
  { title: 'Баланс', key: 'balance', align: 'start' },
  { title: 'Активен', key: 'isBlocked', align: 'center' },
  { title: 'Создан', key: 'createdAt', align: 'start' },
]

const clientStore = useClientsStore()
const loading = ref(false)

const items = computed(() => clientStore.allClients)

const statusLabel = (value) => {
  return value ? 'Нет' : 'Да'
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
        <v-icon size="32" color="#6d5efc">mdi-account-group</v-icon>
        <h1>Клиенты</h1>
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
            item-key="id"
            items-per-page="10"
        >
          <template #item.balance="{ value }">
            <div class="balance-cell">
              <v-icon size="16" class="mr-1">mdi-currency-usd</v-icon>
              <span>{{ value.toFixed(2) }}</span>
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

.balance-cell {
  display: flex;
  align-items: center;
  font-weight: 600;
}
</style>