package kg.devcats.paysystemapi.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import kg.devcats.paysystemapi.entity.PaymentStatus;
import org.springframework.http.ResponseEntity;

public record PaymentStatusResponse(

        @JsonProperty("payment_id")
        Long paymentId,

        @JsonProperty("payment_status")
        PaymentStatus status
) {

}
