package kg.devcats.paysystem.paysystemcore.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;

public record PaymentFinalizeResponse(

    @JsonProperty("payment_id")
    Long id,

    @JsonProperty("payment_status")
    PaymentStatus status,

    @JsonProperty("finalization_success")
    boolean success,

    @JsonProperty("finalization_message")
    String message
) {}

