package kg.devcats.paysystem.paysystemadminapi.user.payload.request;


public record UserCreateRequest(
        String email,
        String password,
        String role
) {}