package kg.devcats.paysystem.paysystemcore.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;

public record PaymentStatusResponse(

        @JsonProperty("payment_id")
        Long paymentId,

        @JsonProperty("payment_status")
        PaymentStatus status
) {

}
