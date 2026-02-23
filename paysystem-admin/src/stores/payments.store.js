import { defineStore } from 'pinia'
import { usePaymentsService } from '@/services/payments.service'

const paymentsService = usePaymentsService()

export const usePaymentsStore = defineStore('payments', {
  state: () => ({
    items: [],
    loading: false,
    error: null,

    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0,
    sort: 'createdAt,desc',
  }),

  getters: {
    allPayments: (state) => state.items,
  },

  actions: {
    async getPaymentById(id) {
      return await paymentsService.getPaymentById(id)
    },

    async fetchPayments(page = this.page, size = this.size, sort = this.sort) {
      this.loading = true
      this.error = null

      try {
        const { items, page: meta } = await paymentsService.getAllPayments(page, size, sort)

        this.items = items
        this.page = meta.number
        this.size = meta.size
        this.totalElements = meta.totalElements
        this.totalPages = meta.totalPages
        this.sort = sort
      } catch (error) {
        const errorMessage =
          error.response?.data?.error_message ||
          error.response?.data?.message ||
          error.message ||
          'Ошибка при загрузке платежей'

        this.error = errorMessage
        throw error
      } finally {
        this.loading = false
      }
    },

    async finalizePayment(paymentId) {
      this.loading = true
      this.error = null

      try {
        await paymentsService.finalizePayment(paymentId)
        await this.fetchPayments(this.page, this.size, this.sort)
      } catch (error) {
        const errorMessage =
          error.response?.data?.error_message ||
          error.response?.data?.message ||
          error.message ||
          'Ошибка при финализации платежа'

        this.error = errorMessage
        throw error
      } finally {
        this.loading = false
      }
    },
      async refundPayment(paymentId, reason) {
          this.loading = true
          this.error = null

          try {
              await paymentsService.refundPayment(paymentId, reason)
              await this.fetchPayments(this.page, this.size, this.sort)
          } catch (error) {
              const errorMessage =
                  error.response?.data?.error_message ||
                  error.response?.data?.message ||
                  error.message ||
                  'Ошибка при rollback (refund) платежа'

              this.error = errorMessage
              throw error
          } finally {
              this.loading = false
          }
      },

    async nextPage() {
      if (this.page + 1 < this.totalPages) {
        await this.fetchPayments(this.page + 1, this.size, this.sort)
      }
    },

    async prevPage() {
      if (this.page > 0) {
        await this.fetchPayments(this.page - 1, this.size, this.sort)
      }
    },

    async setSort(sort) {
      this.sort = sort
      await this.fetchPayments(0, this.size, this.sort)
    },
  },
})
