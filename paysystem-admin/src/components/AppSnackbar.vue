<template>
  <v-snackbar v-model="show" :timeout="timeout" location="top right">
    <v-alert :type="type" variant="tonal" class="ma-0">
      {{ text }}
    </v-alert>
  </v-snackbar>
</template>

<script setup>
import { storeToRefs } from 'pinia'
import { useNotifyStore } from '@/stores/notify.store.js'

const notify = useNotifyStore()
const { show, text, type, timeout } = storeToRefs(notify)
</script>