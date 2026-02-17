package kg.devcats.paysystemapi.modules.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;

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

