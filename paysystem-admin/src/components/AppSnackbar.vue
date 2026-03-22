<template>
  <v-snackbar v-model="show" :timeout="timeout" location="top right" class="snackbar-wrapper">
    <div class="alert-container">
      <v-alert :type="type" variant="tonal" class="ma-0 alert-content">
        {{ text }}
      </v-alert>
      <button class="close-btn" @click="notify.close()" aria-label="Close alert">
        ✕
      </button>
    </div>
  </v-snackbar>
</template>

<script setup>
import { storeToRefs } from 'pinia'
import { useNotifyStore } from '@/stores/notify.store.js'

const notify = useNotifyStore()
const { show, text, type, timeout } = storeToRefs(notify)
</script>

<style scoped>
.snackbar-wrapper {
  z-index: 9999 !important;
}

.alert-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
}

.alert-content {
  flex: 1;
  padding: 12px 16px !important;
}

.close-btn {
  flex-shrink: 0;
  background: none;
  border: none;
  color: inherit;
  font-size: 18px;
  cursor: pointer;
  padding: 4px 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.7;
  transition: opacity 0.2s;
}

.close-btn:hover {
  opacity: 1;
}
</style>
