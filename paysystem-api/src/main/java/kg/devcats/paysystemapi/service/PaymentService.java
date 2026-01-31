package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.dto.response.PaymentStatusResponse;

public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest payment);

    PaymentStatusResponse getPaymentStatus(Long paymentId);
    PaymentResponse processPayment(Long paymentId);

    PaymentStatusResponse getPaymentStatus(Long paymentId);
}
