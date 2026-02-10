package kg.devcats.paysystemapi.persistence.repository;

import kg.devcats.paysystemapi.persistence.entity.Payment;
import kg.devcats.paysystemapi.persistence.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT p FROM Payment p WHERE p.id = :id")
    Optional<Payment> findPaymentById(@Param("id") Long id);

    Optional<Payment> findByIdAndRemovedAtIsNull(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :id")
    Optional<Payment> findByIdWithLock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :id AND p.status = :status")
    Optional<Payment> findByIdAndStatus(@Param("id") Long id, @Param("status") PaymentStatus status);

    @Query("select p.status from Payment p where p.id = :id")
    Optional<PaymentStatus> findStatusById(@Param("id") Long id);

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

    @Modifying
    @Query("""
        update Payment p
           set p.status = :finalStatus,
               p.finalizedAt = :finalizedAt
         where p.id = :id
        """)
    int updateFinalStatus(@Param("id") Long id,
                          @Param("finalStatus") PaymentStatus finalStatus,
                          @Param("finalizedAt") LocalDateTime finalizedAt);

    List<Payment> findAllByStatusAndCreatedAtBefore(PaymentStatus status, LocalDateTime createdAtBefore);
}
