package kg.devcats.paysystemapi.mapper;

import jakarta.persistence.*;
import kg.devcats.paysystemapi.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.entity.Client;
import kg.devcats.paysystemapi.entity.Payment;
import kg.devcats.paysystemapi.entity.PaymentStatus;
import kg.devcats.paysystemapi.entity.ServiceEntity;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class PaymentMapper {

    public Payment mapToPaymentEntity(PaymentRequest paymentRequest, Client client, ServiceEntity service) {
        Payment payment = new Payment();
        payment.setClient(client);
        payment.setService(service);
        payment.setRequisite(paymentRequest.requisite());
        payment.setAmount(paymentRequest.amount());
        payment.setStatus(PaymentStatus.CREATED);
        payment.setCreatedAt(LocalDateTime.now());
        return payment;
    }

    public PaymentResponse mapToPaymentResponse(Payment paymentEntity) {
        PaymentResponse paymentResponse = new PaymentResponse(
                paymentEntity.getId(),
                paymentEntity.getClient().getId(),
                paymentEntity.getService().getId(),
                paymentEntity.getRequisite(),
                paymentEntity.getAmount(),
                paymentEntity.getStatus(),
                paymentEntity.getCreatedAt(),
                paymentEntity.getFinalizedAt()
                );
        return paymentResponse;
    }
}