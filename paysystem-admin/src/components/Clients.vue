<script setup>
import { ref, computed, onMounted } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useClientsStore } from "../stores/clients.store.js"
import { useAuthStore } from "../stores/auth.store.js"
import { useNotifyStore } from '@/stores/notify.store.js'

const clientStore = useClientsStore()
const authStore = useAuthStore()
const notify = useNotifyStore()

const isAdmin = computed(() => authStore.isAdmin)

const headers = computed(() => {
  const baseHeaders = [
    { title: 'ID', key: 'id', width: '80px', align: 'start' },
    { title: 'Имя', key: 'name', align: 'start' },
    { title: 'Username', key: 'username', align: 'start' },
    { title: 'Баланс', key: 'balance', align: 'start' },
    { title: 'Активен', key: 'isBlocked', align: 'center' },
    { title: 'Создан', key: 'createdAt', align: 'start' },
  ]

  if (isAdmin.value) {
    baseHeaders.push({ title: 'Действия', key: 'actions', align: 'end', sortable: false })
  }

  return baseHeaders
})

const loading = computed(() => clientStore.loading)
const error = computed(() => clientStore.error)
const items = computed(() => clientStore.allClients)

// --- основной диалог ---
const dialog = ref(false)
const deleteDialog = ref(false)
const valid = ref(false)
const isEdit = ref(false)
const editedId = ref(null)
const idToDelete = ref(null)

const form = ref({
  name: '',
  username: '',
  password: '',
  balance: 0,
  isBlocked: false
})

// --- IP диалог ---
const ipDialog = ref(false)
const ipClientId = ref(null)
const ipClientName = ref(null)
const ipList = ref([])
const ipLoading = ref(false)
const newIp = ref('')
const newIpValid = ref(false)

const ipRule = v => {
  if (!v) return 'Обязательно'
  const ipRegex = /^(\d{1,3}\.){3}\d{1,3}$/
  return ipRegex.test(v) || 'Неверный формат IP'
}

// --- общие ---
const statusLabel = (value) => value ? 'Нет' : 'Да'

const handleRefresh = async () => {
  try {
    await clientStore.fetchClients()
  } catch (e) {
    notify.error('Ошибка сервера попробуйте позже')
  }
}

// --- клиент CRUD ---
const openCreate = () => {
  isEdit.value = false
  form.value = { name: '', username: '', password: '', balance: 0, isBlocked: false }
  dialog.value = true
}

const openEdit = (item) => {
  isEdit.value = true
  editedId.value = item.id
  form.value = { ...item }
  dialog.value = true
}

const confirmDelete = (id) => {
  idToDelete.value = id
  deleteDialog.value = true
}

const handleConfirmDelete = async () => {
  try {
    await clientStore.removeClient(idToDelete.value)
    notify.success('Клиент успешно удалён')
    deleteDialog.value = false
  } catch (e) {
    notify.error('Не удалось удалить клиента')
  }
}

const handleSave = async () => {
  if (!valid.value) return
  try {
    if (isEdit.value) {
      await clientStore.editClient(editedId.value, form.value)
      notify.success('Клиент успешно обновлён')
    } else {
      await clientStore.addClient({ ...form.value, initialBalance: form.value.balance })
      notify.success('Клиент успешно создан')
    }
    await clientStore.fetchClients()
    dialog.value = false
  } catch (e) {
    notify.error('Не удалось сохранить клиента')
  }
}

// --- IP управление ---
const openIpDialog = async (item) => {
  ipClientId.value = item.id
  ipClientName.value = item.name
  newIp.value = ''
  newIpValid.value = false
  ipDialog.value = true
  ipLoading.value = true
  try {
    ipList.value = await clientStore.fetchClientIps(item.id)
  } catch {
    notify.error('Не удалось загрузить IP')
  } finally {
    ipLoading.value = false
  }
}

const handleAddIp = async () => {
  if (!newIpValid.value) return
  ipLoading.value = true
  try {
    ipList.value = await clientStore.addIp(ipClientId.value, newIp.value)
    newIp.value = ''
    notify.success('IP добавлен')
  } catch {
    notify.error('Не удалось добавить IP')
  } finally {
    ipLoading.value = false
  }
}

const handleRemoveIp = async (ipId) => {
  ipLoading.value = true
  try {
    ipList.value = await clientStore.removeIp(ipClientId.value, ipId)
    notify.success('IP удалён')
  } catch {
    notify.error('Не удалось удалить IP')
  } finally {
    ipLoading.value = false
  }
}

