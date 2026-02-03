package kg.devcats.paysystemapi.dto.response;

import lombok.Builder;


@Builder
public record ServiceResponse(
        Long id,
        String name,
        String serviceCode
) {}
