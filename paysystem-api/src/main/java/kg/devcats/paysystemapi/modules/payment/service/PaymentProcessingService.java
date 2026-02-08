package kg.devcats.paysystemapi.modules.payment.service;

import kg.devcats.paysystemapi.common.service.SystemLogService;
import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import kg.devcats.paysystemapi.common.exception.BadRequestException;
import kg.devcats.paysystemapi.common.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.modules.payment.mapper.PaymentMapper;
import kg.devcats.paysystemapi.persistence.repository.ClientRepository;
import kg.devcats.paysystemapi.persistence.repository.PaymentRepository;
import kg.devcats.paysystemapi.persistence.repository.ServiceEntityRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
public class PaymentProcessingService implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;
    private final ServiceEntityRepository serviceEntityRepository;
    private final PaymentMapper paymentMapper;
    private final SystemLogService systemLogService;
    private final PaymentBusinessService paymentBusinessService;

    public PaymentProcessingService(PaymentRepository paymentRepository,
                                    ClientRepository clientRepository,
                                    ServiceEntityRepository serviceEntityRepository,
                                    PaymentMapper paymentMapper,
                                    SystemLogService systemLogService, PaymentBusinessService paymentBusinessService) {
        this.paymentRepository = paymentRepository;
        this.clientRepository = clientRepository;
        this.serviceEntityRepository = serviceEntityRepository;
        this.paymentMapper = paymentMapper;
        this.systemLogService = systemLogService;
        this.paymentBusinessService = paymentBusinessService;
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
    public PaymentResponse processPayment(Long paymentId) {
        log.info("Processing payment {}", paymentId);
        systemLogService.info("PAYMENT_PROCESS", "Processing payment " + paymentId);

        paymentBusinessService.markInProgress(paymentId);

        try {
            Payment payment = paymentBusinessService.doBusiness(paymentId);

            paymentBusinessService.markSuccess(paymentId);
            systemLogService.info("PAYMENT_PROCESS", "Payment " + paymentId + " completed successfully");

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setFinalizedAt(LocalDateTime.now());
            return paymentMapper.mapToPaymentResponse(payment);

        } catch (BadRequestException | EntityNotFoundException e) {
            paymentBusinessService.markFailed(paymentId);

            log.error("Payment {} failed: {}", paymentId, e.getMessage());
            systemLogService.error("PAYMENT_PROCESS", "Payment " + paymentId + " failed: " + e.getMessage(), e);

            throw e;

        } catch (Exception e) {
            paymentBusinessService.markFailed(paymentId);

            log.error("Payment {} system error", paymentId, e);
            systemLogService.error("PAYMENT_PROCESS", "Payment " + paymentId + " system error", e);

            throw new BadRequestException("Payment processing failed");
        }
    }



    @Override
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));

        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }
}
