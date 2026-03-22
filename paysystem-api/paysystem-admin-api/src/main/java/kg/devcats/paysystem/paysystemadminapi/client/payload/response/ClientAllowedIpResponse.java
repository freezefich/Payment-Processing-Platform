package kg.devcats.paysystem.paysystemadminapi.client.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public record ClientAllowedIpResponse(
        @JsonProperty("ip_id")
        Long id,

        @JsonProperty("ip_address")
        String ipAddress,

        @JsonProperty("ip_active")
        Boolean active,

        @JsonProperty("ip_createdAt")
        LocalDateTime createdAt
) {}