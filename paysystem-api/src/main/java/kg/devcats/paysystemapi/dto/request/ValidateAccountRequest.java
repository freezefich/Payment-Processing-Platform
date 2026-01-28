package kg.devcats.paysystemapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateAccountRequest {

    @NotNull(message = "Service ID обязателен")
    private Long serviceId;

    @NotBlank(message = "Реквизит обязателен")
    private String requisite;
}
