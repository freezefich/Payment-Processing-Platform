package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;

public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest payment);

    PaymentResponse processPayment(Long paymentId);

    PaymentResponse executePayment(PaymentRequest request);

    PaymentStatusResponse getPaymentStatus(Long paymentId);

    PaymentStatusResponse refundPayment(Long paymentId, String reason);
}
