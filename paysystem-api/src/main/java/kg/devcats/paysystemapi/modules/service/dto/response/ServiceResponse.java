package kg.devcats.paysystemapi.modules.service.dto.response;

import lombok.Builder;


@Builder
public record ServiceResponse(
        Long id,
        String name
) {}
