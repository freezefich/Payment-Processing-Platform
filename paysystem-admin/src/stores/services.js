import { defineStore } from 'pinia'

export const useServicesStore = defineStore('services', {
    state: () => ({
        items: [
            {
                id: 1,
                name: 'MegaPay',
                enabled: true,
                createdat: '2026-01-10T09:15:00Z',
                updatedat: '2026-01-20T11:40:00Z',
                removedat: null,
            },
            {
                id: 2,
                name: 'QuickMoney',
                enabled: true,
                createdat: '2026-01-05T12:00:00Z',
                updatedat: '2026-01-18T08:10:00Z',
                removedat: null,
            },
            {
                id: 3,
                name: 'FastTransfer',
                enabled: false,
                createdat: '2025-12-15T14:30:00Z',
                updatedat: '2026-01-12T10:20:00Z',
                removedat: null,
            },
            {
                id: 4,
                name: 'SecurePay',
                enabled: true,
                createdat: '2026-01-01T08:00:00Z',
                updatedat: '2026-01-22T16:45:00Z',
                removedat: null,
            },
            {
                id: 5,
                name: 'ArchivedService',
                enabled: false,
                createdat: '2025-11-20T10:00:00Z',
                updatedat: '2026-01-01T12:00:00Z',
                removedat: '2026-01-15T00:00:00Z',
            },
            {
                id: 6,
                name: 'PaymentHub',
                enabled: true,
                createdat: '2026-01-08T10:30:00Z',
                updatedat: '2026-01-25T09:15:00Z',
                removedat: null,
            },
            {
                id: 7,
                name: 'CryptoGateway',
                enabled: true,
                createdat: '2026-01-12T14:00:00Z',
                updatedat: '2026-01-26T18:20:00Z',
                removedat: null,
            },
            {
                id: 8,
                name: 'InstantPay',
                enabled: false,
                createdat: '2025-11-28T16:45:00Z',
                updatedat: '2026-01-10T12:00:00Z',
                removedat: null,
            },
            {
                id: 9,
                name: 'GlobalTransfer',
                enabled: true,
                createdat: '2026-01-15T11:20:00Z',
                updatedat: '2026-01-27T14:30:00Z',
                removedat: null,
            },
            {
                id: 10,
                name: 'ExpressPay',
                enabled: true,
                createdat: '2026-01-20T08:50:00Z',
                updatedat: '2026-01-27T10:10:00Z',
                removedat: null,
            },
            {
                id: 11,
                name: 'LegacySystem',
                enabled: false,
                createdat: '2025-10-15T12:00:00Z',
                updatedat: '2025-12-20T15:30:00Z',
                removedat: '2026-01-05T10:00:00Z',
            },
        ],
    }),

    getters: {
        allServices() {
            return this.items
        },
        activeServices() {
            return this.items.filter((s) => s.enabled && !s.removedat)
        },
    },
})
