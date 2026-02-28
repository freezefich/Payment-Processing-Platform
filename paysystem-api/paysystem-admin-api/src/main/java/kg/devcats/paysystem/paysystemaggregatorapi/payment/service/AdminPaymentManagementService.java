package kg.devcats.paysystem.paysystemaggregatorapi.payment.service;

import kg.devcats.paysystem.paysystemcore.payload.response.PaymentFinalizeResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.mapper.PaymentMapper;
import kg.devcats.paysystem.paysystemcore.exception.EntityNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AdminPaymentManagementService implements PaymentManagementService {

    private final PaymentRepository paymentRepository;
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;
    private final PaymentMapper paymentMapper;

    public AdminPaymentManagementService(PaymentRepository paymentRepository, SystemLogService systemLogService, LoggingContextProvider loggingContextProvider, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.systemLogService = systemLogService;
        this.loggingContextProvider = loggingContextProvider;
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

        String actor = loggingContextProvider.resolveActor();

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

            systemLogService.save(SystemLogEntity.builder()
                .operation(AdminAuditOperation.ADMIN_PAYMENT_FINALIZE.name())
                .message("Payment already finalized, skipping FAILED")
                .actor(actor)
                .paymentId(paymentId)
                .build());

            return new PaymentFinalizeResponse(
                paymentId, PaymentStatus.FAILED, false,
                "Payment was already finalized, nothing changed"
            );
        }

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_PAYMENT_FINALIZE.name())
            .message("Payment successfully finalized as FAILED")
            .actor(actor)
            .paymentId(paymentId)
            .build());

        return new PaymentFinalizeResponse(
            paymentId, PaymentStatus.FAILED, true,
            "Payment successfully finalized as FAILED"
        );
    }
}