package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemaggregatorapi.config.ClientSecurityService;
import kg.devcats.paysystem.paysystemcore.exception.BadRequestException;
import kg.devcats.paysystem.paysystemcore.exception.EntityNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.PaymentAuditOperation;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import kg.devcats.paysystem.paysystemcore.payload.request.PaymentRequest;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;
import kg.devcats.paysystem.paysystemcore.mapper.PaymentMapper;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ServiceEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import kg.devcats.paysystem.paysystemcore.metrics.PaymentMetrics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@Slf4j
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


    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest payment , Long idempotencyKey) {

        if(idempotencyKey != null) {
            Payment existingPayment = paymentRepository.findByIdAndRemovedAtIsNull(idempotencyKey)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found"));

            return paymentMapper.mapToPaymentResponse(existingPayment);
        }
        Client client = clientSecurityService.getCurrentClient();
        ServiceEntity serviceEntity = serviceEntityRepository
                .findByIdAndRemovedAtIsNullAndEnabledTrue(payment.serviceId())
                .orElseThrow(() -> new BadRequestException("Service not found or disabled"));

        accountRepository
                .findByService_IdAndRequisiteAndRemovedAtIsNullAndEnabledTrue(
                        serviceEntity.getId(),
                        payment.requisite()
                )
                .orElseThrow(() -> new BadRequestException(
                        "Account not found for service " + serviceEntity.getName() +
                        " and requisite " + payment.requisite()
                ));

        Payment paymentEntity = paymentMapper.mapToPayment(payment, client, serviceEntity, PaymentStatus.CREATED);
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
        return paymentMapper.mapToPaymentResponse(saved);
    }

    @Override
    public PaymentResponse processPayment(Long paymentId) {
        Client currentClient = clientSecurityService.getCurrentClient();
        Payment existingPayment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

        if (!existingPayment.getClient().getId().equals(currentClient.getId())) {
            throw new BadRequestException("You can only process your own payments");
        }

        paymentCommandService.markInProgress(paymentId);
        systemLogService.info(
                PaymentAuditOperation.PAYMENT_PROCESS.name(),
                "TWO-STEP Processing payment",
                currentClient.getId(),
                existingPayment.getService().getId(),
                paymentId,
                existingPayment.getRequisite()
        );
        try {
            Payment payment = paymentMetrics.recordProcessing(() -> paymentBusinessService.doBusiness(paymentId));

            paymentCommandService.markSuccess(paymentId);
            payment.setStatus(PaymentStatus.SUCCESS);

            paymentMetrics.incSuccess();

            systemLogService.info(
                    PaymentAuditOperation.PAYMENT_PROCESS.name(),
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

            paymentMetrics.incFailed();

            systemLogService.error(PaymentAuditOperation.PAYMENT_PROCESS.name(),
                    "Payment " + paymentId + " failed: " + e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            paymentCommandService.markFailed(paymentId);

            paymentMetrics.incFailed();

            systemLogService.error(PaymentAuditOperation.PAYMENT_PROCESS.name(),
                    "Payment " + paymentId + " system error", e);

            throw new BadRequestException("Payment processing failed");
        }
    }

    @Override
    @Transactional
    public PaymentStatusResponse createAndProcessPayment(PaymentRequest request, Long idempotencyKey) {
        if(idempotencyKey != null) {
            Payment existingPayment = paymentRepository.findByIdAndRemovedAtIsNull(idempotencyKey)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found"));

            return new PaymentStatusResponse(existingPayment.getId(), existingPayment.getStatus());
        }
        Client client = clientSecurityService.getCurrentClient();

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

        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    paymentAsyncProcessor.processPaymentAsync(paymentId);
                }
            }
        );

        return new PaymentStatusResponse(paymentId, payment.getStatus());
    }


    public PaymentStatusResponse refundPayment(Long paymentId, String reason) {
        Client currentClient = clientSecurityService.getCurrentClient();

        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

        if (!payment.getClient().getId().equals(currentClient.getId())) {
            throw new BadRequestException("You can only refund your own payments");
        }

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException("Cannot refund payment. Current status: " + payment.getStatus());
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
            throw new BadRequestException("Monthly refund limit exceeded");
        }
        paymentCommandService.markRefundInProgress(paymentId);

        systemLogService.save(SystemLogEntity.builder()
            .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
            .message("Refund requested. Reason: " + reason)
            .paymentId(paymentId)
            .clientId(currentClient.getId())
            .build());

        try {
            Payment refundedPayment = paymentMetrics.recordRefund(() -> paymentBusinessService.refundMoney(paymentId));

            paymentCommandService.markRefunded(paymentId);
            paymentMetrics.incRefunded();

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

            systemLogService.save(SystemLogEntity.builder()
                .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
                .message("Refund FAILED. Reason: " + reason)
                .paymentId(paymentId)
                .errorMessage(e.getMessage())
                .build());

            throw e;
        }
    }

    @Override
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Client currentClient = clientSecurityService.getCurrentClient();

        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));

        if (!payment.getClient().getId().equals(currentClient.getId())) {
            throw new BadRequestException("You can only view your own payments");
        }

        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }

}
