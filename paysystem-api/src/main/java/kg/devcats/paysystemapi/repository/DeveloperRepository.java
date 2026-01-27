package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.entity.Client;
import kg.devcats.paysystemapi.entity.Payment;
import kg.devcats.paysystemapi.entity.ServiceEntity;
import kg.devcats.paysystemapi.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.mapper.PaymentMapper;
import kg.devcats.paysystemapi.service.ClientRepository;
import kg.devcats.paysystemapi.service.PaymentRepository;
import kg.devcats.paysystemapi.service.PaymentService;
import kg.devcats.paysystemapi.service.ServiceEntityRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DeveloperRepository implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final ClientRepository clientRepository;
    private final ServiceEntityRepository serviceEntityRepository;

    public DeveloperRepository(PaymentRepository paymentRepository, PaymentMapper paymentMapper, ClientRepository clientRepository, ServiceEntityRepository serviceEntityRepository) {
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

        Payment paymentEntity = paymentMapper.mapToPaymentEntity(
                payment,
                client,
                serviceEntity
        );
        Payment saved = paymentRepository.save(paymentEntity);

        return paymentMapper.mapToPaymentResponse(saved);
    }

}
