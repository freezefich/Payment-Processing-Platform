package kg.devcats.paysystem.paysystemaggregatorapi.service.payload.request;

public record ServiceUpdateRequest(
        String name,
        Boolean enabled
) {}
