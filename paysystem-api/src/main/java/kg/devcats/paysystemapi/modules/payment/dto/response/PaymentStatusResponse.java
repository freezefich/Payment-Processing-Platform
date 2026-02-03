package kg.devcats.paysystemapi.modules.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;

public record PaymentStatusResponse(

        @JsonProperty("payment_id")
        Long paymentId,

        @JsonProperty("payment_status")
        PaymentStatus status
) {

}
