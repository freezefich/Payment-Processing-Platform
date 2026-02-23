import api from './api'

import { formatDateTime } from '@/utils/dateTimeFormatter.js'

export const usePaymentsService = () => {
  const getAllPayments = async (page = 0, size = 20, sort = 'createdAt,desc') => {
    try {
      const response = await api.get('/admin/payments', {
        params: { page, size, sort },
      })

      const data = response.data

      if (!data?.content || !Array.isArray(data.content)) {
        throw new Error('Invalid payments page format')
      }

      const items = data.content.map(mapPayment)

      return {
        items,
        page: {
          number: data.number,
          size: data.size,
          totalElements: data.totalElements,
          totalPages: data.totalPages,
        },
      }
    } catch (error) {
      console.error('Error fetching payments:', error.response?.data || error.message)
      throw error
    }
  }

  const getPaymentById = async (paymentId) => {
    try {
      const response = await api.get(`/admin/payments/${paymentId}`)
      return mapPayment(response.data)
    } catch (error) {
      console.error('Error fetching payment details:', error.response?.data || error.message)
      throw error
    }
  }

    const refundPayment = async (paymentId, reason) => {
        try {
            const response = await api.post(`/admin/payments/${paymentId}/refund`, { reason })
            return response.data
        } catch (error) {
            console.error('Error refunding payment:', error.response?.data || error.message)
            throw error
        }
    }
    const finalizePayment = async (paymentId) => {
        try {
            const response = await api.post(`/admin/payments/${paymentId}/finalize`)
            return response.data
        } catch (error) {
            console.error('Error finalizing payment:', error.response?.data || error.message)
            throw error
        }
    }

  return { getPaymentById, getAllPayments, finalizePayment, refundPayment }

}

const mapPayment = (p) => ({
  id: p.payment_id,
  clientId: p.payment_client_id,
  serviceId: p.payment_service_id,
  requisite: p.payment_requisite,
  amount: Number(p.payment_amount),
  status: p.payment_status,
  createdAt: formatDateTime(p.payment_created_at),
  finalizedAt: formatDateTime(p.payment_finalized_at),
  removedAt: formatDateTime(p.payment_removed_at),
})


