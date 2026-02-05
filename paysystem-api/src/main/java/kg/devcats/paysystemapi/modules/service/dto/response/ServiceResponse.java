package kg.devcats.paysystemapi.modules.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ServiceResponse(
        @JsonProperty("service_id")
        Long id,

        @JsonProperty("service_name")
        String name
) {}
