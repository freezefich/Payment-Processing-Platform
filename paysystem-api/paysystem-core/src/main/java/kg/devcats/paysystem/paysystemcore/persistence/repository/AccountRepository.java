package kg.devcats.paysystem.paysystemcore.persistence.repository;

import jakarta.persistence.LockModeType;
import kg.devcats.paysystem.paysystemcore.persistence.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByService_IdAndRequisiteAndRemovedAtIsNull(Long serviceId, String requisite);

    @EntityGraph(attributePaths = "service")
    Page<Account> findAllByRemovedAtIsNull(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.service.id = :serviceId " +
            "AND a.requisite = :requisite AND a.removedAt IS NULL")
    Optional<Account> findByServiceAndRequisiteWithLock(
            @Param("serviceId") Long serviceId,
            @Param("requisite") String requisite);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a FROM Account a
            WHERE a.service.id = :serviceId
                AND a.requisite = :requisite
                AND a.removedAt IS NULL
                AND a.enabled = true
        """)
    Optional<Account> findActiveAccountByServiceAndRequisiteWithLock(
        @Param("serviceId") Long serviceId,
        @Param("requisite") String requisite);

    Optional<Account> findByService_IdAndRequisiteAndRemovedAtIsNullAndEnabledTrue(
        Long serviceId,
        String requisite
    );

    Optional<Account> findByIdAndRemovedAtIsNull(Long id);

}
