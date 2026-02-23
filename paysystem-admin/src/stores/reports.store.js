import { defineStore } from 'pinia'
import {
  fetchPaymentsReport,
  fetchPaymentsAggByStatuses,
} from '@/services/reports.service'

export const useReportsStore = defineStore('reports', {
  state: () => ({
    filters: {
      dateFrom: '',
      dateTo: '',
      status: '',
      serviceId: '',
      clientId: '',
      requisite: '',
      amountFrom: '',
      amountTo: '',
    },

    page: 0,
    size: 20,
    sort: 'createdAt,desc',

    rows: [],
    totalElements: 0,

    agg: null, // PaymentsAggDto
    loading: false,
  }),

  actions: {
    setFilters(patch) {
      this.filters = { ...this.filters, ...patch }
      this.page = 0
    },

    async load() {
      this.loading = true
      try {
        const params = {
          ...this.filters,
          page: this.page,
          size: this.size,
          sort: this.sort,
        }

        const [listRes, aggRes] = await Promise.all([
          fetchPaymentsReport(params),
          fetchPaymentsAggByStatuses(),
        ])

        this.rows = listRes.data?.content ?? []
        this.totalElements = listRes.data?.totalElements ?? 0
        this.agg = aggRes.data ?? null
      } finally {
        this.loading = false
      }
    },

    async changePage(p) {
      this.page = p
      await this.load()
    },

    reset() {
      this.filters = {
        dateFrom: '',
        dateTo: '',
        status: '',
        serviceId: '',
        clientId: '',
        requisite: '',
        amountFrom: '',
        amountTo: '',
      }
      this.page = 0
    },
  },
})