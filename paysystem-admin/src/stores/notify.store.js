import { defineStore } from 'pinia'

export const useNotifyStore = defineStore('notify', {
    state: () => ({
        show: false,
        text: '',
        type: 'info', // success | error | info | warning
        timeout: 3500,
    }),

    actions: {
        push({ text, type = 'info', timeout = 3500 }) {
            this.text = text
            this.type = type
            this.timeout = timeout
            this.show = true
        },

        success(text) {
            this.push({ text, type: 'success' })
        },

        error(text) {
            this.push({ text, type: 'error', timeout: 6000 })
        },

        info(text) {
            this.push({ text, type: 'info' })
        },

        warning(text) {
            this.push({ text, type: 'warning' })
        },

        close() {
            this.show = false
        },
    },
})