package kg.devcats.paysystem.paysystemadminapi.client.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ClientCreateRequest(

        @NotBlank(message = "Client name is mandatory")
        @Size(min = 2, max = 100, message = "Client name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Username is mandatory")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,

        @NotBlank(message = "Password is mandatory")
        @Size(min = 6, message = "Password must be at least 6 characters long")
        String password,

        @PositiveOrZero(message = "Initial balance cannot be negative")
        BigDecimal initialBalance,

        List<String> allowedIps
) {}