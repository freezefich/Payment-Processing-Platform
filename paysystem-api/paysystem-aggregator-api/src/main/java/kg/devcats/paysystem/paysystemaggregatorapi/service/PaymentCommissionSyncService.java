package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemaggregatorapi.payload.response.PaymentCommissionResponse;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PaymentCommissionSyncService {

    private final PaymentRepository paymentRepository;

    public PaymentCommissionSyncService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Page<PaymentCommissionResponse> findAllSuccessPayments(LocalDate date, Pageable pageable) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        return paymentRepository
            .findAllSuccessPayments(start, end, pageable)
            .map(payment -> new PaymentCommissionResponse(
                payment.getId(),
                payment.getClient().getId(),
                payment.getService().getId(),
                payment.getRequisite(),
                payment.getAmount(),
                payment.getStatus().name(),
                payment.getCreatedAt(),
                payment.getFinalizedAt()
            ));
    }
}