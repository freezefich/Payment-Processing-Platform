package kg.devcats.paysystemapi.repository;

import kg.devcats.paysystemapi.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceEntityRepository extends JpaRepository<ServiceEntity, Long> {
    ServiceEntity findServiceEntityById(Long id);
}
