package kg.devcats.paysystemapi.modules.service.dto.response;

public record ServiceResponse(
        @JsonProperty("service_id")
        Long id,

        @JsonProperty("service_name")
        String name
) {}
