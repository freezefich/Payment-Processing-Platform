package kg.devcats.paysystem.paysystemaggregatorapi.client.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ClientResponse(
    @JsonProperty("client_id")
    Long id,

    @JsonProperty("client_name")
    String name,

    @JsonProperty("client_username")
    String username,

    @JsonProperty("client_balance")
    BigDecimal balance,

    @JsonProperty("client_isBlocked")
    Boolean isBlocked,

    @JsonProperty("client_createdAt")
    LocalDateTime createdAt,

    @JsonProperty("client_updatedAt")
    LocalDateTime updatedAt
) {

}