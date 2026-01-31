import { defineStore } from 'pinia'

export const useClientsStore = defineStore('clients', {
    state: () => ({
        items: [
            {
                id: 1,
                name: 'OBANK',
                username: 'obank',
                balance: 1500.50,
                isBlocked: false,
                createdAt: '2026-01-26 12:30',
            },
            {
                id: 2,
                name: 'BAKAI BANK',
                username: 'bakai',
                balance: 0,
                isBlocked: true,
                createdAt: '2026-01-25 10:10',
            },
            {
                id: 3,
                name: 'KOMPANION BANK',
                username: 'kompanion',
                balance: 320.75,
                isBlocked: false,
                createdAt: '2026-01-24 09:45',
            },
            {
                id: 4,
                name: 'ELDIK BANK',
                username: 'eldik',
                balance: 0,
                isBlocked: true,
                createdAt: '2026-01-23 18:20',
            },
            {
                id: 5,
                name: 'MBANK',
                username: 'mbank',
                balance: 45.30,
                isBlocked: false,
                createdAt: '2026-01-22 14:05',
            },
            {
                id: 6,
                name: 'FINCA BANK',
                username: 'finca',
                balance: 1200,
                isBlocked: false,
                createdAt: '2026-01-21 11:00',
            },
            {
                id: 7,
                name: 'OPTIMA BANK',
                username: 'optima',
                balance: 5.75,
                isBlocked: true,
                createdAt: '2026-01-20 16:40',
            },
            {
                id: 8,
                name: 'AYIL BANK',
                username: 'ayil',
                balance: 890.9,
                isBlocked: false,
                createdAt: '2026-01-19 13:15',
            },
            {
                id: 9,
                name: 'SIGMA BANK',
                username: 'sigma',
                balance: 67,
                isBlocked: false,
                createdAt: '2026-01-18 08:55',
            },
            {
                id: 10,
                name: 'TINKOV BANK',
                username: 'tinkov',
                balance: 0,
                isBlocked: true,
                createdAt: '2026-01-17 17:30',
            },
        ],
    }),

    getters: {
        allClients(state) {
            return state.items
        },
    },
})
