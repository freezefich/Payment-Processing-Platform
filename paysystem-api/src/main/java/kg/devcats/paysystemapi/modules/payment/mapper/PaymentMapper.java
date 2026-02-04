package kg.devcats.paysystemapi.modules.payment.mapper;

import kg.devcats.paysystemapi.modules.payment.dto.request.PaymentRequest;
import kg.devcats.paysystemapi.modules.payment.dto.response.PaymentResponse;
import kg.devcats.paysystemapi.persistence.entity.Client;
import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = java.time.LocalDateTime.class)
public interface PaymentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", source = "client")
    @Mapping(target = "service", source = "service")
    @Mapping(target = "requisite", source = "paymentRequest.requisite")
    @Mapping(target = "amount", source = "paymentRequest.amount")
    @Mapping(target = "status", source = "paymentStatus")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "finalizedAt", ignore = true)
    @Mapping(target = "removedAt", ignore = true)
    Payment mapToPayment(PaymentRequest paymentRequest, Client client, ServiceEntity service, PaymentStatus paymentStatus);

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "serviceId", source = "service.id")
    PaymentResponse mapToPaymentResponse(Payment payment);
}
