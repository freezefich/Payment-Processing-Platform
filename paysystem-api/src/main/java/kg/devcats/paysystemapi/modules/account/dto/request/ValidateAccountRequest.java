package kg.devcats.paysystemapi.modules.account.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateAccountRequest {

    @JsonProperty("account_validation_serviceId")
    @NotNull(message = "serviceId mandatory")
    private Long serviceId;

    @JsonProperty("account_validation_requisite")
    @NotBlank(message = "requisite mandatory")
    private String requisite;
}
