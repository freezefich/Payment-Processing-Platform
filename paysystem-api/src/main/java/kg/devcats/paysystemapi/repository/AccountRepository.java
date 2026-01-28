package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByService_IdAndRequisiteAndRemovedAtIsNull(Long serviceId, String requisite);
}
