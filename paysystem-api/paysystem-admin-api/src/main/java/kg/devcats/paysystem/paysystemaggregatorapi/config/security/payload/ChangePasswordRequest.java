package kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
}