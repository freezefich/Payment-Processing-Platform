package kg.devcats.paysystemapi.modules.service.dto.request;

public record ServiceUpdateRequest(
        String name,
        Boolean enabled
) {}