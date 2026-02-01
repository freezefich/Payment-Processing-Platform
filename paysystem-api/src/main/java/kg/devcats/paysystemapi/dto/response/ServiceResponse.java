package kg.devcats.paysystemapi.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ServiceResponse {
    private Long id;
    private String name;
    private String serviceCode;
}