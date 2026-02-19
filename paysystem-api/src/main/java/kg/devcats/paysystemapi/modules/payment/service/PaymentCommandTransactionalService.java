package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentCommandTransactionalService implements PaymentCommandService {

    private final PaymentRepository paymentRepository;
    private final SystemLogService systemLogService;

    public PaymentCommandTransactionalService(PaymentRepository paymentRepository, SystemLogService systemLogService) {
        this.paymentRepository = paymentRepository;
        this.systemLogService = systemLogService;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markInProgress(Long paymentId) {
        int updated = paymentRepository.updateStatusIfCurrent(
            paymentId,
            PaymentStatus.CREATED,
            PaymentStatus.IN_PROGRESS
        );
        if (updated == 0) {
            PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
            throw new BadRequestException(
                "Payment cannot be processed. Status: " + cur
            );
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markSuccess(Long paymentId) {
        int updated = paymentRepository.updateFinalStatus(
            paymentId,
            PaymentStatus.SUCCESS,
            LocalDateTime.now()
        );
        if (updated == 0) {
            systemLogService.warn(
                "PAYMENT_FINALIZE",
                "Payment " + paymentId + " already finalized, skipping SUCCESS"
            );
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(Long paymentId) {
        int updated = paymentRepository.updateFinalStatus(
            paymentId,
            PaymentStatus.FAILED,
            LocalDateTime.now()
        );
        if (updated == 0) {
            systemLogService.warn(
                "PAYMENT_FINALIZE",
                "Payment " + paymentId + " already finalized, skipping FAILED"
            );
        }
    }
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefundInProgress(Long paymentId) {
        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.SUCCESS,
                PaymentStatus.REFUND_IN_PROGRESS
        );

        if (updated == 0) {
            PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
            throw new BadRequestException("Refund not allowed. Status: " + cur);
        }
    }
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefunded(Long paymentId) {
        paymentRepository.updateStatusIfCurrent(
            paymentId,
            PaymentStatus.REFUND_IN_PROGRESS,
            PaymentStatus.REFUNDED
        );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefundFailed(Long paymentId) {
        paymentRepository.updateStatusIfCurrent(
            paymentId,
            PaymentStatus.REFUND_IN_PROGRESS,
            PaymentStatus.REFUNDED
        );
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markExpired(Long paymentId) {
        int updated = paymentRepository.updateFinalStatus(
                paymentId,
                PaymentStatus.EXPIRED,
                LocalDateTime.now()
        );
        if (updated == 0) {
            systemLogService.warn(
                    "PAYMENT_FINALIZE",
                    "Payment " + paymentId + " already finalized, skipping EXPIRED"
            );
        }
    }


}
