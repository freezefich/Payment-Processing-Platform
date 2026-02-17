package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentFinalizeResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentManagementService {

    PaymentResponse findById(Long paymentId);

    Page<PaymentResponse> findAll(Pageable pageable);

    PaymentFinalizeResponse finalizeInProgressPayment(Long paymentId);
}

