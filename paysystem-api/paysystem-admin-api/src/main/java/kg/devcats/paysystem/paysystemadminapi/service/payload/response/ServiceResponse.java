package kg.devcats.paysystem.paysystemadminapi.service.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record ServiceResponse(
        @JsonProperty("service_id")
        Long id,

        @JsonProperty("service_name")
        String name,

        @JsonProperty("service_enabled")
        Boolean enabled,

        @JsonProperty("service_created_at")
        LocalDateTime createdAt,

        @JsonProperty("service_updated_at")
        LocalDateTime updatedAt

) {}