const handleToggleIp = async (ip) => {
  ipLoading.value = true
  try {
    ipList.value = await clientStore.toggleIp(ipClientId.value, ip.ip_id, !ip.ip_active)
  } catch {
    notify.error('Не удалось изменить статус IP')
  } finally {
    ipLoading.value = false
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

        <v-btn
            v-if="isAdmin"
            color="#6d5efc"
            prepend-icon="mdi-plus"
            variant="elevated"
            @click="openCreate"
        >
          Добавить
        </v-btn>
      </div>
    </div>

    <v-card class="content-card" variant="outlined">
      <v-card-text>
        <v-data-table :headers="headers" :items="items" :loading="loading" item-key="id" :items-per-page="10">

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

          <template #item.actions="{ item }">
            <div class="d-flex ga-2 justify-end">
              <v-btn
                  icon="mdi-ip-network"
                  variant="text"
                  size="small"
                  color="#6d5efc"
                  @click="openIpDialog(item)"
              ></v-btn>
              <v-btn icon="mdi-pencil" variant="text" size="small" color="primary" @click="openEdit(item)"></v-btn>
              <v-btn icon="mdi-delete" variant="text" size="small" color="error" @click="confirmDelete(item.id)"></v-btn>
            </div>
          </template>

        </v-data-table>
      </v-card-text>
    </v-card>
  </div>

  <!-- Диалог создания / редактирования клиента -->
  <v-dialog v-model="dialog" max-width="500">
    <v-card :title="isEdit ? 'Редактировать клиента' : 'Новый клиент'">
      <v-card-text>
        <v-form v-model="valid" @submit.prevent="handleSave">
          <v-text-field v-model="form.name" label="Название" :rules="[v => !!v || 'Обязательно']"></v-text-field>

          <v-text-field
              v-if="!isEdit"
              v-model="form.username"
              label="Username"
              :rules="[v => !!v || 'Обязательно']"
          ></v-text-field>

          <v-text-field
              v-model="form.password"
              label="Пароль"
              type="password"
              :placeholder="isEdit ? 'Оставьте пустым, чтобы не менять' : ''"
              :rules="isEdit ? [] : [v => !!v || 'Обязательно']"
          ></v-text-field>

          <v-text-field v-model.number="form.balance" label="Баланс" type="number"></v-text-field>

          <v-switch
              v-if="isEdit"
              v-model="form.isBlocked"
              label="Заблокирован"
              color="error"
          ></v-switch>
        </v-form>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="dialog = false">Отмена</v-btn>
        <v-btn color="#6d5efc" :loading="loading" @click="handleSave">
          {{ isEdit ? 'Сохранить' : 'Создать' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <!-- Диалог удаления клиента -->
  <v-dialog v-model="deleteDialog" max-width="450">
    <v-card>
      <v-card-title class="d-flex align-center ga-2">
        <v-icon color="error">mdi-alert-circle</v-icon>
        Удаление клиента
      </v-card-title>
      <v-card-text>
        Вы уверены, что хотите удалить клиента?
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="deleteDialog = false">Отмена</v-btn>
        <v-btn color="error" variant="elevated" @click="handleConfirmDelete">Удалить</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <!-- Диалог управления IP -->
  <v-dialog v-model="ipDialog" max-width="520">
    <v-card>
      <v-card-title class="d-flex align-center ga-2">
        <v-icon color="#6d5efc">mdi-ip-network</v-icon>
        IP-адреса — {{ ipClientName }}
      </v-card-title>

      <v-card-text>

        <!-- Добавить новый IP -->
        <v-form v-model="newIpValid" @submit.prevent="handleAddIp">
          <div class="d-flex ga-2 align-start mb-4">
            <v-text-field
                v-model="newIp"
                label="Новый IP-адрес"
                placeholder="192.168.0.1"
                density="compact"
                hide-details="auto"
                :rules="[ipRule]"
            ></v-text-field>
            <v-btn
                color="#6d5efc"
                variant="elevated"
                :loading="ipLoading"
                :disabled="!newIpValid"
                @click="handleAddIp"
            >
              Добавить
            </v-btn>
          </div>
        </v-form>

        <!-- Лоадер -->
        <v-progress-linear v-if="ipLoading" indeterminate color="#6d5efc" class="mb-2"></v-progress-linear>

        <!-- Пустое состояние -->
        <div v-if="!ipLoading && ipList.length === 0" class="text-center text-medium-emphasis py-6">
          <v-icon size="40" class="mb-2" color="grey">mdi-ip-network-outline</v-icon>
          <div>Нет разрешённых IP-адресов</div>
        </div>

        <!-- Список IP -->
        <v-list v-else lines="one" density="compact">
          <v-list-item
              v-for="ip in ipList"
              :key="ip.ip_id"
              :subtitle="ip.ip_createdAt ? `Добавлен: ${ip.ip_createdAt}` : ''"
          >
            <template #prepend>
              <v-icon :color="ip.ip_active ? 'success' : 'error'" class="mr-1">mdi-circle-small</v-icon>
            </template>

            <template #title>
              <span :class="{ 'text-medium-emphasis': !ip.ip_active }">{{ ip.ip_address }}</span>
            </template>

            <template #append>
              <div class="d-flex ga-1">
                <v-btn
                    :icon="ip.ip_active ? 'mdi-toggle-switch' : 'mdi-toggle-switch-off'"
                    :color="ip.ip_active ? 'success' : 'grey'"
                    variant="text"
                    size="small"
                    :loading="ipLoading"
                    @click="handleToggleIp(ip)"
                ></v-btn>
                <v-btn
                    icon="mdi-delete"
                    color="error"
                    variant="text"
                    size="small"
                    @click="handleRemoveIp(ip.ip_id)"
                ></v-btn>
              </div>
            </template>
          </v-list-item>
        </v-list>

      </v-card-text>

      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="ipDialog = false">Закрыть</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>