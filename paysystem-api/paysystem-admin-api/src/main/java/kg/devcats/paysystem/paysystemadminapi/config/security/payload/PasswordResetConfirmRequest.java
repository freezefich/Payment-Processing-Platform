package kg.devcats.paysystem.paysystemadminapi.config.security.payload;

import lombok.Data;

@Data
public class PasswordResetConfirmRequest {
    private String token;
    private String newPassword;
}