package kg.devcats.paysystem.paysystemcore.payload.response;

import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentResponse(

        @JsonProperty("payment_id")
        Long id,

        @JsonProperty("payment_client_id")
        Long clientId,

        @JsonProperty("payment_service_id")
        Long serviceId,

        @JsonProperty("payment_requisite")
        String requisite,

        @JsonProperty("payment_amount")
        BigDecimal amount,

        @JsonProperty("payment_status")
        PaymentStatus status,

        @JsonProperty("payment_created_at")
        LocalDateTime createdAt,

        @JsonProperty("payment_finalized_at")
        LocalDateTime finalizedAt,

        @JsonProperty("payment_removed_at")
        LocalDateTime removedAt
) {}
