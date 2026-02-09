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
    private final PaymentProcessingService paymentProcessingService;

    public SheduledUnfinishedPaymentCheck(PaymentRepository paymentRepository,
                                          PaymentProcessingService paymentProcessingService) {
        this.paymentRepository = paymentRepository;
        this.paymentProcessingService = paymentProcessingService;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.unfinished-payment.interval-ms:300000}")
    public void checkUnfinishedPayments() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(4);
        List<Payment> inProgress = paymentRepository.findAllByStatusAndCreatedAtBefore(
                PaymentStatus.IN_PROGRESS,
                threshold);
        if (inProgress.isEmpty()) {
            return;
        }
        log.info("Checking {} payment(s) in IN_PROGRESS", inProgress.size());
        for (Payment payment : inProgress) {
            try {
                paymentProcessingService.checkUnfinishedPayment(payment);
            } catch (Exception e) {
                log.error("Error checking unfinished payment {}", payment.getId(), e);
            }
        }
    }
}
