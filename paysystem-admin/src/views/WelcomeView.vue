<script setup>
import { useAuthStore } from '@/stores/auth.store'

const auth = useAuthStore()
</script>

<template>
    <div class="content-shell">
        <div class="content-header">
            <div class="d-flex align-center ga-3">
                <v-icon size="32" color="#6d5efc">mdi-home</v-icon>
                <h1>Добро пожаловать</h1>
            </div>
        </div>

        <v-card class="content-card" variant="outlined">
            <v-card-text>
                <p class="text-h6">{{ auth.userName }}</p>
                <p class="text-medium-emphasis">Роль: {{ auth.userRoleLabel }}</p>
            </v-card-text>
        </v-card>
    </div>
</template>