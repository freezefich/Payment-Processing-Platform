package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.logging.PaymentAuditOperation;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class PaymentRetryScheduler {

    @Value("${payments.retry.max-attempts:5}")
    private int maxRetries;

    @Value("${payments.retry.interval-minutes:2}")
    private int retryIntervalMinutes;

    private final PaymentRepository paymentRepository;
    private final PaymentAsyncProcessor paymentAsyncProcessor;
    private final PaymentCommandService paymentCommandService;
    private final SystemLogService systemLogService;

    public PaymentRetryScheduler(PaymentRepository paymentRepository,
                                 PaymentAsyncProcessor paymentAsyncProcessor,
                                 PaymentCommandService paymentCommandService,
                                 SystemLogService systemLogService) {
        this.paymentRepository = paymentRepository;
        this.paymentAsyncProcessor = paymentAsyncProcessor;
        this.paymentCommandService = paymentCommandService;
        this.systemLogService = systemLogService;
    }

    @Scheduled(fixedDelayString = "${payments.retry.scheduler-ms:120000}")
    @Transactional
    public void retryStuckPayments() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime retryBefore = now.minusMinutes(retryIntervalMinutes);

        List<Payment> candidates = paymentRepository.findEligibleForRetry(
                maxRetries,
                retryBefore,
                retryBefore
        );

        if (candidates.isEmpty()) {
            return;
        }

        log.info("[Retry] Found {} IN_PROGRESS payment(s) eligible for retry", candidates.size());

        for (Payment payment : candidates) {
            Long paymentId = payment.getId();
            int nextAttempt = payment.getRetryCount() + 1;

            if (nextAttempt > maxRetries) {
                failExhausted(paymentId, payment.getRetryCount());
                continue;
            }

            paymentRepository.incrementRetryCount(paymentId, now);

            log.info("[Retry] Retrying payment id={}, attempt={}/{}", paymentId, nextAttempt, maxRetries);

            systemLogService.info(
                    PaymentAuditOperation.PAYMENT_PROCESS.name(),
                    String.format("Retry attempt %d/%d for stuck IN_PROGRESS payment", nextAttempt, maxRetries),
                    payment.getClient() != null ? payment.getClient().getId() : null,
                    payment.getService() != null ? payment.getService().getId() : null,
                    paymentId,
                    payment.getRequisite()
            );

            paymentAsyncProcessor.processPaymentAsync(paymentId,
                    payment.getClient().getId(),
                    payment.getService().getId(),
                    payment.getRequisite());
        }
    }

    private void failExhausted(Long paymentId, int attempts) {
        log.warn("[Retry] Payment id={} exhausted all {} retry attempts → marking FAILED",
                paymentId, attempts);

        systemLogService.warn(
                PaymentAuditOperation.PAYMENT_PROCESS.name(),
                String.format("Payment %d exhausted all %d retry attempts, marking FAILED",
                        paymentId, attempts)
        );

        paymentCommandService.markFailed(paymentId);
    }
}
