import { defineStore } from 'pinia'

export const useAccountsStore = defineStore('accounts', {
  state: () => ({
    items: [
      {
        id: 1,
        serviceName: 'Энергосбыт',
        requisite: '123456',
        fullName: 'Асан Асанов',
        balance: 150.5,
        enabled: true,
        createdAt: '2026-01-26 12:30',
      },
      {
        id: 2,
        serviceName: 'Megaline',
        requisite: '452026',
        fullName: 'Иван Иванов',
        balance: 10,
        enabled: false,
        createdAt: '2026-01-25 10:10',
      },
      {
        id: 3,
        serviceName: 'Водоканал',
        requisite: '778901',
        fullName: 'Бакыт Кадыров',
        balance: 320.75,
        enabled: true,
        createdAt: '2026-01-24 09:45',
      },
      {
        id: 4,
        serviceName: 'Газпром',
        requisite: '990112',
        fullName: 'Ольга Петрова',
        balance: 0,
        enabled: false,
        createdAt: '2026-01-23 18:20',
      },
      {
        id: 5,
        serviceName: 'Beeline',
        requisite: '555888',
        fullName: 'Нурбек Садыков',
        balance: 45.3,
        enabled: true,
        createdAt: '2026-01-22 14:05',
      },
      {
        id: 6,
        serviceName: 'MegaCom',
        requisite: '334455',
        fullName: 'Айгуль Исакова',
        balance: 1200,
        enabled: true,
        createdAt: '2026-01-21 11:00',
      },
      {
        id: 7,
        serviceName: 'Tele2',
        requisite: '667788',
        fullName: 'Алексей Смирнов',
        balance: 5.75,
        enabled: false,
        createdAt: '2026-01-20 16:40',
      },
      {
        id: 8,
        serviceName: 'Кыргызтелеком',
        requisite: '101010',
        fullName: 'Тимур Абдылдаев',
        balance: 890.9,
        enabled: true,
        createdAt: '2026-01-19 13:15',
      },
      {
        id: 9,
        serviceName: 'O! Mobile',
        requisite: '202020',
        fullName: 'Мария Иванова',
        balance: 67,
        enabled: true,
        createdAt: '2026-01-18 08:55',
      },
      {
        id: 10,
        serviceName: 'Инфоком',
        requisite: '303030',
        fullName: 'Руслан Токтогулов',
        balance: 0,
        enabled: false,
        createdAt: '2026-01-17 17:30',
      },
    ],
  }),


  getters: {
    allAccounts(state) {
      return state.items
    }
  },
})
