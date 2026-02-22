package kg.devcats.paysystemapi.modules.user.dto.request;

import java.util.Set;

public record UserCreateRequest(
        String email,
        String password,
        Set<String> roles
) {}