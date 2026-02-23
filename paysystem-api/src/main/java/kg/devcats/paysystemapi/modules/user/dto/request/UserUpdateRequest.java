package kg.devcats.paysystemapi.modules.user.dto.request;

import java.util.Set;

public record UserUpdateRequest(
        String email,
        String password,
        Boolean enabled,
        Set<String> roles
) {}