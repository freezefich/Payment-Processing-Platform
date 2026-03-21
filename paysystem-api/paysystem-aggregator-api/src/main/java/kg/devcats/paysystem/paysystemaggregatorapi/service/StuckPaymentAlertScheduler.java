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
public class StuckPaymentAlertScheduler {
    private static final Logger log = LoggerFactory.getLogger(StuckPaymentAlertScheduler.class);
    private static final int STUCK_NOTIFY_MINUTES = 1;
    private static final int ALERT_PAYMENT_LIMIT = 30;

    private static final Set<PaymentStatus> STUCK_STATUSES =
            EnumSet.of(PaymentStatus.IN_PROGRESS, PaymentStatus.REFUND_IN_PROGRESS);

    private final PaymentRepository paymentRepository;
    private final TelegramAlertService telegramAlertService;

    public StuckPaymentAlertScheduler(PaymentRepository paymentRepository,
                                      TelegramAlertService telegramAlertService) {
        this.paymentRepository = paymentRepository;
        this.telegramAlertService = telegramAlertService;
    }

    @Scheduled(fixedDelayString = "${payments.stuck-check.delay-ms:30000}")
    @Transactional(readOnly = true)
    public void notifyStuckPayments() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(STUCK_NOTIFY_MINUTES);
        List<Payment> stuck = paymentRepository.findStuck(STUCK_STATUSES, deadline);
        if (stuck.isEmpty()) return;

        telegramAlertService.send(buildAlertMessage(stuck))
                .doOnError(e -> log.error("Failed to send stuck payments alert to Telegram", e))
                .subscribe();
    }

    private String buildAlertMessage(List<Payment> stuck) {
        StringBuilder sb = new StringBuilder();
        sb.append("🚨 Stuck payments\n");
        sb.append("count: ").append(stuck.size()).append("\n\n");

        stuck.stream()
                .limit(ALERT_PAYMENT_LIMIT)
                .forEach(p -> sb
                        .append("#").append(p.getId())
                        .append(" status=").append(p.getStatus())
                        .append(" amount=").append(p.getAmount())
                        .append(" createdAt=").append(p.getCreatedAt())
                        .append("\n"));

        return sb.toString();
    }
}
