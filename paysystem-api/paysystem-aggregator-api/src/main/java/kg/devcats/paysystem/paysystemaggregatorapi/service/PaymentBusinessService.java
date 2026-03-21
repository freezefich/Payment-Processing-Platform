package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemcore.exception.account.AccountNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.client.ClientNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InsufficientBalanceException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InvalidPaymentStatusException;
import kg.devcats.paysystem.paysystemcore.exception.payment.PaymentNotFoundException;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Account;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceEntityRepository;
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
            .orElseThrow(() -> new InvalidPaymentStatusException("Payment is not IN_PROGRESS: " + paymentId));


        Long clientId = payment.getClient().getId();
        Long serviceId = payment.getService().getId();
        String requisite = payment.getRequisite();
        BigDecimal amount = payment.getAmount();

        Client client = clientRepository.findActiveClientWithLock(clientId)
            .orElseThrow(() -> new ClientNotFoundException("Client is not found"));

        ServiceEntity service = serviceEntityRepository.findActiveService(serviceId)
            .orElseThrow(() -> new ClientNotFoundException("Service is not found"));

        Account account = accountRepository
            .findActiveAccountByServiceAndRequisiteWithLock(service.getId(), requisite)
            .orElseThrow(() -> new ClientNotFoundException("Account is not found"));

        BigDecimal balance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
        if (balance.compareTo(amount) < 0) throw new InsufficientBalanceException("Insufficient balance");

        client.setBalance(balance.subtract(amount));

        BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        account.setBalance(accountBalance.add(amount));
        clientRepository.save(client);
        accountRepository.save(account);

        return payment;
    }

    @Transactional
    public Payment refundMoney(Long paymentId) {
        Payment payment = paymentRepository.findActiveByIdWithLock(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        Long clientId = payment.getClient().getId();
        Client client = clientRepository.findByIdWithLock(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Client not found: " + clientId));

        ServiceEntity service = payment.getService();
        String requisite = payment.getRequisite();

        Account account = accountRepository
                .findActiveAccountByServiceAndRequisiteWithLock(service.getId(), requisite)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));

        BigDecimal amount = payment.getAmount();

        BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        if (accountBalance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Account has insufficient funds for refund");
        }

        BigDecimal clientBalance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;

        client.setBalance(clientBalance.add(amount));
        account.setBalance(accountBalance.subtract(amount));

        clientRepository.save(client);
        accountRepository.save(account);

        return payment;
    }
}
