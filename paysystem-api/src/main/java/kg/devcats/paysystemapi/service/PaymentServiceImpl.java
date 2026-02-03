package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.dto.response.PaymentStatusResponse;
import kg.devcats.paysystemapi.entity.Client;
import kg.devcats.paysystemapi.entity.Payment;
import kg.devcats.paysystemapi.entity.PaymentStatus;
import kg.devcats.paysystemapi.entity.ServiceEntity;
import kg.devcats.paysystemapi.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.mapper.PaymentMapper;
import kg.devcats.paysystemapi.repository.ClientRepository;
import kg.devcats.paysystemapi.repository.PaymentRepository;
import kg.devcats.paysystemapi.repository.ServiceEntityRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final ClientRepository clientRepository;
    private final ServiceEntityRepository serviceEntityRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, PaymentMapper paymentMapper, ClientRepository clientRepository, ServiceEntityRepository serviceEntityRepository) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
        this.clientRepository = clientRepository;
        this.serviceEntityRepository = serviceEntityRepository;
    }
    @Override
    public PaymentResponse createPayment(PaymentRequest payment) {

        Client client = clientRepository.findById(payment.clientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));
        ServiceEntity serviceEntity = serviceEntityRepository.findById(payment.serviceId())
                .orElseThrow(() -> new EntityNotFoundException("Service not found"));

        Payment paymentEntity = paymentMapper.mapToPayment(
                payment,
                client,
                serviceEntity,
                PaymentStatus.CREATED
        );
        Payment saved = paymentRepository.save(paymentEntity);

        return paymentMapper.mapToPaymentResponse(saved);
    }

    @Override
    public PaymentStatusResponse getPaymentStatus(Long paymentId) {
        Payment payment = paymentRepository.findByIdAndRemovedAtIsNull(paymentId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + paymentId));
        return new PaymentStatusResponse(payment.getId(), payment.getStatus());
    }
}
