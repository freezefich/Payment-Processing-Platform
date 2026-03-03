package kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload;

import lombok.Data;

@Data
public class PasswordResetConfirmRequest {
    private String token;
    private String newPassword;
}