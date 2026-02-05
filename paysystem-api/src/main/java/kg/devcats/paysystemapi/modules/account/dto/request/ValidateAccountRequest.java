package kg.devcats.paysystemapi.modules.account.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ValidateAccountRequest(

    @JsonProperty("account_validation_serviceId")
    @NotNull(message = "serviceId mandatory")
    Long serviceId;

    @JsonProperty("account_validation_requisite")
    @NotBlank(message = "requisite mandatory")
    String serviceRequisite;
){}
