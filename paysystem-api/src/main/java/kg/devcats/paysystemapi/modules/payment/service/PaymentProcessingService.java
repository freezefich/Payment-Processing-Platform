package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.persistence.entity.Account;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.modules.payment.mapper.PaymentMapper;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import kg.devcats.paysystemapi.persistence.repository.ServiceEntityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Slf4j
public class PaymentProcessingService implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;
    private final ServiceEntityRepository serviceEntityRepository;
    private final AccountRepository accountRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentCommandService paymentCommandService;
    private final SystemLogService systemLogService;

    public PaymentProcessingService(PaymentRepository paymentRepository,
                                    ClientRepository clientRepository,
                                    ServiceEntityRepository serviceEntityRepository,
                                    AccountRepository accountRepository,
                                    PaymentMapper paymentMapper, PaymentCommandService paymentCommandService,
                                    SystemLogService systemLogService) {
        this.paymentRepository = paymentRepository;
        this.clientRepository = clientRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.accountRepository = accountRepository;
        this.paymentMapper = paymentMapper;
        this.paymentCommandService = paymentCommandService;
        this.systemLogService = systemLogService;
    }

    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest payment) {
        Client client = clientRepository.findById(payment.clientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        ServiceEntity serviceEntity = serviceEntityRepository.findById(payment.serviceId())
                .orElseThrow(() -> new EntityNotFoundException("Service not found"));

        Payment paymentEntity = paymentMapper.mapToPayment(payment, client, serviceEntity, PaymentStatus.CREATED);
        Payment saved = paymentRepository.save(paymentEntity);

        return paymentMapper.mapToPaymentResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(Long paymentId) {
        log.info("Processing payment {}", paymentId);
        systemLogService.info("PAYMENT_PROCESS", "Processing payment " + paymentId);

        Payment payment = paymentRepository.findByIdAndStatus(paymentId, PaymentStatus.CREATED)
                .orElseThrow(() -> {
                    Payment anyPayment = paymentRepository.findByIdWithLock(paymentId)
                            .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
                    log.warn("Payment cannot be processed. Current status: {}", anyPayment.getStatus());
                    return new BadRequestException("Payment cannot be processed. Status: " + anyPayment.getStatus());
                });

        payment.setStatus(PaymentStatus.IN_PROGRESS);
        payment = paymentRepository.save(payment);
        log.info("Payment {}: CREATED -> IN_PROGRESS", paymentId);

        Long clientId = payment.getClient().getId();
        Client client = clientRepository.findByIdWithLock(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found: " + clientId));

        ServiceEntity service = payment.getService();
        BigDecimal amount = payment.getAmount();
        String requisite = payment.getRequisite();

        try {
            validatePaymentContext(client, service, amount, requisite);

            Account account = accountRepository.findByServiceAndRequisiteWithLock(service.getId(), requisite)
                    .orElseThrow(() -> new EntityNotFoundException("Account not found"));

            BigDecimal clientBalance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;

            client.setBalance(clientBalance.subtract(amount));
            clientRepository.save(client);
            log.info("Debited from client {}: {}", client.getId(), amount);

            BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
            account.setBalance(accountBalance.add(amount));
            accountRepository.save(account);
            log.info("Credited to account {}: {}", account.getId(), amount);

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setFinalizedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            log.info("Payment {} completed: IN_PROGRESS -> SUCCESS", paymentId);
            systemLogService.info("PAYMENT_PROCESS", "Payment " + paymentId + " completed successfully");

        } catch (BadRequestException | EntityNotFoundException e) {
            log.error("Payment {} failed: {}", paymentId, e.getMessage());
            systemLogService.error("PAYMENT_PROCESS", "Payment " + paymentId + " failed: " + e.getMessage(), e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFinalizedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            throw e;
        } catch (Exception e) {
            log.error("Payment {} system error", paymentId);
            systemLogService.error("PAYMENT_PROCESS", "Payment " + paymentId + " system error", e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFinalizedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            throw new BadRequestException("Payment processing failed");
        }

        return paymentMapper.mapToPaymentResponse(payment);
    }

    @Override
    @Transactional
    public PaymentStatusResponse executePayment(PaymentRequest request) {
        Client client = clientRepository.findActiveClientWithLock(request.clientId())
            .orElseThrow(() -> new BadRequestException("Client is not found"));

        ServiceEntity service = serviceEntityRepository.findActiveService(request.serviceId())
            .orElseThrow(() -> new BadRequestException("Service is not found"));

        Account account = accountRepository
            .findActiveAccountByServiceAndRequisiteWithLock(service.getId(), request.requisite())
            .orElseThrow(() -> new BadRequestException("Account is not found"));

        BigDecimal amount = request.amount();
        BigDecimal balance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;

        if (balance.compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        Payment payment = paymentMapper.mapToPayment(request, client, service, PaymentStatus.IN_PROGRESS);
        payment = paymentCommandService.savePayment(payment);
        Long paymentId = payment.getId();

        try {
            client.setBalance(balance.subtract(amount));

            BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
            account.setBalance(accountBalance.add(amount));

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setFinalizedAt(LocalDateTime.now());

            Payment savedPayment = paymentRepository.save(payment);

            return new PaymentStatusResponse(savedPayment.getId(), savedPayment.getStatus());


        } catch (Exception e) {
            paymentCommandService.saveFailedPayment(paymentId);
            throw new BadRequestException("Payment processing failed");
        }
    }

    @Override
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));

        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }

    private void validatePaymentContext(Client client, ServiceEntity service, BigDecimal amount, String requisite) {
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
        Account account = accountRepository.findByService_IdAndRequisiteAndRemovedAtIsNull(service.getId(), requisite)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        if (!account.isEnabled()) {
            throw new BadRequestException("Account is disabled");
        }
        BigDecimal clientBalance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
        if (clientBalance.compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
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
            validatePaymentContext(client, service, payment.getAmount(), payment.getRequisite());
            payment.setStatus(PaymentStatus.CREATED);
            paymentRepository.save(payment);
            log.info("Payment {} requeued for retry: IN_PROGRESS -> CREATED", payment.getId());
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
