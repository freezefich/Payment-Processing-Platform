package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.persistence.entity.Account;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import kg.devcats.paysystemapi.persistence.repository.ServiceEntityRepository;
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
    private final ServiceEntityRepository serviceEntityRepository;
    private final PaymentCommandService paymentCommandService;

    @Transactional
    public Payment doBusiness(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndStatus(paymentId, PaymentStatus.IN_PROGRESS)
            .orElseThrow(() -> new BadRequestException("Payment is not IN_PROGRESS: " + paymentId));


        Long clientId = payment.getClient().getId();
        Long serviceId = payment.getService().getId();
        String requisite = payment.getRequisite();
        BigDecimal amount = payment.getAmount();

        Client client = clientRepository.findActiveClientWithLock(clientId)
            .orElseThrow(() -> new BadRequestException("Client is not found"));

        ServiceEntity service = serviceEntityRepository.findActiveService(serviceId)
            .orElseThrow(() -> new BadRequestException("Service is not found"));

        Account account = accountRepository
            .findActiveAccountByServiceAndRequisiteWithLock(service.getId(), requisite)
            .orElseThrow(() -> new BadRequestException("Account is not found"));

        BigDecimal balance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(amount) < 0) throw new BadRequestException("Insufficient balance");

        client.setBalance(balance.subtract(amount));

        BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        account.setBalance(accountBalance.add(amount));
        clientRepository.save(client);
        accountRepository.save(account);

        return payment;
    }

    @Transactional
    public Payment refundMoney(Long paymentId) {
        Payment payment = paymentRepository.findByIdWithLock(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.REFUND_IN_PROGRESS) {
            throw new BadRequestException("Payment is not REFUND_IN_PROGRESS: " + paymentId);
        }

        Long clientId = payment.getClient().getId();
        Client client = clientRepository.findByIdWithLock(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found: " + clientId));

        ServiceEntity service = payment.getService();
        String requisite = payment.getRequisite();

        Account account = accountRepository
                .findActiveAccountByServiceAndRequisiteWithLock(service.getId(), requisite)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));

        BigDecimal amount = payment.getAmount();

        BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        if (accountBalance.compareTo(amount) < 0) {
            throw new BadRequestException("Account has insufficient funds for refund");
        }

        BigDecimal clientBalance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;

        // обратная операция
        client.setBalance(clientBalance.add(amount));
        account.setBalance(accountBalance.subtract(amount));

        clientRepository.save(client);
        accountRepository.save(account);

        return payment;
    }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefundInProgress(Long paymentId) {
        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.SUCCESS,
                PaymentStatus.REFUND_IN_PROGRESS
        );

        if (updated == 0) {
            PaymentStatus cur = paymentRepository.findStatusById(paymentId)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
            throw new BadRequestException("Refund not allowed. Status: " + cur);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefunded(Long paymentId) {
        paymentRepository.updateFinalStatus(
                paymentId,
                PaymentStatus.REFUNDED,
                LocalDateTime.now()
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markRefundFailed(Long paymentId) {
        paymentRepository.updateFinalStatus(
                paymentId,
                PaymentStatus.REFUND_FAILED,
                LocalDateTime.now()
        );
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

    @Transactional
    public void checkUnfinishedPayment(Payment payment) {
        if (payment.getStatus() != PaymentStatus.IN_PROGRESS) return;

        Long paymentId = payment.getId();
        Long clientId = payment.getClient().getId();
        Long serviceId = payment.getService().getId();

        Client client = clientRepository.findById(clientId).orElse(null);
        ServiceEntity service = serviceEntityRepository.findById(serviceId).orElse(null);

        if (client == null || service == null) {
            paymentCommandService.markFailed(paymentId);
            log.info("Payment {} stuck: IN_PROGRESS -> FAILED (missing context)", paymentId);
            return;
        }

        try {
            validatePaymentContext(client, service);
            paymentCommandService.markFailed(paymentId);
            log.info("Payment {} stuck: IN_PROGRESS -> FAILED", paymentId);
        } catch (BadRequestException | EntityNotFoundException e) {
            paymentCommandService.markFailed(paymentId);
            log.warn("Payment {} invalid, marking failed: {}", paymentId, e.getMessage());
        }
    }

    private void validatePaymentContext(Client client, ServiceEntity service) {
        if (client.getRemovedAt() != null) throw new EntityNotFoundException("Client: " + client.getId());
        if (client.isBlocked()) throw new BadRequestException("Client is blocked");
        if (service.getRemovedAt() != null) throw new EntityNotFoundException("Service: " + service.getId());
        if (!service.isEnabled()) throw new BadRequestException("Service is disabled");
    }
}
