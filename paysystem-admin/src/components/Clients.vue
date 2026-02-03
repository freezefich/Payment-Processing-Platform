<script setup>
import { VDataTable } from 'vuetify/components'
import { useClientsStore } from "../stores/clients.store.js";

const headers = [
  { title: 'ID', key: 'id' },
  { title: 'Имя', key: 'name'},
  { title: 'Username', key: 'username'},
  { title: 'Баланс', key: 'balance' },
  { title: 'Активен', key: 'isBlocked'},
  { title: 'Создан', key: 'createdAt' },
]

const clientStore = useClientsStore()

const items = clientStore.allClients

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
          <template #item.isBlocked="{ value }">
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

<style scoped>

</style>