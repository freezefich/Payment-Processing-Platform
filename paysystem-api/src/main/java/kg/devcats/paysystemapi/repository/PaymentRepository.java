package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT p FROM Payment p WHERE p.id = :id")
    Optional<Payment> findPaymentById(@Param("id") Long id);
}
