package kg.devcats.paysystemapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidateAccountResponse {

    private Boolean exists;
    private String requisite;
    private String fullName;
    private String message;
}
