<script setup>
import { ref, watch } from 'vue'
import { useClientsStore } from '@/stores/clients.store.js'
import { useNotifyStore } from '@/stores/notify.store.js'

const props = defineProps({
  modelValue: Boolean,
  item: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue'])

const clientStore = useClientsStore()
const notify = useNotifyStore()

const ipList = ref([])
const ipLoading = ref(false)
const newIp = ref('')
const newIpValid = ref(false)

const ipRule = v => /^(\d{1,3}\.){3}\d{1,3}$/.test(v) || 'Неверный формат IP'

watch(() => props.modelValue, async (val) => {
  if (!val || !props.item) return
  newIp.value = ''
  ipLoading.value = true
  try {
    ipList.value = await clientStore.fetchClientIps(props.item.id)
  } catch {
    notify.error('Не удалось загрузить IP')
  } finally {
    ipLoading.value = false
  }
})

const close = () => emit('update:modelValue', false)

const handleAddIp = async () => {
  if (!newIpValid.value) return
  ipLoading.value = true
  try {
    ipList.value = await clientStore.addIp(props.item.id, newIp.value)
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
    ipList.value = await clientStore.removeIp(props.item.id, ipId)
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
    ipList.value = await clientStore.toggleIp(props.item.id, ip.ip_id, !ip.ip_active)
  } catch {
    notify.error('Не удалось изменить статус IP')
  } finally {
    ipLoading.value = false
  }
}
</script>

<template>
  <v-dialog :model-value="modelValue" max-width="520" @update:model-value="close">
    <v-card>
      <v-card-title class="d-flex align-center ga-2">
        <v-icon color="#6d5efc">mdi-ip-network</v-icon>
        IP-адреса — {{ item?.name }}
      </v-card-title>
      <v-card-text>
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
            <v-btn color="#6d5efc" variant="elevated" :loading="ipLoading" :disabled="!newIpValid" @click="handleAddIp">
              Добавить
            </v-btn>
          </div>
        </v-form>

        <v-progress-linear v-if="ipLoading" indeterminate color="#6d5efc" class="mb-2"></v-progress-linear>

        <div v-if="!ipLoading && ipList.length === 0" class="text-center text-medium-emphasis py-6">
          <v-icon size="40" class="mb-2" color="grey">mdi-ip-network-outline</v-icon>
          <div>Нет разрешённых IP-адресов</div>
        </div>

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
                    variant="text" size="small"
                    :loading="ipLoading"
                    @click="handleToggleIp(ip)"
                ></v-btn>
                <v-btn icon="mdi-delete" color="error" variant="text" size="small" @click="handleRemoveIp(ip.ip_id)"></v-btn>
              </div>
            </template>
          </v-list-item>
        </v-list>
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn variant="text" @click="close">Закрыть</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>