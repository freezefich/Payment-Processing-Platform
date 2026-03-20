package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.payload.request.PaymentRequest;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;

public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest payment, String idempotencyKey);

    PaymentResponse processPayment(Long paymentId);

    PaymentStatusResponse createAndProcessPayment(PaymentRequest request, String idempotencyKey);

    PaymentStatusResponse getPaymentStatus(Long paymentId);

    PaymentStatusResponse refundPayment(Long paymentId, String reason);
}
