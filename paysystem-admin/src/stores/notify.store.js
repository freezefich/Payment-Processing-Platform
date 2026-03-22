import { defineStore } from 'pinia'

export const useNotifyStore = defineStore('notify', {
    state: () => ({
        show: false,
        text: '',
        type: 'info',
        timeout: 3000,
    }),

    actions: {
        push({ text, type = 'info', timeout = 3000 }) {
            this.text = text
            this.type = type
            this.timeout = timeout
            this.show = true
        },

        success(text) {
            this.push({ text, type: 'success', timeout: 3000 })
        },

        error(text) {
            this.push({ text, type: 'error', timeout: 3000 })
        },

        info(text) {
            this.push({ text, type: 'info', timeout: 3000 })
        },

        warning(text) {
            this.push({ text, type: 'warning', timeout: 3000 })
        },

        close() {
            this.show = false
        },
    },
})