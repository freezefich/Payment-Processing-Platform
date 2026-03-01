package kg.devcats.paysystem.paysystemaggregatorapi.user.payload.request;

import java.util.Set;

public record UserUpdateRequest(
        String email,
        String password,
        Boolean enabled,
        Set<String> roles
) {}