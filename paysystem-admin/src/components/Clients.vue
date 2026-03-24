<script setup>
import { ref, computed, onMounted } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useClientsStore } from '../stores/clients.store.js'
import { useAuthStore } from '../stores/auth.store.js'
import { useNotifyStore } from '@/stores/notify.store.js'
import ClientEditDialog from './client/ClientEditDialog.vue'
import ClientIpDialog from './client/ClientIpDialog.vue'
import ClientBalanceDialog from './client/ClientBalanceDialog.vue'

const clientStore = useClientsStore()
const authStore = useAuthStore()
const notify = useNotifyStore()

const isAdmin = computed(() => authStore.isAdmin)
const loading = computed(() => clientStore.loading)
const items = computed(() => clientStore.allClients)

const headers = computed(() => {
  const base = [
    { title: 'ID', key: 'id', width: '80px', align: 'start' },
    { title: 'Имя', key: 'name', align: 'start' },
    { title: 'Логин', key: 'username', align: 'start' },
    { title: 'Баланс', key: 'balance', align: 'start' },
    { title: 'Активен', key: 'isBlocked', align: 'center' },
    { title: 'Создан', key: 'createdAt', align: 'start' },
  ]
  if (isAdmin.value) base.push({ title: 'Действия', key: 'actions', align: 'end', sortable: false })
  return base
})

const editDialog = ref(false)
const ipDialog = ref(false)
const balanceDialog = ref(false)
const deleteDialog = ref(false)
const selectedItem = ref(null)
const idToDelete = ref(null)

const openEdit = (item) => { selectedItem.value = item; editDialog.value = true }
const openCreate = () => { selectedItem.value = null; editDialog.value = true }
const openIp = (item) => { selectedItem.value = item; ipDialog.value = true }
const openBalance = (item) => { selectedItem.value = item; balanceDialog.value = true }
const confirmDelete = (id) => { idToDelete.value = id; deleteDialog.value = true }

const handleConfirmDelete = async () => {
  try {
    await clientStore.removeClient(idToDelete.value)
    notify.success('Клиент успешно удалён')
    deleteDialog.value = false
  } catch {
    notify.error('Не удалось удалить клиента')
  }
}

const handleRefresh = async () => {
  try {
    await clientStore.fetchClients()
  } catch {
    notify.error('Ошибка сервера, попробуйте позже')
  }
}

const statusLabel = (value) => value ? 'Нет' : 'Да'

onMounted(async () => {
  if (clientStore.items.length === 0) await handleRefresh()
})
</script>

<template>
  <div class="content-shell">
    <div class="content-header">
      <div class="d-flex align-center ga-3">
        <v-icon size="32" color="#6d5efc">mdi-account-group</v-icon>
        <h1>Клиенты</h1>
      </div>
      <div class="d-flex align-center ga-2">
        <v-btn icon variant="text" :loading="loading" @click="handleRefresh">
          <v-icon>mdi-refresh</v-icon>
        </v-btn>
        <v-btn v-if="isAdmin" color="#6d5efc" prepend-icon="mdi-plus" variant="elevated" @click="openCreate">
          Добавить
        </v-btn>
      </div>
    </div>

    <v-card class="content-card" variant="outlined">
      <v-card-text>
        <v-data-table :headers="headers" :items="items" :loading="loading" item-key="id" :items-per-page="10">

          <template #item.balance="{ value }">
            <span>{{ (value || 0).toFixed(2) }} сом</span>
          </template>

          <template #item.isBlocked="{ value }">
            <v-chip
                :color="value ? 'error' : 'success'"
                :prepend-icon="value ? 'mdi-close-circle' : 'mdi-check-circle'"
                variant="tonal" size="small"
            >
              {{ statusLabel(value) }}
            </v-chip>
          </template>

          <template #item.actions="{ item }">
            <div class="d-flex justify-end">
              <v-menu>
                <template #activator="{ props }">
                  <v-btn icon="mdi-cog" variant="text" size="small" v-bind="props"></v-btn>
                </template>
                <v-list density="compact">
                  <v-list-item title="IP-адреса" @click="openIp(item)">
                    <template #prepend><v-icon color="#6d5efc">mdi-ip-network</v-icon></template>
                  </v-list-item>
                  <v-list-item title="Баланс" @click="openBalance(item)">
                    <template #prepend><v-icon color="success">mdi-cash-sync</v-icon></template>
                  </v-list-item>
                  <v-list-item title="Редактировать" @click="openEdit(item)">
                    <template #prepend><v-icon color="primary">mdi-pencil</v-icon></template>
                  </v-list-item>
                  <v-divider></v-divider>
                  <v-list-item title="Удалить" @click="confirmDelete(item.id)">
                    <template #prepend><v-icon color="error">mdi-delete</v-icon></template>
                  </v-list-item>
                </v-list>
              </v-menu>
            </div>
          </template>

        </v-data-table>
      </v-card-text>
    </v-card>
  </div>

  <ClientEditDialog v-model="editDialog" :item="selectedItem" @saved="handleRefresh" />
  <ClientIpDialog v-model="ipDialog" :item="selectedItem" />
  <ClientBalanceDialog v-model="balanceDialog" :item="selectedItem" @saved="handleRefresh" />

  <v-dialog v-model="deleteDialog" max-width="450">
    <v-card>
      <v-card-title class="d-flex align-center ga-2">
        <v-icon color="error">mdi-alert-circle</v-icon>
        Удаление клиента
      </v-card-title>
      <v-card-text>Вы уверены, что хотите удалить клиента?</v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="deleteDialog = false">Отмена</v-btn>
        <v-btn color="error" variant="elevated" @click="handleConfirmDelete">Удалить</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>