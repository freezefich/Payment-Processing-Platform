package kg.devcats.paysystem.paysystemaggregatorapi.config.security.payload;

import lombok.Data;

@Data
public class RefreshRequest {
    private String refreshToken;
}
