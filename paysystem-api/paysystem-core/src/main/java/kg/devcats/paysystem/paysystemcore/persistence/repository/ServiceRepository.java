package kg.devcats.paysystem.paysystemcore.persistence.repository;

import kg.devcats.paysystem.paysystemcore.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {



    List<ServiceEntity> findAllByEnabledTrue();
    List<ServiceEntity> findAllByRemovedAtIsNull();

    List<ServiceEntity> findAllByRemovedAtIsNullAndEnabledTrue();

    Optional<ServiceEntity> findByIdAndRemovedAtIsNull(Long id);

    Optional<ServiceEntity> findByIdAndRemovedAtIsNullAndEnabledTrue(Long id);

}