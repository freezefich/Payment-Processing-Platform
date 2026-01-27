package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepositoryServiceJPA extends JpaRepository<Payment, Long> {
}
