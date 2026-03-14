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
    sort: 'created_at,desc',

    rows: [],
    totalElements: 0,

    agg: null, // PaymentsAggDto
    loading: false,
    error: null,
  }),

  actions: {
    setFilters(patch) {
      this.filters = { ...this.filters, ...patch }
      this.page = 0
    },

    async load() {
      this.loading = true
      this.error = null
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
      } catch (e) {
        this.error = e?.response?.data?.error_message || e?.message || 'Ошибка загрузки данных'
        this.rows = []
        this.totalElements = 0
        this.agg = null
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
      this.error = null
    },
  },
})