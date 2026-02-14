package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.persistence.entity.*;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentBusinessService {

    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public Payment doBusiness(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndStatus(paymentId, PaymentStatus.IN_PROGRESS)
                .orElseThrow(() -> new BadRequestException("Payment is not IN_PROGRESS: " + paymentId));

        Long clientId = payment.getClient().getId();
        Client client = clientRepository.findByIdWithLock(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found: " + clientId));

        ServiceEntity service = payment.getService();
        BigDecimal amount = payment.getAmount();
        String requisite = payment.getRequisite();

        if (client.getRemovedAt() != null) throw new EntityNotFoundException("Client: " + client.getId());
        if (client.isBlocked()) throw new BadRequestException("Client is blocked");
        if (service.getRemovedAt() != null) throw new EntityNotFoundException("Service: " + service.getId());
        if (!service.isEnabled()) throw new BadRequestException("Service is disabled");

        Account account = accountRepository.findByServiceAndRequisiteWithLock(service.getId(), requisite)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));

        if (!account.isEnabled()) throw new BadRequestException("Account is disabled");

        BigDecimal clientBalance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
        if (clientBalance.compareTo(amount) < 0) throw new BadRequestException("Insufficient balance");

        client.setBalance(clientBalance.subtract(amount));
        clientRepository.save(client);

        BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        account.setBalance(accountBalance.add(amount));
        accountRepository.save(account);

        return payment;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markInProgress(Long paymentId) {
        int updated = paymentRepository.updateStatusIfCurrent(paymentId, PaymentStatus.CREATED, PaymentStatus.IN_PROGRESS);
        if (updated == 0) {
            PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
            throw new BadRequestException("Payment cannot be processed. Status: " + cur);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markSuccess(Long paymentId) {
        paymentRepository.updateFinalStatus(paymentId, PaymentStatus.SUCCESS, LocalDateTime.now());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(Long paymentId) {
        paymentRepository.updateFinalStatus(paymentId, PaymentStatus.FAILED, LocalDateTime.now());
    }


    private void validatePaymentContext(Client client, ServiceEntity service) {
        if (client.getRemovedAt() != null) {
            throw new EntityNotFoundException("Client: " + client.getId());
        }
        if (client.isBlocked()) {
            throw new BadRequestException("Client is blocked");
        }
        if (service.getRemovedAt() != null) {
            throw new EntityNotFoundException("Service: " + service.getId());
        }
        if (!service.isEnabled()) {
            throw new BadRequestException("Service is disabled");
        }
    }

    @Transactional
    public void checkUnfinishedPayment(Payment payment) {
        if (payment.getStatus() != PaymentStatus.IN_PROGRESS) {
            return;
        }
        Client client = clientRepository.findById(payment.getClient().getId()).orElse(null);
        ServiceEntity service = payment.getService();
        if (client == null || service == null) {
            markPaymentFailed(payment);
            return;
        }
        try {
            validatePaymentContext(client, service);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFinalizedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            log.info("Payment {} has stuck: IN_PROGRESS -> FAILED", payment.getId());
        } catch (BadRequestException | EntityNotFoundException e) {
            log.warn("Payment {} invalid, marking failed: {}", payment.getId(), e.getMessage());
            markPaymentFailed(payment);
        }
    }

    private void markPaymentFailed(Payment payment) {
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFinalizedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }
}