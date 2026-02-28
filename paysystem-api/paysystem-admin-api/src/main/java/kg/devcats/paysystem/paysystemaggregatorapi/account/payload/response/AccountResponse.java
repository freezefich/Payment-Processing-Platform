package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(

    @JsonProperty("account_id")
    Long id,

    @JsonProperty("account_service_id")
    Long serviceId,

    @JsonProperty("account_requisite")
    String requisite,

    @JsonProperty("account_full_name")
    String fullName,

    @JsonProperty("account_balance")
    BigDecimal balance,

    @JsonProperty("account_enabled")
    boolean enabled,

    @JsonProperty("account_created_at")
    LocalDateTime createdAt,

    @JsonProperty("account_updated_at")
    LocalDateTime updatedAt
) {
}


