package kg.devcats.paysystemapi.modules.payment.service;

public interface PaymentCommandService {
    void markInProgress(Long paymentId);
    void markSuccess(Long paymentId);
    void markFailed(Long paymentId);
}
