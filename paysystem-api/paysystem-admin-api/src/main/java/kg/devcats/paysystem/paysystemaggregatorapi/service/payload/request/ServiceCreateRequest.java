package kg.devcats.paysystem.paysystemaggregatorapi.service.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ServiceCreateRequest(
        @NotBlank(message = "Service name is mandatory")
        @Size(min = 2, max = 100, message = "Service name must be between 2 and 100 characters")
        String name,

        Boolean enabled
) {}