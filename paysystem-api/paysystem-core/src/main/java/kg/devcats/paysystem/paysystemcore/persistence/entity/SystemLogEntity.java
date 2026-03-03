package kg.devcats.paysystem.paysystemcore.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @Column(name = "message", length = 500)
    private String message;

    @Column(name = "actor")
    private String actor;

    @Column(name = "correlation_id", length = 36)
    private String correlationId;

    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "requisite", length = 128)
    private String requisite;

    @Column(name = "request_method", length = 10)
    private String requestMethod;

    @Column(name = "request_url", length = 500)
    private String requestUrl;

    @Column(name = "request_body", length = 2000)
    private String requestBody;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "response_body", length = 2000)
    private String responseBody;

    @Column(name = "request_time")
    private OffsetDateTime requestTime;

    @Column(name = "response_time")
    private OffsetDateTime responseTime;

    @Column(name = "response_time_ms")
    private Integer responseTimeMs;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "stack_trace", length = 3000)
    private String stackTrace;

    @Column(name = "client_id")
    private Long clientId;

    @Column(name = "client_ip", length = 45)
    private String clientIp;
}