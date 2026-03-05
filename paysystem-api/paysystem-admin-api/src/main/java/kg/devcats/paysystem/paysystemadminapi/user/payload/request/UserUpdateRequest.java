package kg.devcats.paysystem.paysystemadminapi.user.payload.request;

import java.util.Set;

public record UserUpdateRequest(
        String email,
        String password,
        Boolean enabled,
        Set<String> roles
) {}