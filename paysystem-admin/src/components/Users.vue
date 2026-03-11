<script setup>
import { computed, onMounted, ref } from 'vue'
import { VDataTable } from 'vuetify/components'
import { useUsersStore } from '@/stores/users.store.js'
import { useNotifyStore } from '@/stores/notify.store.js'

const store = useUsersStore()
const notify = useNotifyStore()

const headers = [
  { title: 'ID', key: 'id', width: '90px' },
  { title: 'Email', key: 'email' },
  { title: 'Активен', key: 'enabled', align: 'center' },
  { title: 'Роли', key: 'roles' },
  { title: 'Создан', key: 'createdAt' },
  { title: 'Обновлён', key: 'updatedAt' },
  { title: 'Последний сеанс', key: 'lastLoginAt' },
  { title: 'Действия', key: 'actions', sortable: false, align: 'end', width: '160px' },
]

const loading = computed(() => store.loading)
const error = computed(() => store.error)
const items = computed(() => store.allUsers)

const roleOptions = ['ADMIN', 'MANAGER', 'INCIDENT_MANAGER']

const createDialog = ref(false)
const editDialog = ref(false)
const deleteDialog = ref(false)

const createFormRef = ref(null)
const editFormRef = ref(null)

const selected = ref(null)

const createForm = ref({
  email: '',
  password: '',
  roles: [],
})

const editForm = ref({
  id: null,
  email: '',
  password: '',
  roles: [],
  enabled: true,
})

const rules = {
  required: (v) => !!v || 'Обязательно',
  email: (v) => /.+@.+\..+/.test(v) || 'Некорректный email',
  min6orEmpty: (v) => !v || v.length >= 6 || 'Минимум 6 символов',
  min6: (v) => (v && v.length >= 6) || 'Минимум 6 символов',
}

const openCreate = () => {
  createForm.value = { email: '', password: '', roles: [] }
  createDialog.value = true
}

const submitCreate = async () => {
  const ok = await createFormRef.value?.validate()
  if (!ok?.valid) return

  await store.createUser({
    email: createForm.value.email.trim(),
    password: createForm.value.password,
    roles: createForm.value.roles,
  })

  notify.success('Пользователь успешно создан')
  createDialog.value = false
}

const openEdit = (user) => {
  editForm.value = {
    id: user.id,
    email: user.email,
    password: '',
    roles: [...(user.roles || [])],
    enabled: !!user.enabled,
  }
  editDialog.value = true
}

const submitEdit = async () => {
  const ok = await editFormRef.value?.validate()
  if (!ok?.valid) return

  const payload = {
    email: editForm.value.email.trim(),
    roles: editForm.value.roles,
    enabled: editForm.value.enabled,
  }

  if (editForm.value.password && editForm.value.password.length > 0) {
    payload.password = editForm.value.password
  }

  await store.updateUser(editForm.value.id, payload)
  notify.success('Пользователь успешно обновлён')
  editDialog.value = false
}

const openDelete = (user) => {
  selected.value = user
  deleteDialog.value = true
}

const confirmDelete = async () => {
  if (!selected.value) return
  await store.deleteUser(selected.value.id)
  notify.success('Пользователь успешно удалён')
  deleteDialog.value = false
  selected.value = null
}

const handleRefresh = async () => {
  await store.fetchUsers()
}

onMounted(handleRefresh)
</script>

