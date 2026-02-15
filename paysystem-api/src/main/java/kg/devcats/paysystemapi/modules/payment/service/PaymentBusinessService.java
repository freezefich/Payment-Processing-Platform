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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
