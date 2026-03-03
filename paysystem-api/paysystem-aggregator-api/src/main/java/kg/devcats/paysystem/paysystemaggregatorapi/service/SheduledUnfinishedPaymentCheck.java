package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class SheduledUnfinishedPaymentCheck {

    private static final Logger log = LoggerFactory.getLogger(SheduledUnfinishedPaymentCheck.class);

    private final PaymentRepository paymentRepository;

    public SheduledUnfinishedPaymentCheck(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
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
}