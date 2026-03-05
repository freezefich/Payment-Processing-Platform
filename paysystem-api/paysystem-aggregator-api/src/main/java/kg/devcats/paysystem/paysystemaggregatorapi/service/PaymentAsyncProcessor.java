package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.metrics.PaymentMetrics;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class PaymentAsyncProcessor {

    private final PaymentBusinessService paymentBusinessService;
    private final PaymentCommandService paymentCommandService;
    private final PaymentMetrics paymentMetrics;

    public PaymentAsyncProcessor(PaymentBusinessService paymentBusinessService,
                                 PaymentCommandService paymentCommandService,
                                 PaymentMetrics paymentMetrics) {
        this.paymentBusinessService = paymentBusinessService;
        this.paymentCommandService = paymentCommandService;
        this.paymentMetrics = paymentMetrics;
    }

    @Async
    public void processPaymentAsync(Long paymentId) {
        try {
            paymentMetrics.recordProcessing(() -> {
                paymentBusinessService.doBusiness(paymentId);
                return null;
            });

            paymentCommandService.markSuccess(paymentId);

            paymentMetrics.incSuccess();

        } catch (Exception e) {
            paymentCommandService.markFailed(paymentId);

            paymentMetrics.incFailed();
        }
    }
}