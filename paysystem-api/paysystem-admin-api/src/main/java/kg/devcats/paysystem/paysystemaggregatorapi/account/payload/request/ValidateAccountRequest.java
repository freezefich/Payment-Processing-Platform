package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ValidateAccountRequest(

    @JsonProperty("account_serviceId")
    @NotNull(message = "serviceId mandatory")
    Long serviceId,

    @JsonProperty("account_requisite")
    @NotBlank(message = "requisite mandatory")
    String requisite
){}
