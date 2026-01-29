<script setup>
import { VDataTable } from 'vuetify/components'
import { useAccountsStore } from '../stores/accounts.store'

const headers = [
  { title: 'ID', key: 'id' },
  { title: 'Сервис', key: 'serviceName' },
  { title: 'Реквизит', key: 'requisite' },
  { title: 'ФИО', key: 'fullName' },
  { title: 'Баланс', key: 'balance' },
  { title: 'Активен', key: 'enabled' },
  { title: 'Создан', key: 'createdAt' },
  { title: 'Удален', key: 'removedAt' },
]

const accountStore = useAccountsStore()

const items = accountStore.allAccounts

const statusLabel = (value) => {
  return value ? 'Да' : 'Нет'
}

</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <h1>Реквизиты</h1>
    </div>
    <v-card class="content-card" variant="outlined">
      <v-card-text>
        <v-data-table :headers="headers" :items="items" item-key="id">
          <template #item.enabled="{ value }">
            <v-chip
                :color="value ? 'success' : 'error'"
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
