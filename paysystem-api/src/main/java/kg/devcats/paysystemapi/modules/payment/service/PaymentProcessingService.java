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
import org.springframework.security.access.prepost.PreAuthorize;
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
    private final PaymentBusinessService paymentBusinessService;

    public PaymentProcessingService(PaymentRepository paymentRepository,
                                    ClientRepository clientRepository,
                                    ServiceEntityRepository serviceEntityRepository,
                                    AccountRepository accountRepository,
                                    PaymentMapper paymentMapper,
                                    SystemLogService systemLogService,
                                    PaymentCommandService paymentCommandService,
                                    PaymentBusinessService paymentBusinessService) {
        this.paymentRepository = paymentRepository;
        this.clientRepository = clientRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.accountRepository = accountRepository;
        this.paymentMapper = paymentMapper;
        this.paymentCommandService = paymentCommandService;
        this.systemLogService = systemLogService;
        this.paymentBusinessService = paymentBusinessService;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse createPayment(PaymentRequest payment) {
        Client client = clientRepository.findById(payment.clientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        ServiceEntity serviceEntity = serviceEntityRepository.findById(payment.serviceId())
                .orElseThrow(() -> new EntityNotFoundException("Service not found"));

        Payment paymentEntity = paymentMapper.mapToPayment(payment, client, serviceEntity, PaymentStatus.CREATED);
        Payment saved = paymentRepository.save(paymentEntity);
        systemLogService.info(
                "PAYMENT_CREATE",
                "TWO-STEP Payment created",
                client.getId(),
                serviceEntity.getId(),
                saved.getId(),
                saved.getRequisite()
        );
        return paymentMapper.mapToPaymentResponse(saved);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public PaymentResponse processPayment(Long paymentId) {
        log.info("Processing payment {}", paymentId);

        paymentBusinessService.markInProgress(paymentId);
        systemLogService.info(
                "PAYMENT_PROCESS",
                "TWO-STEP Processing payment",
                null,
                null,
                paymentId,
                null
        );
        try {
            Payment payment = paymentBusinessService.doBusiness(paymentId);

            paymentBusinessService.markSuccess(paymentId);
            payment.setStatus(PaymentStatus.SUCCESS);
            systemLogService.info(
                    "PAYMENT_PROCESS",
                    "TWO-STEP Payment " + paymentId + " completed successfully",
                    payment.getClient().getId(),
                    payment.getService().getId(),
                    payment.getId(),
                    payment.getRequisite()
            );
            payment.setFinalizedAt(LocalDateTime.now());
            return paymentMapper.mapToPaymentResponse(payment);

        } catch (BadRequestException | EntityNotFoundException e) {
            paymentBusinessService.markFailed(paymentId);

            log.error("Payment {} failed: {}", paymentId, e.getMessage());
            systemLogService.error("TWO-STEP PAYMENT_PROCESS", "Payment " + paymentId + " failed: " + e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            paymentBusinessService.markFailed(paymentId);

            log.error("Payment {} system error", paymentId, e);
            systemLogService.error("TWO-STEP PAYMENT_PROCESS", "Payment " + paymentId + " system error", e);

            throw new BadRequestException("Payment processing failed");
        }
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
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
        systemLogService.info(
                "PAYMENT_PROCESS",
                "ONE-STEP Processing payment",
                payment.getClient().getId(),
                payment.getService().getId(),
                payment.getId(),
                payment.getRequisite()
        );

        Long paymentId = payment.getId();

        try {
            client.setBalance(balance.subtract(amount));

            BigDecimal accountBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
            account.setBalance(accountBalance.add(amount));

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setFinalizedAt(LocalDateTime.now());

            Payment savedPayment = paymentRepository.save(payment);
            systemLogService.info(
                    "PAYMENT_PROCESS",
                    "ONE-STEP Processing payment SUCCESS",
                    payment.getClient().getId(),
                    payment.getService().getId(),
                    payment.getId(),
                    payment.getRequisite()
            );
            return new PaymentStatusResponse(savedPayment.getId(), savedPayment.getStatus());

        } catch (Exception e) {
            paymentCommandService.saveFailedPayment(paymentId);
            log.error("Payment {} failed: {}", paymentId, e.getMessage());
            throw new BadRequestException("Payment processing failed");
        }
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INCIDENT_MANAGER')")
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));

        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }
}
