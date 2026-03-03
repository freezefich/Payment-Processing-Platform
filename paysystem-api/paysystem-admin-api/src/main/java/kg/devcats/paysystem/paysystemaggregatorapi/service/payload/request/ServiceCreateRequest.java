package kg.devcats.paysystem.paysystemaggregatorapi.service.payload.request;

import jakarta.validation.constraints.NotBlank;

public record ServiceCreateRequest(
        @NotBlank
        String name,

        Boolean enabled
) {}
