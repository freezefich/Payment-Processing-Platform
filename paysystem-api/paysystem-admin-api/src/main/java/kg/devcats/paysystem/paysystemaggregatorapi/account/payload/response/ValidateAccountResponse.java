package kg.devcats.paysystem.paysystemaggregatorapi.account.payload.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ValidateAccountResponse(
    @JsonProperty("account_validation_exists")
    Boolean exists,

    @JsonProperty("account_validation_requisite")
    String requisite,

    @JsonProperty("account_validation_fullName")
    String fullName,

    @JsonProperty("account_validation_message")
    String message
) {
}
