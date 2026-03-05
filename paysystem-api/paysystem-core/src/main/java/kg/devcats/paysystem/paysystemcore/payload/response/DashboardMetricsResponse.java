package kg.devcats.paysystem.paysystemcore.payload.response;

public record DashboardMetricsResponse(
        long totalPayments,
        long successPayments,
        long failedPayments,
        long rollbackPayments,
        long manualFinalizations
) {}