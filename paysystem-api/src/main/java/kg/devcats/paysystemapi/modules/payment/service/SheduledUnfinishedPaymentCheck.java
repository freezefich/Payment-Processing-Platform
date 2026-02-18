package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SheduledUnfinishedPaymentCheck {

    private static final Logger log = LoggerFactory.getLogger(SheduledUnfinishedPaymentCheck.class);

    private final PaymentRepository paymentRepository;
    private final PaymentBusinessService paymentBusinessService;

    public SheduledUnfinishedPaymentCheck(PaymentRepository paymentRepository,
                                          PaymentBusinessService paymentBusinessService) {
        this.paymentRepository = paymentRepository;
        this.paymentBusinessService = paymentBusinessService;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.unfinished-payment.interval-ms:300000}")
    public void checkUnfinishedPayments() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.minusHours(1);
        LocalDateTime to = now.minusMinutes(4);
        List<Payment> inProgress = paymentRepository
                .findAllByStatusAndCreatedAtBetween(
                        PaymentStatus.CREATED,
                        from,
                        to
                );

        if (inProgress.isEmpty()) {
            return;
        }

        log.info("Checking {} payment(s) in CREATED", inProgress.size());

        for (Payment payment : inProgress) {
            try {
                paymentBusinessService.checkUnfinishedPayment(payment);
            } catch (Exception e) {
                log.error("Error checking unfinished payment {}", payment.getId(), e);
            }
        }
    }
}
