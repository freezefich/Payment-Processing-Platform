package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByService_IdAndRequisiteAndRemovedAtIsNull(Long serviceId, String requisite);

    @EntityGraph(attributePaths = "service")
    Page<Account> findAllByRemovedAtIsNull(Pageable pageable);


}
