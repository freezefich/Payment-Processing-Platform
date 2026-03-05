package kg.devcats.paysystem.paysystemadminapi.config.security.payload;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
}