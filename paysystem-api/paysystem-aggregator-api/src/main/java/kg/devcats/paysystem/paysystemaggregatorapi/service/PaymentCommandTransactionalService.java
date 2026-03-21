package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.exception.payment.PaymentNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.payment.PaymentProcessingException;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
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

        PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.CREATED,
                PaymentStatus.IN_PROGRESS
        );

        if (updated == 0) {
            throw new PaymentProcessingException(
                    "Payment cannot be processed. Status: " + cur
            );
        }

        logStatusChanged(paymentId, cur, PaymentStatus.IN_PROGRESS);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markSuccess(Long paymentId) {

        PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        int updated = paymentRepository.updateFinalStatus(
                paymentId,
                PaymentStatus.SUCCESS,
                LocalDateTime.now()
        );

        if (updated > 0) {
            logStatusChanged(paymentId, cur, PaymentStatus.SUCCESS);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(Long paymentId) {

        PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        int updated = paymentRepository.updateFinalStatus(
                paymentId,
                PaymentStatus.FAILED,
                LocalDateTime.now()
        );

        if (updated > 0) {
            logStatusChanged(paymentId, cur, PaymentStatus.FAILED);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefundInProgress(Long paymentId) {

        PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.SUCCESS,
                PaymentStatus.REFUND_IN_PROGRESS
        );

        if (updated == 0) {
            throw new PaymentProcessingException("Cannot start refund. Status: " + cur);
        }

        logStatusChanged(paymentId, cur, PaymentStatus.REFUND_IN_PROGRESS);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefunded(Long paymentId) {
        PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.REFUND_IN_PROGRESS,
                PaymentStatus.REFUNDED
        );

        if (updated > 0) {
            logStatusChanged(paymentId, cur, PaymentStatus.REFUNDED);
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefundFailed(Long paymentId) {
        PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.REFUND_IN_PROGRESS,
                PaymentStatus.SUCCESS
        );

        if (updated > 0) {
            logStatusChanged(paymentId, cur, PaymentStatus.SUCCESS);
        }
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

    private void logStatusChanged(Long paymentId, PaymentStatus from, PaymentStatus to) {
        systemLogService.info(
                "PAYMENT_STATUS_CHANGED",
                from.name() + " -> " + to.name(),
                null,
                null,
                paymentId,
                null
        );
    }
}