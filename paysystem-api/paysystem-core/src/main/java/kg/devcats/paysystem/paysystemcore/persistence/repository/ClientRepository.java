package kg.devcats.paysystem.paysystemcore.persistence.repository;

import jakarta.persistence.LockModeType;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findAllByRemovedAtIsNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Client c WHERE c.id = :id")
    Optional<Client> findByIdWithLock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM Client c
        WHERE c.id = :id
            AND c.removedAt IS NULL
            AND c.isBlocked = false
    """)
    Optional<Client> findActiveClientWithLock(@Param("id") Long id);

    Optional<Client> findByIdAndRemovedAtIsNullAndIsBlockedFalse(Long id);

    Optional<Client> findByUsernameAndRemovedAtIsNullAndIsBlockedFalse(String username);

    Optional<Client> findByUsername(String username);

    Optional<Client> findByUsernameAndRemovedAtIsNull(String username);

    boolean existsByUsernameAndRemovedAtIsNull(String username);

    Optional<Client> findByIdAndRemovedAtIsNull(Long id);
}
