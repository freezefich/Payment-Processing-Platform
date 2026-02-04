package kg.devcats.paysystemapi.persistence.repository;

import kg.devcats.paysystemapi.persistence.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceEntityRepository extends JpaRepository<ServiceEntity, Long> {
    ServiceEntity findServiceEntityById(Long id);
}
