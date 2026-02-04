package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;

public interface PaymentService {
    PaymentResponse createPayment(PaymentRequest payment);

    PaymentStatusResponse getPaymentStatus(Long paymentId);
    PaymentResponse processPayment(Long paymentId);

}
