package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.common.logging.PaymentAuditOperation;
import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.config.security.service.ClientSecurityService;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.modules.payment.mapper.PaymentMapper;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.persistence.entity.SystemLogEntity;
import kg.devcats.paysystemapi.persistence.repository.AccountRepository;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import kg.devcats.paysystemapi.persistence.repository.ServiceEntityRepository;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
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
    private final ClientSecurityService clientSecurityService;


    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse createPayment(PaymentRequest payment) {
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
    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public PaymentResponse processPayment(Long paymentId) {
        paymentCommandService.markInProgress(paymentId);
        systemLogService.info(
                PaymentAuditOperation.PAYMENT_PROCESS.name(),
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

            systemLogService.error(PaymentAuditOperation.PAYMENT_PROCESS.name(),
                "Payment " + paymentId + " failed: " + e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            paymentCommandService.markFailed(paymentId);

            systemLogService.error(PaymentAuditOperation.PAYMENT_PROCESS.name(),
                "Payment " + paymentId + " system error", e);

            throw new BadRequestException("Payment processing failed");
        }
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse executePayment(PaymentRequest request) {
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

        return paymentMapper.mapToPaymentResponse(payment);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'INCIDENT_MANAGER')")
    public PaymentStatusResponse refundPayment(Long paymentId) {

        paymentCommandService.markRefundInProgress(paymentId);

        systemLogService.save(SystemLogEntity.builder()
            .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
            .message("Refund requested")
            .paymentId(paymentId)
            .build());

        try {
            Payment payment = paymentBusinessService.refundMoney(paymentId);

            paymentCommandService.markRefunded(paymentId);

            systemLogService.save(SystemLogEntity.builder()
                .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
                .message("Refund SUCCESS")
                .paymentId(payment.getId())
                .clientId(payment.getClient().getId())
                .serviceId(payment.getService().getId())
                .requisite(payment.getRequisite())
                .build());

            return new PaymentStatusResponse(paymentId, PaymentStatus.REFUNDED);

        } catch (Exception e) {
            paymentCommandService.markRefundFailed(paymentId);

            systemLogService.save(SystemLogEntity.builder()
                .operation(PaymentAuditOperation.PAYMENT_REFUND.name())
                .message("Refund FAILED")
                .paymentId(paymentId)
                .errorMessage(e.getMessage())
                .build());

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

}
