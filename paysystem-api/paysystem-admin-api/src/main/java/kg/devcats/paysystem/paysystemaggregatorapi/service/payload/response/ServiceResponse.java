package kg.devcats.paysystem.paysystemaggregatorapi.service.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ServiceResponse(
        @JsonProperty("service_id")
        Long id,

        @JsonProperty("service_name")
        String name
) {}
