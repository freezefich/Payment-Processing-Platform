package kg.devcats.paysystemapi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "system_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operation", nullable = false, length = 100)
    private String operation;

    @Column(name = "level", nullable = false, length = 20)
    private String level;

    @Column(name = "message")
    private String message;

    @Column(name = "actor", length = 255)
    private String actor;

    @Column(name = "correlation_id", length = 64)
    private String correlationId;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "requisite", length = 128)
    private String requisite;

    @Column(name = "request_method", length = 10)
    private String requestMethod;

    @Column(name = "request_url")
    private String requestUrl;

    @Column(name = "request_headers")
    private String requestHeaders;

    @Column(name = "request_body")
    private String requestBody;

    @Column(name = "request_params")
    private String requestParams;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "response_headers")
    private String responseHeaders;

    @Column(name = "response_body")
    private String responseBody;

    @Column(name = "request_time")
    private OffsetDateTime requestTime;

    @Column(name = "response_time")
    private OffsetDateTime responseTime;

    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "stack_trace")
    private String stackTrace;

    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "client_ip")
    private String clientIp;
}
