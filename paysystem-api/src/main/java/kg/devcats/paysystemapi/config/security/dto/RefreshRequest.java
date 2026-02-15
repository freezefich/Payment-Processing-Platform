package kg.devcats.paysystemapi.config.security.dto;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
}
