package kg.devcats.paysystem.paysystemaggregatorapi.service;


import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class StuckRefundScheduler {

    private static final Logger log = LoggerFactory.getLogger(StuckRefundScheduler.class);
    private static final int STUCK_THRESHOLD_MINUTES = 4;

    private final PaymentRepository paymentRepository;

    public StuckRefundScheduler(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.refund-timeout.interval-ms:300000}")
    @Transactional
    public void cancelStuckRefunds() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(STUCK_THRESHOLD_MINUTES);
        int cancelled = paymentRepository.cancelStuckRefundInProgressNative(threshold);
        if (cancelled > 0) {
            log.info("Cancelled {} stuck REFUND_IN_PROGRESS payments (created_at < {})", cancelled, threshold);
        }
    }
}
