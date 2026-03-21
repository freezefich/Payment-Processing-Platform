package kg.devcats.paysystem.paysystemadminapi.payment.service;

import kg.devcats.paysystem.paysystemcore.exception.account.AccountNotFoundException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InsufficientBalanceException;
import kg.devcats.paysystem.paysystemcore.exception.payment.InvalidPaymentStatusException;
import kg.devcats.paysystem.paysystemcore.exception.payment.PaymentNotFoundException;
import kg.devcats.paysystem.paysystemcore.logging.AdminAuditOperation;
import kg.devcats.paysystem.paysystemcore.logging.LoggingContextProvider;
import kg.devcats.paysystem.paysystemcore.mapper.PaymentMapper;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentFinalizeResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentStatusResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Account;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.entity.SystemLogEntity;
import kg.devcats.paysystem.paysystemcore.persistence.repository.AccountRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.ClientRepository;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import kg.devcats.paysystem.paysystemcore.service.SystemLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentManager implements PaymentManagementService {

    private final PaymentRepository paymentRepository;
    private final SystemLogService systemLogService;
    private final LoggingContextProvider loggingContextProvider;
    private final PaymentMapper paymentMapper;
    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;


    public PaymentManager(PaymentRepository paymentRepository,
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
            .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));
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
            throw new PaymentNotFoundException("Payment not found: " + paymentId);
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
                throw new PaymentNotFoundException("Payment not found: " + paymentId);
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

        int updated = paymentRepository.updateStatusIfCurrent(
            paymentId,
            PaymentStatus.SUCCESS,
            PaymentStatus.REFUND_IN_PROGRESS
        );

        if (updated == 0) {
            PaymentStatus current = paymentRepository.findStatusById(paymentId)
                    .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));
            throw new InvalidPaymentStatusException("Cannot start refund. Current status: " + current);
        }

        systemLogService.save(SystemLogEntity.builder()
            .operation(AdminAuditOperation.ADMIN_PAYMENT_REFUND.name())
            .message("Refund requested by admin. Reason: " + reason)
            .actor(actor)
            .paymentId(paymentId)
            .build());

        Payment payment = null;
        try {
            payment = paymentRepository.findActiveByIdWithLock(paymentId)
                    .orElseThrow(() -> new PaymentNotFoundException("Payment not found: " + paymentId));

            Client client = clientRepository.findByIdWithLock(payment.getClient().getId())
                    .orElseThrow(() -> new PaymentNotFoundException("Client not found"));

            Account account = accountRepository
                    .findActiveAccountByServiceAndRequisiteWithLock(
                            payment.getService().getId(),
                            payment.getRequisite()
                    )
                    .orElseThrow(() -> new AccountNotFoundException("Account not found"));

            BigDecimal amount = payment.getAmount();
            BigDecimal accountBalance = account.getBalance() != null
                ? account.getBalance() : BigDecimal.ZERO;

            if (accountBalance.compareTo(amount) < 0) {
                throw new InsufficientBalanceException("Account has insufficient funds for refund");
            }

            client.setBalance(
                (client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO).add(amount)
            );
            account.setBalance(accountBalance.subtract(amount));

            clientRepository.save(client);
            accountRepository.save(account);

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
                .clientId(payment != null ? payment.getClient().getId() : null)
                .serviceId(payment != null ? payment.getService().getId() : null)
                .requisite(payment != null ? payment.getRequisite() : null)
                .errorMessage(e.getMessage())
                .build());

            throw e;
        }
    }
}