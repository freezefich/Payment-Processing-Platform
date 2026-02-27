package kg.devcats.paysystemapi.modules.service.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ServiceCreateRequest(
        @NotBlank
        String name,

        Boolean enabled
) {}