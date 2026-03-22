package kg.devcats.paysystem.paysystemadminapi.user.payload.request;

public record UserUpdateRequest(
        String email,
        String password,
        Boolean enabled,
        String role
) {}