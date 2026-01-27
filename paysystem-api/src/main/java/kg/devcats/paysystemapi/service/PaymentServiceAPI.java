package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;

public interface PaymentServiceAPI {
    PaymentResponse createPayment(PaymentRequest payment);
}
