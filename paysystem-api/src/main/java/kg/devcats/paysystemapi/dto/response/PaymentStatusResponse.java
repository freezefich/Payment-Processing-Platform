package kg.devcats.paysystemapi.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.devcats.paysystemapi.entity.PaymentStatus;

public record PaymentStatusResponse(

        @JsonProperty("payment_id")
        Long paymentId,

        @JsonProperty("status")
        PaymentStatus status
) {}
