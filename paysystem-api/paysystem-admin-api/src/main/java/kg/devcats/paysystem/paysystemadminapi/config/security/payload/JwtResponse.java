package kg.devcats.paysystem.paysystemadminapi.config.security.payload;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String accessToken;
    private String refreshToken;
    private long expiresInSeconds;
}

