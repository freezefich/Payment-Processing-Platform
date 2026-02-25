// Здесь будет единственное место, которое ты потом заменишь на axios/fetch
export async function getDashboardMetrics(period = "7d") {
    // MOCK: имитация запроса
    await new Promise((r) => setTimeout(r, 400));

    // Можно сделать разные цифры под period (чтобы выглядело реалистично)
    if (period === "today") {
        return {
            totalPayments: 120,
            successPayments: 110,
            failedPayments: 6,
            rollbackPayments: 1,
            manualFinalizations: 2,
        };
    }

    if (period === "30d") {
        return {
            totalPayments: 5400,
            successPayments: 5120,
            failedPayments: 180,
            rollbackPayments: 34,
            manualFinalizations: 66,
        };
    }

    // default: 7d
    return {
        totalPayments: 1280,
        successPayments: 1190,
        failedPayments: 56,
        rollbackPayments: 12,
        manualFinalizations: 22,
    };
}