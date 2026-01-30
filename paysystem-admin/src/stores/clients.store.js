import { defineStore } from 'pinia'

export const useClientsStore = defineStore('clients', {
    state: () => ({
        items: [
            {
                id: 1,
                name: 'Асан Асанов',
                username: 'asan',
                balance: 1500.50,
                isBlocked: false,
                createdAt: '2026-01-26 12:30',
            },
            {
                id: 2,
                name: 'Иван Иванов',
                username: 'ivan',
                balance: 0,
                isBlocked: true,
                createdAt: '2026-01-25 10:10',
            },
            {
                id: 3,
                name: 'Бакыт Кадыров',
                username: 'bakyt',
                balance: 320.75,
                isBlocked: false,
                createdAt: '2026-01-24 09:45',
            },
            {
                id: 4,
                name: 'Ольга Петрова',
                username: 'olga',
                balance: 0,
                isBlocked: true,
                createdAt: '2026-01-23 18:20',
            },
            {
                id: 5,
                name: 'Нурбек Садыков',
                username: 'nurbek',
                balance: 45.30,
                isBlocked: false,
                createdAt: '2026-01-22 14:05',
            },
            {
                id: 6,
                name: 'Айгуль Исакова',
                username: 'aigul',
                balance: 1200,
                isBlocked: false,
                createdAt: '2026-01-21 11:00',
            },
            {
                id: 7,
                name: 'Алексей Смирнов',
                username: 'alexey',
                balance: 5.75,
                isBlocked: true,
                createdAt: '2026-01-20 16:40',
            },
            {
                id: 8,
                name: 'Тимур Абдылдаев',
                username: 'timur',
                balance: 890.9,
                isBlocked: false,
                createdAt: '2026-01-19 13:15',
            },
            {
                id: 9,
                name: 'Мария Иванова',
                username: 'maria',
                balance: 67,
                isBlocked: false,
                createdAt: '2026-01-18 08:55',
            },
            {
                id: 10,
                name: 'Руслан Токтогулов',
                username: 'ruslan',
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
