package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.persistence.entity.Payment;

public interface PaymentCommandService {

    Payment savePayment(Payment payment);

    void saveFailedPayment(Long paymentId);
}

