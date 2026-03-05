package kg.devcats.paysystem.paysystemaggregatorapi.service;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

@Service
public class DashboardMetricsService {

    private final MeterRegistry registry;

    public DashboardMetricsService(MeterRegistry registry) {
        this.registry = registry;
    }

    private long counterValue(String name) {
        var c = registry.find(name).counter();
        return c == null ? 0L : (long) c.count();
    }

    public long totalPayments() { return counterValue("paysystem_payments_total"); }
    public long successPayments() { return counterValue("paysystem_payments_success_total"); }
    public long failedPayments() { return counterValue("paysystem_payments_failed_total"); }
    public long rollbackPayments() { return counterValue("paysystem_payments_refunded_total"); }
    public long manualFinalizations() { return counterValue("paysystem_payments_manual_finalized_total"); }
}