<template>
  <div class="content-wrapper">
    <div class="content-header">
      <div class="title-group">
        <v-icon size="32">mdi-account-multiple</v-icon>
        <h1 class="page-title">Пользователи</h1>
      </div>

      <div class="d-flex ga-2">
        <v-btn variant="tonal" color="primary" prepend-icon="mdi-plus" @click="openCreate">
          Добавить
        </v-btn>

        <v-btn icon variant="text" @click="handleRefresh" :disabled="loading">
          <v-icon>mdi-refresh</v-icon>
        </v-btn>
      </div>
    </div>


    <v-card elevation="0" class="table-card">
      <VDataTable
          :headers="headers"
            :items="items"
            :loading="loading"
            item-key="id"
            :items-per-page="10"
      >
        <template #item.enabled="{ value }">
          <v-chip size="small" :variant="value ? 'tonal' : 'outlined'" :color="value ? 'success' : 'error'">
            {{ value ? 'Да' : 'Нет' }}
          </v-chip>
        </template>

        <template #item.roles="{ value }">
          <div class="d-flex ga-1 flex-wrap">
            <v-chip v-for="r in (value || [])" :key="r" size="small" variant="tonal" color="primary">
              {{ r }}
            </v-chip>
            <span v-if="!value || value.length === 0">—</span>
          </div>
        </template>

        <template #item.actions="{ item }">
          <div class="d-flex ga-2 justify-end">
            <v-btn size="small" variant="tonal" @click="openEdit(item)" prepend-icon="mdi-pencil">
              Изм.
            </v-btn>
            <v-btn size="small" variant="tonal" color="error" @click="openDelete(item)" prepend-icon="mdi-delete">
              Уд.
            </v-btn>
          </div>
        </template>
      </VDataTable>
    </v-card>

    <!-- CREATE -->
    <v-dialog v-model="createDialog" max-width="520">
      <v-card>
        <v-card-title class="text-h6">Новый пользователь</v-card-title>
        <v-card-text>
          <v-form ref="createFormRef">
            <v-text-field
                v-model="createForm.email"
                label="Email"
                type="email"
                :rules="[rules.required, rules.email]"
                autocomplete="off"
            />

            <v-text-field
                v-model="createForm.password"
                label="Пароль"
                type="password"
                :rules="[rules.required, rules.min6]"
                autocomplete="new-password"
            />

            <v-select
                v-model="createForm.roles"
                :items="roleOptions"
                label="Роли"
                multiple
                chips
                clearable
            />
          </v-form>
        </v-card-text>
        <v-card-actions class="justify-end">
          <v-btn variant="text" @click="createDialog = false">Отмена</v-btn>
          <v-btn color="primary" @click="submitCreate" :loading="loading">Создать</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- EDIT -->
    <v-dialog v-model="editDialog" max-width="520">
      <v-card>
        <v-card-title class="text-h6">Редактировать пользователя</v-card-title>
        <v-card-text>
          <v-form ref="editFormRef">
            <v-text-field
                v-model="editForm.email"
                label="Email"
                type="email"
                :rules="[rules.required, rules.email]"
            />

            <v-text-field
                v-model="editForm.password"
                label="Новый пароль (необязательно)"
                type="password"
                :rules="[rules.min6orEmpty]"
                autocomplete="new-password"
            />

            <v-switch v-model="editForm.enabled" label="Активен" />

            <v-select
                v-model="editForm.roles"
                :items="roleOptions"
                label="Роли"
                multiple
                chips
                clearable
            />
          </v-form>
        </v-card-text>
        <v-card-actions class="justify-end">
          <v-btn variant="text" @click="editDialog = false">Отмена</v-btn>
          <v-btn color="primary" @click="submitEdit" :loading="loading">Сохранить</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- DELETE confirm -->
    <v-dialog v-model="deleteDialog" max-width="460">
      <v-card>
        <v-card-title class="text-h6">Удалить пользователя?</v-card-title>
        <v-card-text>
          <div v-if="selected">
            Пользователь: <b>{{ selected.email }}</b>
          </div>
          <div class="text-medium-emphasis mt-2">
            Это действие нельзя отменить.
          </div>
        </v-card-text>
        <v-card-actions class="justify-end">
          <v-btn variant="text" @click="deleteDialog = false">Отмена</v-btn>
          <v-btn color="error" @click="confirmDelete" :loading="loading">Удалить</v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<style scoped>
.content-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.title-group {
  display: flex;
  align-items: center;
  gap: 12px;
}
.table-card {
  border-radius: 14px;
}
</style>