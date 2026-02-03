package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.entity.Account;
import kg.devcats.paysystemapi.entity.Client;
import kg.devcats.paysystemapi.entity.Payment;
import kg.devcats.paysystemapi.entity.PaymentStatus;
import kg.devcats.paysystemapi.entity.ServiceEntity;
import kg.devcats.paysystemapi.exception.BadRequestException;
import kg.devcats.paysystemapi.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.mapper.PaymentMapper;
import kg.devcats.paysystemapi.repository.AccountRepository;
import kg.devcats.paysystemapi.repository.ClientRepository;
import kg.devcats.paysystemapi.repository.PaymentRepository;
import kg.devcats.paysystemapi.repository.ServiceEntityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;
    private final ServiceEntityRepository serviceEntityRepository;
    private final AccountRepository accountRepository;
    private final PaymentMapper paymentMapper;
    private final SystemLogService systemLogService;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              ClientRepository clientRepository,
                              ServiceEntityRepository serviceEntityRepository,
                              AccountRepository accountRepository,
                              PaymentMapper paymentMapper,
                              SystemLogService systemLogService) {
        this.paymentRepository = paymentRepository;
        this.clientRepository = clientRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.accountRepository = accountRepository;
        this.paymentMapper = paymentMapper;
        this.systemLogService = systemLogService;
    }

    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest payment) {
        paymentRepository.findByIdempotencyKey(payment.idempotencyKey())
                .ifPresent(existing -> {
                    throw new BadRequestException("Payment with idempotencyKey already exists: " + payment.idempotencyKey());
                });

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

            Account account = accountRepository.findByServiceAndRequisiteWithLock(service.getId(), requisite)
                    .orElseThrow(() -> new EntityNotFoundException("Account not found"));
            if (!account.isEnabled()) {
                throw new BadRequestException("Account is disabled");
            }

            BigDecimal clientBalance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
            if (clientBalance.compareTo(amount) < 0) {
                throw new BadRequestException("Insufficient balance");
            }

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
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));
        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }
}