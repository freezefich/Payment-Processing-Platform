package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Component
public class ScheduledUnfinishedPaymentCheck {

    private static final Logger log = LoggerFactory.getLogger(ScheduledUnfinishedPaymentCheck.class);

    private final PaymentRepository paymentRepository;
    private final TelegramAlertService telegramAlertService;
    private static final int STUCK_MINUTES = 1;
    private static final Set<PaymentStatus> STUCK_STATUSES =
            EnumSet.of(PaymentStatus.IN_PROGRESS, PaymentStatus.REFUND_IN_PROGRESS);

    public ScheduledUnfinishedPaymentCheck(PaymentRepository paymentRepository, TelegramAlertService telegramAlertService) {
        this.paymentRepository = paymentRepository;
        this.telegramAlertService = telegramAlertService;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.unfinished-payment.interval-ms:300000}")
    @Transactional
    public void checkUnfinishedPayments() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.minusMinutes(4);

        int updated = paymentRepository.expireStuckCreatedNative(now, threshold);

        if (updated > 0) {
            log.info("Expired {} stuck CREATED payments (created_at < {})", updated, threshold);
        }
    }

    @Scheduled(fixedDelayString = "${payments.stuck-check.delay-ms:30000}")
    @Transactional(readOnly = true)
    public void notifyStuckPayments() {

        LocalDateTime deadline = LocalDateTime.now().minusMinutes(STUCK_MINUTES);

        List<Payment> stuck = paymentRepository.findStuck(STUCK_STATUSES, deadline);
        if (stuck.isEmpty()) return;

        telegramAlertService.send(buildMessage(stuck)).subscribe();
    }

    @Scheduled(fixedDelayString = "${app.scheduler.refund-timeout.interval-ms:300000}")
    @Transactional
    public void cancelStuckRefunds() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threshold = now.minusMinutes(4);

        int cancelled = paymentRepository.cancelStuckRefundInProgressNative(threshold);

        if (cancelled > 0) {
            log.info("Cancelled {} stuck REFUND_IN_PROGRESS payments (created_at < {})", cancelled, threshold);
        }
    }



    private String buildMessage(List<Payment> stuck) {
        StringBuilder sb = new StringBuilder();
        sb.append("🚨 Stuck payments\n");
        sb.append("count: ").append(stuck.size()).append("\n\n");

        int limit = Math.min(stuck.size(), 30);
        for (int i = 0; i < limit; i++) {
            Payment p = stuck.get(i);
            sb.append("#").append(p.getId())
                    .append(" status=").append(p.getStatus())
                    .append(" amount=").append(p.getAmount())
                    .append(" createdAt=").append(p.getCreatedAt())
                    .append("\n");
        }
        return sb.toString();
    }
}