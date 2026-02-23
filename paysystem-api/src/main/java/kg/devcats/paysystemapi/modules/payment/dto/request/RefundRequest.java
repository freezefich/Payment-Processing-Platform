package kg.devcats.paysystemapi.modules.payment.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefundRequest(
        @NotBlank(message = "Refund reason is required")
        String reason
) {}
