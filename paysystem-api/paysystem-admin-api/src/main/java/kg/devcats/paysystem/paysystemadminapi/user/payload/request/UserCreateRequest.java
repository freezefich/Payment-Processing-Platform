package kg.devcats.paysystem.paysystemadminapi.user.payload.request;

import java.util.Set;

public record UserCreateRequest(
        String email,
        String password,
        Set<String> roles
) {}