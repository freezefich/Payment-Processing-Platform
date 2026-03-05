package kg.devcats.paysystem.paysystemcore.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.Callable;

@Component
public class PaymentMetrics {

    private final Counter created;
    private final Counter success;
    private final Counter failed;
    private final Counter refunded;
    private final Counter manualFinalized;

    private final Timer processingTime;
    private final Timer refundTime;

    public PaymentMetrics(MeterRegistry registry) {
        this.created = Counter.builder("paysystem_payments_created_total")
                .description("Количество созданных платежей")
                .register(registry);

        this.success = Counter.builder("paysystem_payments_success_total")
                .description("Количество успешных платежей")
                .register(registry);

        this.failed = Counter.builder("paysystem_payments_failed_total")
                .description("Количество платежей со статусом FAILED")
                .register(registry);

        this.refunded = Counter.builder("paysystem_payments_refunded_total")
                .description("Количество REFUND/ROLLBACK (возвратов)")
                .register(registry);

        this.manualFinalized = Counter.builder("paysystem_payments_manual_finalized_total")
                .description("Количество ручных финализаций")
                .register(registry);

        this.processingTime = Timer.builder("paysystem_payment_processing_seconds")
                .description("Время обработки платежа (сек)")
                .publishPercentileHistogram(true)
                .maximumExpectedValue(Duration.ofSeconds(60))
                .register(registry);

        this.refundTime = Timer.builder("paysystem_payment_refund_seconds")
                .description("Время выполнения возврата (сек)")
                .publishPercentileHistogram(true)
                .maximumExpectedValue(Duration.ofSeconds(60))
                .register(registry);
    }

    public void incCreated() { created.increment(); }
    public void incSuccess() { success.increment(); }
    public void incFailed()  { failed.increment(); }
    public void incRefunded(){ refunded.increment(); }
    public void incManualFinalized(){ manualFinalized.increment(); }

    public <T> T recordProcessing(Callable<T> c) {
        try {
            return processingTime.recordCallable(c);
        } catch (Exception e) {
            if (e instanceof RuntimeException re) throw re;
            throw new RuntimeException(e);
        }
    }

    public <T> T recordRefund(Callable<T> c) {
        try {
            return refundTime.recordCallable(c);
        } catch (Exception e) {
            if (e instanceof RuntimeException re) throw re;
            throw new RuntimeException(e);
        }
    }
}