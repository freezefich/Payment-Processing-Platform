package kg.devcats.paysystem.paysystemaggregatorapi.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class PaymentAsyncProcessor {

    private final PaymentBusinessService paymentBusinessService;
    private final PaymentCommandService paymentCommandService;

    public PaymentAsyncProcessor(PaymentBusinessService paymentBusinessService,
                                PaymentCommandService paymentCommandService) {
        this.paymentBusinessService = paymentBusinessService;
        this.paymentCommandService = paymentCommandService;
    }

    @Async
    public void processPaymentAsync(Long paymentId) {
        try {
            paymentBusinessService.doBusiness(paymentId);
            paymentCommandService.markSuccess(paymentId);
        } catch (Exception e) {
            paymentCommandService.markFailed(paymentId);
        }
    }
}
