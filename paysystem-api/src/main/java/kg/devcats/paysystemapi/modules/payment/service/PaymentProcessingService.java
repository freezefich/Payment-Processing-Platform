package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.modules.payment.mapper.PaymentMapper;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import kg.devcats.paysystemapi.persistence.repository.ServiceEntityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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
    private final SystemLogService systemLogService;
    private final PaymentBusinessService paymentBusinessService;
    private final PaymentCommandService paymentCommandService;
    private final PaymentAsyncProcessor paymentAsyncProcessor;

    public PaymentProcessingService(PaymentRepository paymentRepository,
                                    ClientRepository clientRepository,
                                    ServiceEntityRepository serviceEntityRepository,
                                    AccountRepository accountRepository,
                                    PaymentMapper paymentMapper,
                                    SystemLogService systemLogService,
                                    PaymentBusinessService paymentBusinessService, PaymentCommandService paymentCommandService, PaymentAsyncProcessor paymentAsyncProcessor) {
        this.paymentRepository = paymentRepository;
        this.clientRepository = clientRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.accountRepository = accountRepository;
        this.paymentMapper = paymentMapper;
        this.systemLogService = systemLogService;
        this.paymentBusinessService = paymentBusinessService;
        this.paymentCommandService = paymentCommandService;
        this.paymentAsyncProcessor = paymentAsyncProcessor;
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse createPayment(PaymentRequest payment) {
        Long clientId = extractClientIdFromSecurityContext();
        Client client = clientRepository
                .findByIdAndRemovedAtIsNullAndIsBlockedFalse(clientId)
                .orElseThrow(() -> new BadRequestException("Client is not found or blocked"));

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
    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public PaymentResponse processPayment(Long paymentId) {
        log.info("Processing payment {}", paymentId);

        paymentCommandService.markInProgress(paymentId);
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

            paymentCommandService.markSuccess(paymentId);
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
            paymentCommandService.markFailed(paymentId);

            log.error("Payment {} failed: {}", paymentId, e.getMessage());
            systemLogService.error("TWO-STEP PAYMENT_PROCESS", "Payment " + paymentId + " failed: " + e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            paymentCommandService.markFailed(paymentId);

            log.error("Payment {} system error", paymentId, e);
            systemLogService.error("TWO-STEP PAYMENT_PROCESS", "Payment " + paymentId + " system error", e);

            throw new BadRequestException("Payment processing failed");
        }
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse executePayment(PaymentRequest request) {
        Long clientId = extractClientIdFromSecurityContext();
        Client client = clientRepository
                .findByIdAndRemovedAtIsNullAndIsBlockedFalse(clientId)
                .orElseThrow(() -> new BadRequestException("Client is not found or blocked"));

        ServiceEntity service = serviceEntityRepository
            .findByIdAndRemovedAtIsNullAndEnabledTrue(request.serviceId())
            .orElseThrow(() -> new BadRequestException("Service is not found"));

        accountRepository
            .findByService_IdAndRequisiteAndRemovedAtIsNullAndEnabledTrue(
                service.getId(),
                request.requisite()
            )
            .orElseThrow(() -> new BadRequestException("Account is not found"));

        if (request.amount() == null || request.amount().signum() <= 0) {
            throw new BadRequestException("Amount must be positive");
        }

        BigDecimal balance = client.getBalance() != null
            ? client.getBalance()
            : BigDecimal.ZERO;

        if (balance.compareTo(request.amount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        Payment payment = paymentMapper
            .mapToPayment(request, client, service, PaymentStatus.IN_PROGRESS);

        payment = paymentRepository.save(payment);

        systemLogService.info(
            "PAYMENT_PROCESS",
            "ONE-STEP Processing payment",
            payment.getClient().getId(),
            payment.getService().getId(),
            payment.getId(),
            payment.getRequisite()
        );

        Long paymentId = payment.getId();

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    paymentAsyncProcessor.processPaymentAsync(paymentId);
                }
            }
        );

        return paymentMapper.mapToPaymentResponse(payment);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public PaymentStatusResponse refundPayment(Long paymentId) {

        paymentCommandService.markRefundInProgress(paymentId);

        systemLogService.warn(
                "PAYMENT_REFUND",
                "Refund requested"
        );

        try {
            Payment payment = paymentBusinessService.refundMoney(paymentId);

            paymentCommandService.markRefunded(paymentId);

            systemLogService.info(
                    "PAYMENT_REFUND",
                    "Refund SUCCESS",
                    payment.getClient().getId(),
                    payment.getService().getId(),
                    payment.getId(),
                    payment.getRequisite()
            );

            return new PaymentStatusResponse(paymentId, PaymentStatus.REFUNDED);

        } catch (Exception e) {
            paymentCommandService.markRefundFailed(paymentId);

            systemLogService.error(
                    "PAYMENT_REFUND",
                    "Refund FAILED" + ", error=" + e.getMessage(),
                    e
            );

            throw e;
        }
    }


    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'INCIDENT_MANAGER')")
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));

        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }

    private Long extractClientIdFromSecurityContext() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Not authenticated");
        }

        String username = authentication.getName();

        return clientRepository
                .findByUsernameAndRemovedAtIsNullAndIsBlockedFalse(username)
                .orElseThrow(() -> new BadRequestException("Client not found or blocked: " + username))
                .getId();
    }

}
