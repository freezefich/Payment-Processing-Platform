package kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String accessToken;
    private String refreshToken;
    private long expiresInSeconds;
}

