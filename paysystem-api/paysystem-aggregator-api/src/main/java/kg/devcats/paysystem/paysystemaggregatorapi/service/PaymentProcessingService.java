package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemaggregatorapi.config.ClientSecurityService;
import kg.devcats.paysystem.paysystemaggregatorapi.payload.dto.PaymentEventDto;
import kg.devcats.paysystem.paysystemcore.exception.account.AccountNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InsufficientBalanceException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InvalidAmountException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InvalidPaymentStatusException;
import kg.devcats.paysystem.paysystemcore.exception.payment.PaymentAccessDeniedException;
import kg.devcats.paysystem.paysystemcore.exception.payment.PaymentNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.payment.RefundLimitExceededException;
import kg.devcats.paysystem.paysystemcore.exception.service.ServiceNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.PaymentAuditOperation;
import kg.devcats.paysystem.paysystemcore.mapper.PaymentMapper;
import kg.devcats.paysystem.paysystemcore.metrics.PaymentMetrics;
import kg.devcats.paysystem.paysystemcore.payload.request.PaymentRequest;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceEntityRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.Map;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class PaymentProcessingService implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ServiceEntityRepository serviceEntityRepository;
    private final AccountRepository accountRepository;
    private final PaymentMapper paymentMapper;
    private final SystemLogService systemLogService;
    private final PaymentBusinessService paymentBusinessService;
    private final PaymentCommandService paymentCommandService;
    private final PaymentAsyncProcessor paymentAsyncProcessor;
    private final ClientSecurityService clientSecurityService;
    private final PaymentMetrics paymentMetrics;
    private final SimpMessagingTemplate messagingTemplate;


    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest payment, String idempotencyKey) {

        Client client = clientSecurityService.getCurrentClient();

        Payment existingPayment = paymentRepository
            .findByClientIdAndIdempotencyKeyAndRemovedAtIsNull(client.getId(), idempotencyKey)
            .orElse(null);

        if (existingPayment != null) {
            return paymentMapper.mapToPaymentResponse(existingPayment);
        }

        ServiceEntity serviceEntity = serviceEntityRepository
                .findByIdAndRemovedAtIsNullAndEnabledTrue(payment.serviceId())
                .orElseThrow(() -> new ServiceNotFoundException("Service not found or disabled"));

        accountRepository
                .findByService_IdAndRequisiteAndRemovedAtIsNullAndEnabledTrue(
                        serviceEntity.getId(),
                        payment.requisite()
                )
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found for service " + serviceEntity.getName() +
                        " and requisite " + payment.requisite()
                ));

        Payment paymentEntity = paymentMapper.mapToPayment(payment, client, serviceEntity, PaymentStatus.CREATED);
        paymentEntity.setIdempotencyKey(idempotencyKey);
        Payment saved = paymentRepository.save(paymentEntity);
        paymentMetrics.incCreated();
        systemLogService.info(
                PaymentAuditOperation.PAYMENT_CREATE.name(),
                "TWO-STEP Payment created",
                client.getId(),
                serviceEntity.getId(),
                saved.getId(),
                saved.getRequisite()
        );
        messagingTemplate.convertAndSend("/topic/payments", PaymentEventDto.created());
        return paymentMapper.mapToPaymentResponse(saved);
    }

    @Override
    public PaymentResponse processPayment(Long paymentId) {
        Client currentClient = clientSecurityService.getCurrentClient();
        Payment existingPayment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        if (!existingPayment.getClient().getId().equals(currentClient.getId())) {
            throw new PaymentAccessDeniedException("You can only process your own payments");
        }

        paymentCommandService.markInProgress(paymentId);

        paymentAsyncProcessor.processPaymentAsync(
                paymentId,
                existingPayment.getClient().getId(),
                existingPayment.getService().getId(),
                existingPayment.getRequisite()
        );
        existingPayment.setStatus(PaymentStatus.IN_PROGRESS);

        systemLogService.info(
            PaymentAuditOperation.PAYMENT_PROCESS.name(),
            "TWO-STEP Payment " + paymentId + " sent for async processing",
            currentClient.getId(),
            existingPayment.getService().getId(),
            existingPayment.getId(),
            existingPayment.getRequisite()
        );
        existingPayment.setFinalizedAt(LocalDateTime.now());

        return paymentMapper.mapToPaymentResponse(existingPayment);

    }

    @Override
    @Transactional
    public PaymentStatusResponse createAndProcessPayment(PaymentRequest request, String idempotencyKey) {
        Client client = clientSecurityService.getCurrentClient();

        Payment existingPayment = paymentRepository
            .findByClientIdAndIdempotencyKeyAndRemovedAtIsNull(client.getId(), idempotencyKey)
            .orElse(null);

        if (existingPayment != null) {
            return new PaymentStatusResponse(existingPayment.getId(), existingPayment.getStatus());
        }

        ServiceEntity service = serviceEntityRepository
            .findByIdAndRemovedAtIsNullAndEnabledTrue(request.serviceId())
            .orElseThrow(() -> new ServiceNotFoundException("Service is not found"));

        accountRepository
            .findByService_IdAndRequisiteAndRemovedAtIsNullAndEnabledTrue(
                service.getId(),
                request.requisite()
            )
            .orElseThrow(() -> new AccountNotFoundException("Account is not found"));

        if (request.amount() == null || request.amount().signum() <= 0) {
            throw new InvalidAmountException("Amount must be positive");
        }

        BigDecimal balance = client.getBalance() != null
            ? client.getBalance()
            : BigDecimal.ZERO;

        if (balance.compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        Payment payment = paymentMapper
            .mapToPayment(request, client, service, PaymentStatus.IN_PROGRESS);

        payment.setIdempotencyKey(idempotencyKey);

        payment = paymentRepository.save(payment);

        paymentMetrics.incCreated();

        systemLogService.info(
            PaymentAuditOperation.PAYMENT_PROCESS.name(),
            "ONE-STEP Processing payment",
            payment.getClient().getId(),
            payment.getService().getId(),
            payment.getId(),
            payment.getRequisite()
        );

        Long paymentId = payment.getId();
        Long clientId = payment.getClient().getId();
        Long serviceId = payment.getService().getId();
        String requisite = payment.getRequisite();

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    paymentAsyncProcessor.processPaymentAsync(
                        paymentId,
                        clientId,
                        serviceId,
                        requisite
                    );
                }
            }
        );

        return new PaymentStatusResponse(paymentId, payment.getStatus());
    }


    public PaymentStatusResponse refundPayment(Long paymentId, String reason) {
        Client currentClient = clientSecurityService.getCurrentClient();

        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

        if (!payment.getClient().getId().equals(currentClient.getId())) {
            throw new PaymentAccessDeniedException("You can only refund your own payments");
        }

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new InvalidPaymentStatusException("Cannot refund payment. Current status: " + payment.getStatus());
        }

        Long clientId = payment.getClient().getId();

        LocalDate now = LocalDate.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endOfMonth = now.withDayOfMonth(now.lengthOfMonth()).atTime(LocalTime.MAX);

        long monthlyRefundCount =
            paymentRepository.countByClientIdAndStatusAndCreatedAtBetween(
                clientId,
                PaymentStatus.REFUNDED,
                startOfMonth,
                endOfMonth
            );

        if (monthlyRefundCount >= 20) {
            throw new RefundLimitExceededException("Monthly refund limit exceeded");
        }
        paymentCommandService.markRefundInProgress(paymentId);

        systemLogService.save(SystemLogEntity.builder()
            .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
            .message("Refund requested. Reason: " + reason)
            .paymentId(payment.getId())
            .clientId(payment.getClient().getId())
            .serviceId(payment.getService().getId())
            .requisite(payment.getRequisite())
            .build());

        try {
            Payment refundedPayment = paymentMetrics.recordRefund(() -> paymentBusinessService.refundMoney(paymentId));

            paymentCommandService.markRefunded(paymentId);
            paymentMetrics.incRefunded();
            messagingTemplate.convertAndSend("/topic/payments", PaymentEventDto.updated());

            systemLogService.save(SystemLogEntity.builder()
                .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
                .message("Refund SUCCESS. Reason: " + reason)
                .paymentId(refundedPayment.getId())
                .clientId(refundedPayment.getClient().getId())
                .serviceId(refundedPayment.getService().getId())
                .requisite(refundedPayment.getRequisite())
                .build());

            return new PaymentStatusResponse(paymentId, PaymentStatus.REFUNDED);

        } catch (Exception e) {
            paymentCommandService.markRefundFailed(paymentId);
            messagingTemplate.convertAndSend("/topic/payments", PaymentEventDto.updated());

            systemLogService.save(SystemLogEntity.builder()
                .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
                .message("Refund FAILED. Reason: " + reason)
                .paymentId(payment.getId())
                .clientId(payment.getClient().getId())
                .serviceId(payment.getService().getId())
                .requisite(payment.getRequisite())
                .errorMessage(e.getMessage())
                .build());

            throw e;
        }
    }

    @Override
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Client currentClient = clientSecurityService.getCurrentClient();

        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));

        if (!payment.getClient().getId().equals(currentClient.getId())) {
            throw new PaymentAccessDeniedException("You can only view your own payments");
        }

        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }

}
