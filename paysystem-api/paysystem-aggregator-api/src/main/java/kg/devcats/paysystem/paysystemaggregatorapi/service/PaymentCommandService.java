package kg.devcats.paysystem.paysystemaggregatorapi.service;

public interface PaymentCommandService {
    void markInProgress(Long paymentId);
    void markSuccess(Long paymentId);
    void markFailed(Long paymentId);
    void markRefundInProgress(Long paymentId);
    void markRefunded(Long paymentId);
    void markRefundFailed(Long paymentId);
    void markExpired(Long paymentId);
}
