package kg.devcats.paysystem.paysystemcore.persistence.repository;

import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceEntityRepository extends JpaRepository<ServiceEntity, Long> {
    ServiceEntity findServiceEntityById(Long id);

    @Query("""
        SELECT s FROM ServiceEntity s
        WHERE s.id = :id
            AND s.removedAt IS NULL
            AND s.enabled = true
    """)
    Optional<ServiceEntity> findActiveService(@Param("id") Long id);

    Optional<ServiceEntity> findByIdAndRemovedAtIsNullAndEnabledTrue(Long id);
    

}
