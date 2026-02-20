<script setup>
import { ref, computed, onMounted } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useAccountsStore } from '../stores/accounts.store'
import { useServicesStore } from '../stores/services.store'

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
const servicesStore = useServicesStore()
const loading = computed(() => accountStore.loading || servicesStore.loading)
const error = computed(() => accountStore.error || servicesStore.error)

const items = computed(() => accountStore.allAccounts)

const statusLabel = (value) => value ? 'Да' : 'Нет'

const handleRefresh = async () => {
  try {
    // Сначала загружаем сервисы, чтобы обогатить аккаунты
    if (servicesStore.items.length === 0) {
      await servicesStore.fetchServices()
    }
    await accountStore.fetchAccounts()
  } catch (error) {
    console.error('Failed to refresh accounts:', error)
  }
}

onMounted(async () => {
  if (accountStore.items.length === 0) {
    await handleRefresh()
  }
})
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
            @click:close="accountStore.error = null; servicesStore.error = null"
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