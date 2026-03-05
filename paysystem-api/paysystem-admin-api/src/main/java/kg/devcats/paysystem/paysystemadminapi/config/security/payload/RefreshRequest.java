package kg.devcats.paysystem.paysystemadminapi.config.security.payload;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
}
