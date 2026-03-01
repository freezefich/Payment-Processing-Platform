package kg.devcats.paysystem.paysystemcore.payload.request;

import jakarta.validation.constraints.NotBlank;

public record RefundRequest(
        @NotBlank(message = "Refund reason is required")
        String reason
) {}
