package kg.devcats.paysystem.paysystemadminapi.service.service;

import kg.devcats.paysystem.paysystemadminapi.service.payload.response.DashboardMetricsResponse;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import kg.devcats.paysystem.paysystemcore.persistence.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class DashboardMetricsService {

    private final PaymentRepository paymentRepository;

    public DashboardMetricsService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public DashboardMetricsResponse getMetrics(String period, LocalDateTime dateFrom, LocalDateTime dateTo) {

        LocalDateTime from = dateFrom != null ? dateFrom : resolveFrom(period);
        LocalDateTime to = dateTo != null ? dateTo : LocalDateTime.now();

        long total;
        long success;
        long failed;
        long refunded;

        if (from == null) {
            total = paymentRepository.countByRemovedAtIsNull();
            success = paymentRepository.countByStatusAndRemovedAtIsNull(PaymentStatus.SUCCESS);
            failed = paymentRepository.countByStatusAndRemovedAtIsNull(PaymentStatus.FAILED);
            refunded = paymentRepository.countByStatusAndRemovedAtIsNull(PaymentStatus.REFUNDED);
        } else {
            total = paymentRepository.countByRemovedAtIsNullAndCreatedAtBetween(from, to);
            success = paymentRepository.countByStatusAndRemovedAtIsNullAndCreatedAtBetween(PaymentStatus.SUCCESS, from, to);
            failed = paymentRepository.countByStatusAndRemovedAtIsNullAndCreatedAtBetween(PaymentStatus.FAILED, from, to);
            refunded = paymentRepository.countByStatusAndRemovedAtIsNullAndCreatedAtBetween(PaymentStatus.REFUNDED, from, to);
        }

        long manual = 0;

        return new DashboardMetricsResponse(total, success, failed, refunded, manual);
    }

    private LocalDateTime resolveFrom(String period) {
        if (period == null) return null;
        return switch (period) {
            case "today" -> LocalDate.now().atStartOfDay();
            case "7d" -> LocalDateTime.now().minusDays(7);
            case "30d" -> LocalDateTime.now().minusDays(30);
            default -> null;
        };
    }
}