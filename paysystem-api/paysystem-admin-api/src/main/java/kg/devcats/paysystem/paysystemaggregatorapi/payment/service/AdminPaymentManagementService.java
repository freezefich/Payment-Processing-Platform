package kg.devcats.paysystem.paysystemaggregatorapi.payment.service;

import kg.devcats.paysystem.paysystemcore.exception.BadRequestException;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentFinalizeResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.mapper.PaymentMapper;
import kg.devcats.paysystem.paysystemcore.exception.EntityNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.*;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class AdminPaymentManagementService implements PaymentManagementService {

    private final PaymentRepository paymentRepository;
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;
    private final PaymentMapper paymentMapper;
    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;


    public AdminPaymentManagementService(PaymentRepository paymentRepository,
                                         SystemLogService systemLogService,
                                         LoggingContextProvider loggingContextProvider,
                                         PaymentMapper paymentMapper,
                                         ClientRepository clientRepository,
                                         AccountRepository accountRepository
                                         ) {
        this.paymentRepository = paymentRepository;
        this.systemLogService = systemLogService;
        this.loggingContextProvider = loggingContextProvider;
        this.paymentMapper = paymentMapper;
        this.clientRepository = clientRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse findById(Long paymentId) {
        PaymentResponse paymentResponse = paymentRepository
            .findByIdAndRemovedAtIsNull(paymentId)
            .map(paymentMapper::mapToPaymentResponse)
            .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
        return paymentResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> findAll(Pageable pageable) {
        Page<PaymentResponse> paymentResponsePage = paymentRepository
            .findAllByRemovedAtIsNull(pageable)
            .map(paymentMapper::mapToPaymentResponse);
        return paymentResponsePage;
    }


    @Override
    @Transactional
    public PaymentFinalizeResponse finalizeInProgressPayment(Long paymentId) {
        if (paymentId == null || paymentId <= 0) {
            throw new IllegalArgumentException("Invalid payment ID: " + paymentId);
        }

        String actor = loggingContextProvider.resolveActor();

        int updated = paymentRepository.updateFinalStatus(
            paymentId,
            PaymentStatus.FAILED,
            LocalDateTime.now()
        );

        if (updated == 0) {
            boolean exists = paymentRepository.existsById(paymentId);
            if (!exists) {
                throw new EntityNotFoundException("Payment not found: " + paymentId);
            }

            systemLogService.save(SystemLogEntity.builder()
                .operation(AdminAuditOperation.ADMIN_PAYMENT_FINALIZE.name())
                .message("Payment already finalized, skipping FAILED")
                .actor(actor)
                .paymentId(paymentId)
                .build());

            return new PaymentFinalizeResponse(
                paymentId, PaymentStatus.FAILED, false,
                "Payment was already finalized, nothing changed"
            );
        }

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_PAYMENT_FINALIZE.name())
            .message("Payment successfully finalized as FAILED")
            .actor(actor)
            .paymentId(paymentId)
            .build());

        return new PaymentFinalizeResponse(
            paymentId, PaymentStatus.FAILED, true,
            "Payment successfully finalized as FAILED"
        );
    }
    @Override
    @Transactional
    public PaymentStatusResponse refundPayment(Long paymentId, String reason) {
        String actor = loggingContextProvider.resolveActor();

        // Шаг 1: SUCCESS → REFUND_IN_PROGRESS
        int updated = paymentRepository.updateStatusIfCurrent(
                paymentId,
                PaymentStatus.SUCCESS,
                PaymentStatus.REFUND_IN_PROGRESS
        );

        if (updated == 0) {
            PaymentStatus current = paymentRepository.findStatusById(paymentId)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));
            throw new BadRequestException("Cannot start refund. Current status: " + current);
        }

        systemLogService.save(SystemLogEntity.builder()
                .operation(AdminAuditOperation.ADMIN_PAYMENT_REFUND.name())
                .message("Refund requested by admin. Reason: " + reason)
                .actor(actor)
                .paymentId(paymentId)
                .build());

        // Шаг 2: переводим деньги обратно
        try {
            Payment payment = paymentRepository.findActiveByIdWithLock(paymentId)
                    .orElseThrow(() -> new EntityNotFoundException("Payment not found: " + paymentId));

            Client client = clientRepository.findByIdWithLock(payment.getClient().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Client not found"));

            Account account = accountRepository
                    .findActiveAccountByServiceAndRequisiteWithLock(
                            payment.getService().getId(),
                            payment.getRequisite()
                    )
                    .orElseThrow(() -> new EntityNotFoundException("Account not found"));

            BigDecimal amount = payment.getAmount();
            BigDecimal accountBalance = account.getBalance() != null
                    ? account.getBalance() : BigDecimal.ZERO;

            if (accountBalance.compareTo(amount) < 0) {
                throw new BadRequestException("Account has insufficient funds for refund");
            }

            client.setBalance(
                    (client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO).add(amount)
            );
            account.setBalance(accountBalance.subtract(amount));

            clientRepository.save(client);
            accountRepository.save(account);

            // Шаг 3: REFUND_IN_PROGRESS → REFUNDED
            paymentRepository.updateStatusIfCurrent(
                    paymentId,
                    PaymentStatus.REFUND_IN_PROGRESS,
                    PaymentStatus.REFUNDED
            );

            systemLogService.save(SystemLogEntity.builder()
                    .operation(AdminAuditOperation.ADMIN_PAYMENT_REFUND.name())
                    .message("Refund SUCCESS. Reason: " + reason)
                    .actor(actor)
                    .paymentId(paymentId)
                    .clientId(client.getId())
                    .serviceId(payment.getService().getId())
                    .requisite(payment.getRequisite())
                    .build());

            return new PaymentStatusResponse(paymentId, PaymentStatus.REFUNDED);

        } catch (Exception e) {
            paymentRepository.updateStatusIfCurrent(
                    paymentId,
                    PaymentStatus.REFUND_IN_PROGRESS,
                    PaymentStatus.REFUND_FAILED
            );

            systemLogService.save(SystemLogEntity.builder()
                    .operation(AdminAuditOperation.ADMIN_PAYMENT_REFUND.name())
                    .message("Refund FAILED. Reason: " + reason)
                    .actor(actor)
                    .paymentId(paymentId)
                    .errorMessage(e.getMessage())
                    .build());

            throw e;
        }
    }
}