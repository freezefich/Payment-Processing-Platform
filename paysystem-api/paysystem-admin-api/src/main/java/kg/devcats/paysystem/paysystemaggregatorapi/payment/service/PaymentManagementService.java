package kg.devcats.paysystem.paysystemaggregatorapi.payment.service;


import kg.devcats.paysystem.paysystemcore.payload.response.PaymentFinalizeResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentManagementService {

    PaymentResponse findById(Long paymentId);

    Page<PaymentResponse> findAll(Pageable pageable);

    PaymentFinalizeResponse finalizeInProgressPayment(Long paymentId);
}

