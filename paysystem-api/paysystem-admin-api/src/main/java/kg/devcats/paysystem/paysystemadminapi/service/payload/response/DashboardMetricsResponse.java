package kg.devcats.paysystem.paysystemadminapi.service.payload.response;

public record DashboardMetricsResponse(
        long totalPayments,
        long successPayments,
        long failedPayments,
        long rollbackPayments,
        long manualFinalizations
) {}