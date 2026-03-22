package kg.devcats.paysystem.paysystemadminapi.client.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
        LocalDateTime updatedAt,

        @JsonProperty("client_allowedIps")
        List<ClientAllowedIpResponse> allowedIps
) {}