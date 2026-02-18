// src/stores/reports.mock.store.js
import { defineStore } from "pinia";
import { getMockAggregations, getMockReportPayments, getMockReportMeta } from "@/services/reports.mock.service";

export const useReportsMockStore = defineStore("reportsMock", {
  state: () => ({
    meta: {
      services: [],
      statuses: [],
    },

    filters: {
      dateFrom: "",
      dateTo: "",
      status: "",
      serviceId: "",
      amountFrom: "",
      amountTo: "",
    },

    sort: "createdAt,desc",
    page: 0,
    size: 20,

    payments: [],
    totalElements: 0,
    aggregations: null,

    loading: false,
  }),

  actions: {
    init() {
      this.meta = getMockReportMeta();
    },

    setFilters(patch) {
      this.filters = { ...this.filters, ...patch };
      this.page = 0;
    },

    async load() {
      this.loading = true;
      try {
        const [list, agg] = await Promise.all([
          getMockReportPayments({ filters: this.filters, page: this.page, size: this.size, sort: this.sort }),
          getMockAggregations({ filters: this.filters }),
        ]);

        this.payments = list.content;
        this.totalElements = list.totalElements;
        this.aggregations = agg;
      } finally {
        this.loading = false;
      }
    },

    async changePage(p) {
      this.page = p;
      await this.load();
    },

    reset() {
      this.filters = {
        dateFrom: "",
        dateTo: "",
        status: "",
        serviceId: "",
        amountFrom: "",
        amountTo: "",
      };
      this.page = 0;
    },
  },
});
