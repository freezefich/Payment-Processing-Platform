package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.logging.PaymentAuditOperation;
import kg.devcats.paysystem.paysystemcore.metrics.PaymentMetrics;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class PaymentAsyncProcessor {

    private final PaymentBusinessService paymentBusinessService;
    private final PaymentCommandService paymentCommandService;
    private final PaymentMetrics paymentMetrics;
    private final SystemLogService systemLogService;

    public PaymentAsyncProcessor(PaymentBusinessService paymentBusinessService,
                                 PaymentCommandService paymentCommandService,
                                 PaymentMetrics paymentMetrics, SystemLogService systemLogService) {
        this.paymentBusinessService = paymentBusinessService;
        this.paymentCommandService = paymentCommandService;
        this.paymentMetrics = paymentMetrics;
        this.systemLogService = systemLogService;
    }

    @Async
    public void processPaymentAsync(Long paymentId, Long clientId, Long serviceId, String requisite) {
        try {
            paymentMetrics.recordProcessing(() -> {
                paymentBusinessService.doBusiness(paymentId);
                return null;
            });

            paymentCommandService.markSuccess(paymentId);

            paymentMetrics.incSuccess();
            systemLogService.info(
                    PaymentAuditOperation.PAYMENT_PROCESS.name(),
                    "TWO-STEP Payment " + paymentId + " completed successfully",
                    clientId,
                    serviceId,
                    paymentId,
                    requisite
            );

        } catch (Exception e) {
            paymentCommandService.markFailed(paymentId);

            paymentMetrics.incFailed();

            systemLogService.error(
                    PaymentAuditOperation.PAYMENT_PROCESS.name(),
                    "Payment " + paymentId + " failed: " + e.getMessage(),
                    e
            );
        }
    }
}