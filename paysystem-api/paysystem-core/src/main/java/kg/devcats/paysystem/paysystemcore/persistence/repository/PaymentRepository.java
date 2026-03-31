package kg.devcats.paysystem.paysystemcore.persistence.repository;

import jakarta.persistence.LockModeType;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Payment;
import kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdAndRemovedAtIsNull(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
              FROM Payment p
             WHERE p.id = :id
               AND p.removedAt IS NULL
        """)
    Optional<Payment> findActiveByIdWithLock(@Param("id") Long id);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :id AND p.status = :status")
    Optional<Payment> findByIdAndStatus(@Param("id") Long id, @Param("status") PaymentStatus status);

    @Query("select p.status from Payment p where p.id = :id")
    Optional<PaymentStatus> findStatusById(@Param("id") Long id);

    Page<Payment> findAllByRemovedAtIsNull(Pageable pageable);

    @Query("""
            SELECT p FROM Payment p
            WHERE p.status = kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus.SUCCESS
            AND p.removedAt IS NULL
            AND p.createdAt >= :start
            AND p.createdAt < :end
        """)
    Page<Payment> findAllSuccessPayments(
        LocalDateTime start,
        LocalDateTime end,
        Pageable pageable
    );

    @Query("""
        select p
        from Payment p
        where p.status in :statuses
          and p.removedAt is null
          and p.finalizedAt is null
          and p.createdAt < :deadline
        order by p.createdAt asc
        """)
    List<Payment> findStuck(@Param("statuses") Set<PaymentStatus> statuses,
                            @Param("deadline") LocalDateTime deadline);


    List<Payment> getAllByClient_IdAndRemovedAtIsNullAndStatus(Long client_id, PaymentStatus status);

    Optional<Payment> findByClientIdAndIdempotencyKeyAndRemovedAtIsNull(Long id, String idempotencyKey);


    long countByRemovedAtIsNull();

    long countByStatusAndRemovedAtIsNull(PaymentStatus status);

    long countByRemovedAtIsNullAndCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    long countByStatusAndRemovedAtIsNullAndCreatedAtBetween(PaymentStatus status, LocalDateTime from, LocalDateTime to);

    long countByClientIdAndStatusAndCreatedAtBetween(
        Long clientId,
        PaymentStatus status,
        LocalDateTime start,
        LocalDateTime end
    );

    @Modifying
    @Query("""
        update Payment p
           set p.status = :newStatus
         where p.id = :id
           and p.status = :currentStatus
        """)
    int updateStatusIfCurrent(@Param("id") Long id,
                              @Param("currentStatus") PaymentStatus currentStatus,
                              @Param("newStatus") PaymentStatus newStatus);


    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Payment p
        SET p.status = :newStatus,
            p.finalizedAt = :finalizedAt
        WHERE p.id = :id
        AND p.finalizedAt IS NULL
        """)
    int updateFinalStatus(
        @Param("id") Long id,
        @Param("newStatus") PaymentStatus newStatus,
        @Param("finalizedAt") LocalDateTime finalizedAt
    );

    @Modifying
    @Query(value = """
        UPDATE payments
           SET status = 'EXPIRED',
               finalized_at = :now
         WHERE status = 'CREATED'
           AND finalized_at IS NULL
           AND removed_at IS NULL
           AND created_at < :threshold
        """, nativeQuery = true)
    int expireStuckCreatedNative(@Param("now") LocalDateTime now,
                                 @Param("threshold") LocalDateTime threshold);


    @Modifying
    @Query(value = """
        UPDATE payments
        SET status = 'SUCCESS'
        WHERE status = 'REFUND_IN_PROGRESS'
        AND created_at < :threshold
        """, nativeQuery = true)
    int cancelStuckRefundInProgressNative(@Param("threshold") LocalDateTime threshold);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p FROM Payment p
         WHERE p.status = kg.devcats.paysystem.paysystemcore.persistence.entity.PaymentStatus.IN_PROGRESS
           AND p.retryCount < :maxRetries
           AND p.removedAt IS NULL
           AND p.finalizedAt IS NULL
           AND (p.lastRetryAt IS NULL OR p.lastRetryAt < :retryBefore)
           AND p.createdAt < :createdBefore
        ORDER BY p.createdAt ASC
        """)
    List<Payment> findEligibleForRetry(@Param("maxRetries") int maxRetries,
                                       @Param("retryBefore") LocalDateTime retryBefore,
                                       @Param("createdBefore") LocalDateTime createdBefore);

    @Modifying
    @Query("""
        UPDATE Payment p
           SET p.retryCount  = p.retryCount + 1,
               p.lastRetryAt = :now
         WHERE p.id = :id
        """)
    void incrementRetryCount(@Param("id") Long id, @Param("now") LocalDateTime now);

}
