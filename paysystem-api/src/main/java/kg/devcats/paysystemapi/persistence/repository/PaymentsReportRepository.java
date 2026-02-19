package kg.devcats.paysystemapi.persistence.repository;

import kg.devcats.paysystemapi.persistence.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentsReportRepository extends Repository<Payment, Long> {

    interface PaymentRowView {
        Long getId();
        LocalDateTime getCreatedAt();
        String getClientUsername();
        String getServiceName();
        String getRequisite();
        BigDecimal getAmount();
        String getStatus();
        LocalDateTime getFinalizedAt();
    }

    interface StatusAggView {
        String getStatus();
        Long getCount();
        BigDecimal getSum();
    }

    @Query(
            value = """
        SELECT
            p.id           AS id,
            p.created_at  AS createdAt,
            c.username    AS clientUsername,
            s.name        AS serviceName,
            p.requisite   AS requisite,
            p.amount      AS amount,
            p.status      AS status,
            p.finalized_at AS finalizedAt
        FROM payments p
        JOIN clients c ON c.id = p.client_id
        JOIN services s ON s.id = p.service_id
        WHERE p.removed_at IS NULL
          AND (:dateFrom IS NULL OR p.created_at >= :dateFrom)
          AND (:dateTo IS NULL OR p.created_at <= :dateTo)
          AND (:status IS NULL OR p.status = :status)
          AND (:serviceId IS NULL OR p.service_id = :serviceId)
          AND (:amountFrom IS NULL OR p.amount >= :amountFrom)
          AND (:amountTo IS NULL OR p.amount <= :amountTo)
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM payments p
        WHERE p.removed_at IS NULL
          AND (:dateFrom IS NULL OR p.created_at >= :dateFrom)
          AND (:dateTo IS NULL OR p.created_at <= :dateTo)
          AND (:status IS NULL OR p.status = :status)
          AND (:serviceId IS NULL OR p.service_id = :serviceId)
          AND (:amountFrom IS NULL OR p.amount >= :amountFrom)
          AND (:amountTo IS NULL OR p.amount <= :amountTo)
        """,
            nativeQuery = true
    )
    Page<PaymentRowView> findPayments(
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            @Param("status") String status,
            @Param("serviceId") Long serviceId,
            @Param("amountFrom") BigDecimal amountFrom,
            @Param("amountTo") BigDecimal amountTo,
            Pageable pageable
    );

    @Query(value = """
        SELECT
            p.status                    AS status,
            COUNT(*)                   AS count,
            COALESCE(SUM(p.amount), 0) AS sum
        FROM payments p
        WHERE p.removed_at IS NULL
        GROUP BY p.status
        ORDER BY p.status
    """, nativeQuery = true)
    List<StatusAggView> aggregateByStatus();
}
