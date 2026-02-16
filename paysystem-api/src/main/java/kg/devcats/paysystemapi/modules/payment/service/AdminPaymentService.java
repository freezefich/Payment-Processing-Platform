package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentFinalizeResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.mapper.PaymentMapper;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AdminPaymentService {

    private final PaymentRepository paymentRepository;
    private final SystemLogService systemLogService;
    private final PaymentMapper paymentMapper;

    public AdminPaymentService(PaymentRepository paymentRepository, SystemLogService systemLogService, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.systemLogService = systemLogService;
        this.paymentMapper = paymentMapper;
    }

    @Transactional
    public Page<PaymentResponse> findAll(Pageable pageable) {
        return paymentRepository.findAll(pageable)
            .map(paymentMapper::mapToPaymentResponse);
    }

    @Transactional
    public PaymentFinalizeResponse finalizeFailed(Long paymentId) {
        if (paymentId == null || paymentId <= 0) {
            throw new IllegalArgumentException("Invalid payment ID: " + paymentId);
        }

        int updated = paymentRepository.updateFinalStatus(
            paymentId,
            PaymentStatus.FAILED,
            LocalDateTime.now()
        );

        if (updated == 0) {
            boolean exists = paymentRepository.existsById(paymentId);
            if (!exists) {
                throw new EntityNotFoundException("Payment not found: " + paymentId);
            }

            systemLogService.warn(
                "ADMIN_PAYMENT_FINALIZE",
                "Payment " + paymentId + " already finalized, skipping FAILED"
            );
            return new PaymentFinalizeResponse(
                paymentId,
                PaymentStatus.FAILED,
                false,
                "Payment was already finalized, nothing changed"
            );
        }

        systemLogService.info(
            "ADMIN_PAYMENT_FINALIZE",
            "Payment " + paymentId + " successfully finalized as FAILED"
        );

        return new PaymentFinalizeResponse(
            paymentId,
            PaymentStatus.FAILED,
            true,
            "Payment successfully finalized as FAILED"
        );
    }
}