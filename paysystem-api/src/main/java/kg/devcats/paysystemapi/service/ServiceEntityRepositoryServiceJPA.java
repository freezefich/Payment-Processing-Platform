package kg.devcats.paysystemapi.service;

import kg.devcats.paysystemapi.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServiceEntityRepositoryServiceJPA extends JpaRepository<ServiceEntity, Long> {
    ServiceEntity findServiceEntityById(Long id);
}
