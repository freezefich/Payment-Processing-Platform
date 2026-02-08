package kg.devcats.paysystemapi.persistence.repository;

import jakarta.persistence.LockModeType;
import kg.devcats.paysystemapi.persistence.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Client findClientById(Long id);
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
}
