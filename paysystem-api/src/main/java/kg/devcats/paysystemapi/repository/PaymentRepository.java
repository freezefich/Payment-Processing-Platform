package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
