package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.payload.request.PaymentRequest;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;

import java.util.UUID;

public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest payment, UUID idempotencyKey);

    PaymentResponse processPayment(Long paymentId);

    PaymentStatusResponse createAndProcessPayment(PaymentRequest request, UUID idempotencyKey);

    PaymentStatusResponse getPaymentStatus(Long paymentId);

    PaymentStatusResponse refundPayment(Long paymentId, String reason);
}
