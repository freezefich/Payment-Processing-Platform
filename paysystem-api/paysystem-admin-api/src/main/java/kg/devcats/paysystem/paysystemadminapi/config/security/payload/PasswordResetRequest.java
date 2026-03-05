package kg.devcats.paysystem.paysystemadminapi.config.security.payload;

import lombok.Data;

@Data
public class PasswordResetRequest {
    private String email;
}
