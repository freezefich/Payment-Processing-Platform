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
public class AdminPaymentManagementService implements PaymentManagementService {

    private final PaymentRepository paymentRepository;
    private final SystemLogService systemLogService;
    private final PaymentMapper paymentMapper;

    public AdminPaymentManagementService(PaymentRepository paymentRepository, SystemLogService systemLogService, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.systemLogService = systemLogService;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse findById(Long paymentId) {
        PaymentResponse paymentResponse = paymentRepository
            .findByIdAndRemovedAtIsNull(paymentId)
            .map(paymentMapper::mapToPaymentResponse)
            .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
        return paymentResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> findAll(Pageable pageable) {
        Page<PaymentResponse> paymentResponsePage = paymentRepository
            .findAllByRemovedAtIsNull(pageable)
            .map(paymentMapper::mapToPaymentResponse);
        return paymentResponsePage;
    }


    @Override
    @Transactional
    public PaymentFinalizeResponse finalizeInProgressPayment(Long paymentId) {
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