package kg.devcats.paysystemapi.repository;

import jakarta.persistence.Column;
import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.entity.Client;
import kg.devcats.paysystemapi.entity.Payment;
import kg.devcats.paysystemapi.entity.ServiceEntity;
import kg.devcats.paysystemapi.exception.EntityNotFoundException;
import kg.devcats.paysystemapi.mapper.PaymentMapper;
import kg.devcats.paysystemapi.service.ClientRepositoryServiceJPA;
import kg.devcats.paysystemapi.service.PaymentRepositoryServiceJPA;
import kg.devcats.paysystemapi.service.PaymentServiceAPI;
import kg.devcats.paysystemapi.service.ServiceEntityRepositoryServiceJPA;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DeveloperRepositoryAPI implements PaymentServiceAPI {
    private final PaymentRepositoryServiceJPA paymentRepositoryServiceJPA;
    private final PaymentMapper paymentMapper;
    private final ClientRepositoryServiceJPA clientRepositoryServiceJPA;
    private final ServiceEntityRepositoryServiceJPA serviceEntityRepositoryServiceJPA;

    public DeveloperRepositoryAPI(PaymentRepositoryServiceJPA paymentRepositoryServiceJPA, PaymentMapper paymentMapper, ClientRepositoryServiceJPA clientRepositoryServiceJPA, ServiceEntityRepositoryServiceJPA serviceEntityRepositoryServiceJPA) {
        this.paymentRepositoryServiceJPA = paymentRepositoryServiceJPA;
        this.paymentMapper = paymentMapper;
        this.clientRepositoryServiceJPA = clientRepositoryServiceJPA;
        this.serviceEntityRepositoryServiceJPA = serviceEntityRepositoryServiceJPA;
    }
    @Override
    public PaymentResponse createPayment(PaymentRequest payment) {

        Client client = new Client();
        client.setName("Mock Client");
        client.setBlocked(false);
        client.setUsername(UUID.randomUUID().toString());
        client.setPassword("password");
        client.setBalance(BigDecimal.TEN);
        client.setCreatedAt(LocalDateTime.now());
        clientRepositoryServiceJPA.save(client);

        ServiceEntity serviceEntity = new ServiceEntity();
        serviceEntity.setName("Mock Service");
        serviceEntity.setEnabled(true);
        serviceEntityRepositoryServiceJPA.save(serviceEntity);

        Payment paymentEntity = paymentMapper.mapToPaymentEntity(
                payment,
                client,
                serviceEntity
        );

        Payment saved = paymentRepositoryServiceJPA.save(paymentEntity);

        return paymentMapper.mapToPaymentResponse(saved);
    }

}
