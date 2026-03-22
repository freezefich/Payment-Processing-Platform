package kg.devcats.paysystem.paysystemaggregatorapi.payload.dto;

public record PaymentEventDto(String type) {
    public static PaymentEventDto created() { return new PaymentEventDto("CREATED"); }
    public static PaymentEventDto updated() { return new PaymentEventDto("UPDATED"); }
}
