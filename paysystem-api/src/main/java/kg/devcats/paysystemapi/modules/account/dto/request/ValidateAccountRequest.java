package kg.devcats.paysystemapi.modules.account.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateAccountRequest {

    @NotNull(message = "serviceId mandatory")
    private Long serviceId;

    @NotBlank(message = "requisite mandatory")
    private String requisite;
}
