package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PaymentCommandTransactionalService implements PaymentCommandService {

    private final PaymentRepository paymentRepository;

    public PaymentCommandTransactionalService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Payment savePayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailedPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

        payment.setStatus(PaymentStatus.FAILED);
        payment.setFinalizedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }
}
