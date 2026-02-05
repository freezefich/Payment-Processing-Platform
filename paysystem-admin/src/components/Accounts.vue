<script setup>
import { ref, computed } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useAccountsStore } from '../stores/accounts.store'

const headers = [
  { title: 'ID', key: 'id', width: '80px', align: 'start' },
  { title: 'Сервис', key: 'serviceName', align: 'start' },
  { title: 'Реквизит', key: 'requisite', align: 'start' },
  { title: 'ФИО', key: 'fullName', align: 'start' },
  { title: 'Баланс', key: 'balance', align: 'start' },
  { title: 'Активен', key: 'enabled', align: 'center' },
  { title: 'Создан', key: 'createdAt', align: 'start' },
  { title: 'Удален', key: 'removedAt', align: 'start' },
]

const accountStore = useAccountsStore()
const loading = ref(false)

const items = computed(() => accountStore.allAccounts)

const statusLabel = (value) => {
  return value ? 'Да' : 'Нет'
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
        <v-icon size="32" color="#6d5efc">mdi-credit-card</v-icon>
        <h1>Реквизиты</h1>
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

          <template #item.enabled="{ value }">
            <v-chip
                :color="value ? 'success' : 'error'"
                :prepend-icon="value ? 'mdi-check-circle' : 'mdi-close-circle'"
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
