package kg.devcats.paysystem.paysystemaggregatorapi.service;

import kg.devcats.paysystem.paysystemaggregatorapi.config.ClientSecurityService;
import kg.devcats.paysystem.paysystemcore.mapper.PaymentMapper;
import kg.devcats.paysystem.paysystemcore.payload.response.PaymentResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {

    private final PaymentRepository paymentRepository;
    private final ClientSecurityService clientSecurityService;
    private final PaymentMapper paymentMapper;

    public ClientService(PaymentRepository paymentRepository, ClientSecurityService clientSecurityService, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.clientSecurityService = clientSecurityService;
        this.paymentMapper = paymentMapper;
    }

    public List<PaymentResponse> getClientPayments() {
        Client client = clientSecurityService.getCurrentClient();

        List<Payment> clientsPayment = paymentRepository.getAllByClient_IdAndRemovedAtIsNullAndStatus(client.getId(), PaymentStatus.SUCCESS);
        return clientsPayment.stream()
                .map(paymentMapper::mapToPaymentResponse)
                .toList();    }
}
