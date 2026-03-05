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

    public DashboardMetricsResponse getMetrics(String period) {

        LocalDateTime from = resolveFrom(period);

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
            total = paymentRepository.countByRemovedAtIsNullAndCreatedAtGreaterThanEqual(from);
            success = paymentRepository.countByStatusAndRemovedAtIsNullAndCreatedAtGreaterThanEqual(PaymentStatus.SUCCESS, from);
            failed = paymentRepository.countByStatusAndRemovedAtIsNullAndCreatedAtGreaterThanEqual(PaymentStatus.FAILED, from);
            refunded = paymentRepository.countByStatusAndRemovedAtIsNullAndCreatedAtGreaterThanEqual(PaymentStatus.REFUNDED, from);
        }

        long manual = 0;

        return new DashboardMetricsResponse(total, success, failed, refunded, manual);
    }

    private LocalDateTime resolveFrom(String period) {
        return switch (period) {
            case "today" -> LocalDate.now().atStartOfDay();
            case "7d" -> LocalDateTime.now().minusDays(7);
            case "30d" -> LocalDateTime.now().minusDays(30);
            default -> null;
        };
    }
}